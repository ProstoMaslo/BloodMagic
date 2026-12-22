package wayoftime.bloodmagic.client.color;

import wayoftime.bloodmagic.util.helper.PotionHelper;


import net.minecraft.client.color.item.ItemColor;
import net.minecraft.world.item.ItemStack;
import wayoftime.bloodmagic.common.item.ItemThrowingDagger;

public class TippedDaggerColor implements ItemColor
{
	@Override
	public int getColor(ItemStack stack, int layer)
	{
		if (layer == 1 && stack.getItem() instanceof ItemThrowingDagger)
		{
			return PotionHelper.getColor(stack);
		}

		return -1;
	}
}