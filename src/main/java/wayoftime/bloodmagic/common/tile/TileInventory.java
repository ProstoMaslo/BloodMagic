package wayoftime.bloodmagic.common.tile;

import net.minecraft.core.HolderLookup;
import wayoftime.bloodmagic.util.helper.NBTHelper;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.NonNullList;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.Container;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.Containers;
import net.minecraft.world.WorldlyContainer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.wrapper.InvWrapper;
import net.neoforged.neoforge.items.wrapper.SidedInvWrapper;
import wayoftime.bloodmagic.common.tile.base.TileBase;
import javax.annotation.Nullable;

public class TileInventory extends TileBase implements Container
{
	protected int[] syncedSlots = new int[0];
	protected NonNullList<ItemStack> inventory;
	private int size;

	// IInventory
	private String name;

	public TileInventory(BlockEntityType<?> type, int size, String name, BlockPos pos, BlockState state)
	{
		super(type, pos, state);
		this.inventory = NonNullList.withSize(size, ItemStack.EMPTY);
		this.size = size;
		this.name = name;
	}

	protected boolean isSyncedSlot(int slot)
	{
		for (int s : this.syncedSlots)
		{
			if (s == slot)
			{
				return true;
			}
		}
		return false;
	}

	@Override
	public void deserialize(CompoundTag tagCompound, HolderLookup.Provider registries)
	{
		super.deserialize(tagCompound, registries);

		this.inventory = NonNullList.withSize(this.getContainerSize(), ItemStack.EMPTY);

		ContainerHelper.loadAllItems(tagCompound, this.inventory, registries);

//		ListNBT tags = tagCompound.getList("Items", 10);
//		inventory = NonNullList.withSize(size, ItemStack.EMPTY);
//
//		
//		
//		for (int i = 0; i < tags.size(); i++)
//		{
//			if (!isSyncedSlot(i))
//			{
//				CompoundNBT data = tags.getCompoundTagAt(i);
//				byte j = data.getByte("Slot");
//
//				if (j >= 0 && j < inventory.size())
//				{
//					inventory.set(j, new ItemStack(data)); // No matter how much an i looks like a j, it is not one.
//															// They are drastically different characters and cause
//															// drastically different things to happen. Apparently I
//															// didn't know this at one point. - TehNut
//				}
//			}
//		}
	}

	@Override
	public CompoundTag serialize(CompoundTag tagCompound, HolderLookup.Provider registries)
	{
		super.serialize(tagCompound, registries);

		ContainerHelper.saveAllItems(tagCompound, this.inventory, registries);
//		NBTTagList tags = new NBTTagList();
//
//		for (int i = 0; i < inventory.size(); i++)
//		{
//			if ((!inventory.get(i).isEmpty()) && !isSyncedSlot(i))
//			{
//				CompoundNBT data = new CompoundNBT();
//				data.putByte("Slot", (byte) i);
//				inventory.get(i).write(data);
//				tags.appendTag(data);
//			}
//		}
//
//		NBTHelper.setTag(tagCompound, "Items", tags);
		return tagCompound;
	}

	/** Leaves what the used item leaves behind (a bottle, a bucket) without swallowing the rest of its stack. */
	protected void replaceWithRemainder(int slot)
	{
		ItemStack stack = getItem(slot);
		ItemStack remainder = stack.getItem().getCraftingRemainingItem(stack);
		if (stack.getCount() <= 1)
		{
			setItem(slot, remainder);
			return;
		}
		stack.shrink(1);
		setChanged();
		Containers.dropItemStack(getLevel(), getBlockPos().getX(), getBlockPos().getY() + 1, getBlockPos().getZ(), remainder);
	}

	public void dropItems()
	{
		Containers.dropContents(getLevel(), getBlockPos(), this);
	}

	@Override
	public int getContainerSize()
	{
		return size;
	}

	@Override
	public ItemStack getItem(int index)
	{
		return inventory.get(index);
	}

	@Override
	public ItemStack removeItem(int index, int count)
	{
		if (!getItem(index).isEmpty())
		{
			if (!getLevel().isClientSide)
				getLevel().sendBlockUpdated(getBlockPos(), getLevel().getBlockState(getBlockPos()), getLevel().getBlockState(getBlockPos()), 3);

			if (getItem(index).getCount() <= count)
			{
				ItemStack itemStack = inventory.get(index);
				inventory.set(index, ItemStack.EMPTY);
				setChanged();
				return itemStack;
			}

			ItemStack itemStack = inventory.get(index).split(count);
			setChanged();
			return itemStack;
		}

		return ItemStack.EMPTY;
	}

	@Override
	public ItemStack removeItemNoUpdate(int slot)
	{
		if (!inventory.get(slot).isEmpty())
		{
			ItemStack itemStack = inventory.get(slot);
			setItem(slot, ItemStack.EMPTY);
			return itemStack;
		}
		return ItemStack.EMPTY;
	}

	@Override
	public void setItem(int slot, ItemStack stack)
	{
		inventory.set(slot, stack);
		if (!stack.isEmpty() && stack.getCount() > getMaxStackSize())
			stack.setCount(getMaxStackSize());
		setChanged();
		if (!getLevel().isClientSide)
			getLevel().sendBlockUpdated(getBlockPos(), getLevel().getBlockState(getBlockPos()), getLevel().getBlockState(getBlockPos()), 3);
	}

	@Override
	public int getMaxStackSize()
	{
		return 64;
	}

	@Override
	public void startOpen(Player player)
	{

	}

	@Override
	public void stopOpen(Player player)
	{

	}

	@Override
	public boolean canPlaceItem(int index, ItemStack stack)
	{
		return true;
	}

	// IWorldNameable

//	@Override
//	public int getField(int id)
//	{
//		return 0;
//	}
//
//	@Override
//	public void setField(int id, int value)
//	{
//
//	}
//
//	@Override
//	public int getFieldCount()
//	{
//		return 0;
//	}

	@Override
	public void clearContent()
	{
		this.inventory = NonNullList.withSize(size, ItemStack.EMPTY);
		setChanged();
	}

	@Override
	public boolean isEmpty()
	{
		for (ItemStack stack : inventory) if (!stack.isEmpty())
			return false;

		return true;
	}

	@Override
	public boolean stillValid(Player player)
	{
		return Container.stillValidBlockEntity(this, player);
	}

	/**
	 * What pipes and other mods see from one side, or null when they may see nothing.
	 */
	@Nullable
	public IItemHandler getItemHandler(@Nullable Direction side)
	{
		if (this instanceof WorldlyContainer worldly)
			return new SidedInvWrapper(worldly, side == null ? Direction.DOWN : side);
		return new InvWrapper(this);
	}
}
