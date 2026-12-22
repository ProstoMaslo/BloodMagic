package wayoftime.bloodmagic.client.color;

import wayoftime.bloodmagic.util.helper.PotionHelper;


import net.minecraft.client.color.item.ItemColor;
import net.minecraft.world.item.ItemStack;
import wayoftime.bloodmagic.common.item.potion.ItemAlchemyFlask;

public class FlaskColor implements ItemColor
{
	@Override
	public int getColor(ItemStack stack, int layer)
	{
		if (layer == 0 || layer == 2 && stack.getItem() instanceof ItemAlchemyFlask)
		{
			return PotionHelper.getColor(stack);
		}

		return -1;
	}
}
