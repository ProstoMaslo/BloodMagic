package wayoftime.bloodmagic.core.living;

import net.minecraft.world.item.TooltipFlag;
import wayoftime.bloodmagic.util.helper.NBTHelper;

import net.minecraft.ChatFormatting;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import wayoftime.bloodmagic.util.Constants;
import java.util.List;

public interface ILivingContainer
{
	default LivingStats getLivingStats(ItemStack stack)
	{
		if (!NBTHelper.hasTag(stack) || !NBTHelper.read(stack).contains("livingStats"))
			return null;

		return LivingStats.fromNBT(NBTHelper.read(stack).getCompound("livingStats"));
	}

	default void updateLivingStats(ItemStack stack, LivingStats stats)
	{
		if (stats == null)
		{
			if (NBTHelper.hasTag(stack))
				NBTHelper.remove(stack, "livingStats");
			return;
		}

		if (!NBTHelper.hasTag(stack))
			NBTHelper.setTag(stack, new CompoundTag());

		NBTHelper.put(stack, "livingStats", stats.serialize());
	}

	static void setDisplayIfZero(ItemStack stack, boolean doDisplay)
	{
		if (!NBTHelper.hasTag(stack))
		{
			NBTHelper.setTag(stack, new CompoundTag());
		}

		NBTHelper.putBoolean(stack, Constants.NBT.UPGRADE_ZERO_DISPLAY, doDisplay);
	}

	static boolean displayIfLevelZero(ItemStack stack)
	{
		if (NBTHelper.hasTag(stack))
		{
			return NBTHelper.read(stack).getBoolean(Constants.NBT.UPGRADE_ZERO_DISPLAY);
		}

		return false;
	}

	@OnlyIn(Dist.CLIENT)
	static void appendLivingTooltip(ItemStack stack, LivingStats stats, List<Component> tooltip, TooltipFlag flag, boolean trainable)
	{
		if (stats != null)
		{
			if (trainable)
				tooltip.add(Component.translatable("tooltip.bloodmagic.livingarmour.upgrade.points", stats.getUsedPoints(), stats.getMaxPoints()).withStyle(ChatFormatting.GOLD));

			stats.getUpgrades().forEach((k, v) -> {
				if (k.getLevel(v.intValue()) <= 0 && !displayIfLevelZero(stack))
					return;

				boolean sneaking = flag.hasShiftDown();
//				if (!InputUtil.isKeyPressed(MinecraftClient.getInstance().getWindow().getHandle(), 340) || k.getNextRequirement(v) == 0)
				if (!sneaking || k.getNextRequirement(v.intValue()) == 0)
				{
					int level = k.getLevel(v.intValue());
					if (level > 0)
						tooltip.add(Component.translatable("%s %s", Component.translatable(k.getTranslationKey()), Component.translatable("enchantment.level." + level)).withStyle(ChatFormatting.GRAY));
					else
						tooltip.add(Component.translatable(k.getTranslationKey()).withStyle(ChatFormatting.GRAY));
				} else
					tooltip.add(Component.translatable("%s %s", Component.translatable(k.getTranslationKey()), (": " + v.intValue() + "/" + k.getNextRequirement(v.intValue()))).withStyle(ChatFormatting.GRAY));
			});
		}
	}

    default boolean canLivingEvolve(){
        return false;
    }
}
