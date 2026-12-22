package wayoftime.bloodmagic.common.tile.base;

import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.Connection;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Base for the mod's block entities. {@link #serialize} and {@link #deserialize}
 * handle both the saved data and what is sent to the client.
 */
public abstract class TileBase extends BlockEntity
{
	public TileBase(BlockEntityType<?> type, BlockPos pos, BlockState state)
	{
		super(type, pos, state);
	}

	@Override
	protected final void loadAdditional(CompoundTag compound, HolderLookup.Provider registries)
	{
		super.loadAdditional(compound, registries);
		deserializeBase(compound, registries);
		deserialize(compound, registries);
	}

	@Override
	protected final void saveAdditional(CompoundTag compound, HolderLookup.Provider registries)
	{
		super.saveAdditional(compound, registries);
		serializeBase(compound, registries);
		serialize(compound, registries);
	}

	void deserializeBase(CompoundTag tag, HolderLookup.Provider registries)
	{
	}

	CompoundTag serializeBase(CompoundTag tag, HolderLookup.Provider registries)
	{
		return tag;
	}

	public void deserialize(CompoundTag tag, HolderLookup.Provider registries)
	{
	}

	public CompoundTag serialize(CompoundTag tag, HolderLookup.Provider registries)
	{
		return tag;
	}

	public void notifyUpdate()
	{
		BlockState state = getLevel().getBlockState(getBlockPos());
		getLevel().sendBlockUpdated(getBlockPos(), state, state, 3);
	}

	@Override
	public ClientboundBlockEntityDataPacket getUpdatePacket()
	{
		return ClientboundBlockEntityDataPacket.create(this);
	}

	@Override
	public void onDataPacket(Connection net, ClientboundBlockEntityDataPacket packet, HolderLookup.Provider registries)
	{
		handleUpdateTag(packet.getTag(), registries);
	}

	@Override
	public CompoundTag getUpdateTag(HolderLookup.Provider registries)
	{
		return serialize(serializeBase(new CompoundTag(), registries), registries);
	}

	@Override
	public void handleUpdateTag(CompoundTag tag, HolderLookup.Provider registries)
	{
		deserializeBase(tag, registries);
		deserialize(tag, registries);
	}
}
