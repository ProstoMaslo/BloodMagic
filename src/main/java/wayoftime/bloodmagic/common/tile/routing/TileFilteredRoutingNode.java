package wayoftime.bloodmagic.common.tile.routing;

import wayoftime.bloodmagic.util.helper.Actors;
import net.minecraft.server.level.ServerLevel;
import wayoftime.bloodmagic.util.Utils;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.WorldlyContainer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.capabilities.Capabilities;
import wayoftime.bloodmagic.util.Constants;

public class TileFilteredRoutingNode extends TileRoutingNode implements WorldlyContainer
{
	private int currentActiveSlot = -1;
	public int[] priorities = new int[6];

//	public ItemInventory itemInventory = new ItemInventory(ItemStack.EMPTY, 9, "");

	public TileFilteredRoutingNode(BlockEntityType<?> type, int size, String name, BlockPos pos, BlockState state)
	{
		super(type, size, name, pos, state);
	}

	public ItemStack getFilterStack(Direction side)
	{
		int index = side.get3DDataValue();

		return getItem(index);
	}

//	public void setGhostItemAmount(int ghostItemSlot, int amount)
//	{
//		ItemStack stack = itemInventory.getStackInSlot(ghostItemSlot);
//		if (!stack.isEmpty())
//		{
//			GhostItemHelper.setItemGhostAmount(stack, amount);
//		}
//
//		this.markDirty();
//	}

	public int getCurrentActiveSlot()
	{
		if (currentActiveSlot == -1)
		{
			currentActiveSlot = 0;
			for (Direction dir : Direction.values())
			{
				BlockPos offsetPos = this.getCurrentBlockPos().relative(dir);
				BlockEntity tile = level.getBlockEntity(offsetPos);
				if (tile != null)
				{
					if (Utils.getItemHandler(tile, dir.getOpposite()) != null)
					{
						currentActiveSlot = dir.ordinal();
						break;
					}
				}
			}
		}

		return currentActiveSlot;
	}

	public void setCurrentActiveSlot(int slot)
	{
		if (slot >= 0 && slot < Direction.values().length)
			this.currentActiveSlot = slot;
	}

	@Override
	public boolean isInventoryConnectedToSide(Direction side)
	{
		BlockPos container = worldPosition.relative(side);
		// Nodes placed before owners were kept go on as they did.
		return level instanceof ServerLevel serverLevel && level.isLoaded(container) && (getOwner() == null || Actors.mayUseContainer(serverLevel, getOwner(), container));
	}

	@Override
	public void deserialize(CompoundTag tag, HolderLookup.Provider registries)
	{
		super.deserialize(tag, registries);
		// Older versions could store a slot that doesn't exist, and then crashed whenever the node loaded.
		int slot = tag.getInt("currentSlot");
		currentActiveSlot = slot >= 0 && slot < Direction.values().length ? slot : 0;
		priorities = tag.getIntArray(Constants.NBT.ROUTING_PRIORITY);
		if (priorities.length != 6)
		{
			priorities = new int[6];
		}

//		if (!tag.getBoolean("updated"))
//		{
//			NBTTagList tags = tag.getTagList("Items", 10);
//			inventory = NonNullList.withSize(getSizeInventory(), ItemStack.EMPTY);
//			for (int i = 0; i < tags.tagCount(); i++)
//			{
//				if (!isSyncedSlot(i))
//				{
//					CompoundNBT data = tags.getCompoundTagAt(i);
//					byte j = data.getByte("Slot");
//
//					if (j == 0)
//					{
//						inventory.set(i, new ItemStack(data));
//					} else if (j >= 1 && j < inventory.size() + 1)
//					{
//						inventory.set(j - 1, new ItemStack(data));
//					}
//				}
//			}
//		}
//
//		itemInventory = new ItemInventory(getStackInSlot(currentActiveSlot), 9, "");
	}

	@Override
	public CompoundTag serialize(CompoundTag tag, HolderLookup.Provider registries)
	{
		super.serialize(tag, registries);
		tag.putInt("currentSlot", currentActiveSlot);
		tag.putIntArray(Constants.NBT.ROUTING_PRIORITY, priorities);
		tag.putBoolean("updated", true);
		return tag;
	}

	public void swapFilters(int requestedSlot)
	{
		currentActiveSlot = requestedSlot;
//		itemInventory.initializeInventory(getStackInSlot(currentActiveSlot));
		this.setChanged();
	}

	@Override
	public int[] getSlotsForFace(Direction side)
	{
		return new int[0];
	}

	@Override
	public boolean canPlaceItemThroughFace(int index, ItemStack itemStackIn, Direction direction)
	{
		return false;
	}

	@Override
	public boolean canTakeItemThroughFace(int index, ItemStack stack, Direction direction)
	{
		return false;
	}

	@Override
	public int getPriority(Direction side)
	{
		return priorities[side.get3DDataValue()];
	}

	public void incrementCurrentPriotiryToMaximum(int max)
	{
		int slot = getCurrentActiveSlot();
		priorities[slot] = Math.min(priorities[slot] + 1, max);
		setChanged();
		BlockState state = getLevel().getBlockState(worldPosition);
		getLevel().sendBlockUpdated(worldPosition, state, state, 3);
	}

	public void decrementCurrentPriority()
	{
		int slot = getCurrentActiveSlot();
		priorities[slot] = Math.max(priorities[slot] - 1, 0);
		setChanged();
		BlockState state = getLevel().getBlockState(worldPosition);
		getLevel().sendBlockUpdated(worldPosition, state, state, 3);
	}
}
