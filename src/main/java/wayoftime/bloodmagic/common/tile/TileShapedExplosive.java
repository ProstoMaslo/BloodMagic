package wayoftime.bloodmagic.common.tile;

import java.util.List;
import java.util.ArrayList;
import net.minecraft.core.HolderLookup;
import com.mojang.datafixers.util.Pair;

import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.phys.Vec3;
import wayoftime.bloodmagic.common.block.BlockShapedExplosive;
import wayoftime.bloodmagic.util.helper.BlockProtectionHelper;

public class TileShapedExplosive extends TileExplosiveCharge
{
	public double internalCounter = 0;
	public int explosionRadius;
	public int explosionDepth;

	public TileShapedExplosive(BlockEntityType<?> type, int explosionRadius, int explosionDepth, BlockPos pos, BlockState state)
	{
		super(type, pos, state);
		this.explosionRadius = explosionRadius;
		this.explosionDepth = explosionDepth;
	}

	public TileShapedExplosive(BlockPos pos, BlockState state)
	{
		this(2, 5, pos, state);
	}

	public TileShapedExplosive(int explosionRadius, int explosionDepth, BlockPos pos, BlockState state)
	{
		this(BloodMagicTileEntities.SHAPED_EXPLOSIVE_TYPE.get(), explosionRadius, explosionDepth, pos, state);
	}

	@Override
	public void onUpdate()
	{
		if (level.isClientSide)
		{
			return;
		}
//		System.out.println("Counter: " + internalCounter);

		internalCounter++;
		if (burnFuse((ServerLevel) level, internalCounter))
		{
			Direction explosiveDirection = this.getBlockState().getValue(BlockShapedExplosive.ATTACHED).getOpposite();
			Direction sweepDir1 = Direction.UP;
			Direction sweepDir2 = Direction.UP;

			int numParticles = explosionDepth * (explosionRadius + 1);

			((ServerLevel) this.level).sendParticles(ParticleTypes.EXPLOSION, worldPosition.getX() + 0.5 + explosiveDirection.getStepX() * explosionDepth / 2d, worldPosition.getY() + 0.5 + explosiveDirection.getStepY() * explosionDepth / 2d, worldPosition.getZ() + 0.5 + explosiveDirection.getStepZ() * explosionDepth / 2d, numParticles, 1.0D, 1.0D, 1.0D, 0);

			switch (explosiveDirection)
			{
			case UP:
			case DOWN:
				sweepDir1 = Direction.NORTH;
				sweepDir2 = Direction.EAST;
				break;
			case EAST:
			case WEST:
				sweepDir1 = Direction.NORTH;
				sweepDir2 = Direction.UP;
				break;
			case NORTH:
			case SOUTH:
				sweepDir1 = Direction.EAST;
				sweepDir2 = Direction.UP;
				break;
			}

			List<BlockPos> positions = new ArrayList<>();
			for (int i = 1; i <= explosionDepth; i++)
			{
				for (int j = -explosionRadius; j <= explosionRadius; j++)
				{
					for (int k = -explosionRadius; k <= explosionRadius; k++)
						positions.add(worldPosition.relative(explosiveDirection, i).relative(sweepDir1, j).relative(sweepDir2, k));
				}
			}
			blast((ServerLevel) level, positions);
		}
	}

	@Override
	public void deserialize(CompoundTag tag, HolderLookup.Provider registries)
	{
		super.deserialize(tag, registries);
		internalCounter = tag.getDouble("internalCounter");
	}

	@Override
	public CompoundTag serialize(CompoundTag tag, HolderLookup.Provider registries)
	{
		super.serialize(tag, registries);
		tag.putDouble("internalCounter", internalCounter);

		return tag;
	}
}
