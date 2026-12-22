package wayoftime.bloodmagic.common.item;

import wayoftime.bloodmagic.util.helper.NBTHelper;

import javax.annotation.Nonnull;

import net.minecraft.world.item.ItemStack;
import net.minecraft.nbt.CompoundTag;
import wayoftime.bloodmagic.util.Constants;

/**
 * Interface for activatable Items
 */
public interface IActivatable
{
	default boolean getActivated(ItemStack stack)
	{
		return !stack.isEmpty() && NBTHelper.hasTag(stack) && NBTHelper.read(stack).getBoolean(Constants.NBT.ACTIVATED);
	}

	@Nonnull
	default ItemStack setActivatedState(ItemStack stack, boolean activated)
	{
		if (!stack.isEmpty())
		{
			if (!NBTHelper.hasTag(stack))
				NBTHelper.setTag(stack, new CompoundTag());

			NBTHelper.putBoolean(stack, Constants.NBT.ACTIVATED, activated);
		}

		return stack;
	}
}