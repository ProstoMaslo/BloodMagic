package wayoftime.bloodmagic.common.tile;

import net.minecraft.core.BlockPos;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

/** Takes a whole tree. Only its logs use up the charge. */
public class TileDeforesterCharge extends TileVeinMineCharge
{
	public TileDeforesterCharge(BlockEntityType<?> type, int maxLogs, BlockPos pos, BlockState state)
	{
		super(type, maxLogs, pos, state);
	}

	public TileDeforesterCharge(BlockPos pos, BlockState state)
	{
		this(128, pos, state);
	}

	public TileDeforesterCharge(int maxLogs, BlockPos pos, BlockState state)
	{
		this(BloodMagicTileEntities.DEFORESTER_CHARGE_TYPE.get(), maxLogs, pos, state);
	}

	@Override
	public boolean isValidBlock(BlockState originalBlockState, BlockState testState)
	{
		return isValidStartingBlock(testState);
	}

	@Override
	public boolean isValidStartingBlock(BlockState state)
	{
		return state.is(BlockTags.LOGS) || state.is(BlockTags.LEAVES);
	}

	@Override
	protected boolean counts(BlockState state)
	{
		return state.is(BlockTags.LOGS);
	}

	@Override
	public boolean checkDiagonals()
	{
		return false;
	}
}
