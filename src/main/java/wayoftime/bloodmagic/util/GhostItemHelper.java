package wayoftime.bloodmagic.util;

import net.minecraft.world.item.ItemStack;
import net.minecraft.nbt.CompoundTag;
import wayoftime.bloodmagic.util.helper.NBTHelper;

public class GhostItemHelper
{
	public static void setItemGhostAmount(ItemStack stack, int amount)
	{
		NBTHelper.putInt(stack, Constants.NBT.GHOST_STACK_SIZE, amount);
	}

	public static int getItemGhostAmount(ItemStack stack)
	{
		CompoundTag tag = NBTHelper.read(stack);

		return tag.getInt(Constants.NBT.GHOST_STACK_SIZE);
	}

	public static boolean hasGhostAmount(ItemStack stack)
	{
		if (!NBTHelper.hasTag(stack))
		{
			return false;
		}

		CompoundTag tag = NBTHelper.read(stack);
		return tag.contains(Constants.NBT.GHOST_STACK_SIZE);
	}

	public static void incrementGhostAmout(ItemStack stack, int value)
	{
		int amount = getItemGhostAmount(stack);
		amount += value;
		setItemGhostAmount(stack, amount);
	}

	public static void decrementGhostAmount(ItemStack stack, int value)
	{
		int amount = getItemGhostAmount(stack);
		amount -= value;
		setItemGhostAmount(stack, amount);
	}

	public static ItemStack getStackFromGhost(ItemStack ghostStack)
	{
		ItemStack newStack = ghostStack.copy();
		int amount = getItemGhostAmount(ghostStack);
		NBTHelper.remove(newStack, Constants.NBT.GHOST_STACK_SIZE);
		newStack.setCount(amount);

		return newStack;
	}

	public static ItemStack getSingleStackFromGhost(ItemStack ghostStack)
	{
		ItemStack newStack = ghostStack.copy();
		NBTHelper.remove(newStack, Constants.NBT.GHOST_STACK_SIZE);
		newStack.setCount(1);

		return newStack;
	}
}
