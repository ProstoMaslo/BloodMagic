package wayoftime.bloodmagic.common.tile;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import wayoftime.bloodmagic.common.block.BlockShapedExplosive;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

/** Follows a vein from the block it is stuck to, one step each tick, and then breaks all of it. */
public class TileVeinMineCharge extends TileExplosiveCharge
{
	/** What a vein may hold with the blocks that don't count, such as leaves. Joined treetops have no end of their own. */
	private static final int MAX_PARTS = 4096;

	private Set<BlockPos> vein;
	/** What the last step added: only its neighbours can be new. */
	private List<BlockPos> edge;

	public double internalCounter = 0;
	public int currentBlocks = 0;
	public int maxBlocks = 128;

	public TileVeinMineCharge(BlockEntityType<?> type, int maxBlocks, BlockPos pos, BlockState state)
	{
		super(type, pos, state);
		this.maxBlocks = maxBlocks;
	}

	public TileVeinMineCharge(BlockPos pos, BlockState state)
	{
		this(64 * 2, pos, state);
	}

	public TileVeinMineCharge(int maxBlocks, BlockPos pos, BlockState state)
	{
		this(BloodMagicTileEntities.VEINMINE_CHARGE_TYPE.get(), maxBlocks, pos, state);
	}

	@Override
	public void onUpdate()
	{
		if (!(level instanceof ServerLevel serverLevel))
			return;

		Direction towards = getBlockState().getValue(BlockShapedExplosive.ATTACHED).getOpposite();
		BlockPos start = worldPosition.relative(towards);
		BlockState startState = level.getBlockState(start);
		if (!isValidStartingBlock(startState))
			return;

		if (vein == null)
		{
			vein = new LinkedHashSet<>();
			vein.add(start);
			edge = List.of(start);
			internalCounter = 0;
			currentBlocks = 1;
		}

		if (!edge.isEmpty())
		{
			edge = grow(startState);
			if (!edge.isEmpty())
				return;
		}

		internalCounter++;
		if (!burnFuse(serverLevel, internalCounter))
			return;

		serverLevel.sendParticles(ParticleTypes.EXPLOSION, start.getX() + 0.5, start.getY() + 0.5, start.getZ() + 0.5, 10, 1.0D, 1.0D, 1.0D, 0);
		blast(serverLevel, vein);
	}

	private List<BlockPos> grow(BlockState startState)
	{
		List<BlockPos> found = new ArrayList<>();
		for (BlockPos part : edge)
		{
			for (BlockPos next : BlockPos.betweenClosed(part.offset(-1, -1, -1), part.offset(1, 1, 1)))
			{
				if (currentBlocks >= maxBlocks || vein.size() >= MAX_PARTS)
					return found;

				int steps = next.distManhattan(part);
				if (steps == 0 || steps > (checkDiagonals() ? 2 : 1) || vein.contains(next) || !level.isLoaded(next))
					continue;

				BlockState state = level.getBlockState(next);
				if (!isValidBlock(startState, state))
					continue;
				if (counts(state))
					currentBlocks++;
				BlockPos added = next.immutable();
				vein.add(added);
				found.add(added);
			}
		}
		return found;
	}

	@Override
	public void deserialize(CompoundTag tag, HolderLookup.Provider registries)
	{
		super.deserialize(tag, registries);
		internalCounter = tag.getDouble("internalCounter");
		if (tag.contains("maxBlocks"))
			maxBlocks = tag.getInt("maxBlocks");
	}

	@Override
	public CompoundTag serialize(CompoundTag tag, HolderLookup.Provider registries)
	{
		super.serialize(tag, registries);
		tag.putDouble("internalCounter", internalCounter);
		tag.putInt("maxBlocks", maxBlocks);
		return tag;
	}

	public boolean isValidBlock(BlockState originalBlockState, BlockState testState)
	{
		return originalBlockState.getBlock() == testState.getBlock();
	}

	public boolean isValidStartingBlock(BlockState originalBlockState)
	{
		return !originalBlockState.isAir() && originalBlockState.getDestroySpeed(level, worldPosition) != -1.0F;
	}

	/** Whether the block uses up the size of the charge. */
	protected boolean counts(BlockState state)
	{
		return true;
	}

	public boolean checkDiagonals()
	{
		return true;
	}
}
