package wayoftime.bloodmagic.util.helper;

import net.minecraft.core.component.DataComponents;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.alchemy.PotionContents;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Optional;

public final class PotionHelper
{
	private PotionHelper()
	{
	}

	public static List<MobEffectInstance> getMobEffects(ItemStack stack)
	{
		List<MobEffectInstance> effects = new ArrayList<>();
		stack.getOrDefault(DataComponents.POTION_CONTENTS, PotionContents.EMPTY).getAllEffects().forEach(effects::add);
		return effects;
	}

	public static ItemStack setMobEffects(ItemStack stack, Collection<MobEffectInstance> effects)
	{
		stack.set(DataComponents.POTION_CONTENTS, new PotionContents(Optional.empty(), Optional.empty(), List.copyOf(effects)));
		return stack;
	}

	/**
	 * @return the color of what is in the stack, opaque.
	 */
	public static int getColor(ItemStack stack)
	{
		return 0xFF000000 | stack.getOrDefault(DataComponents.POTION_CONTENTS, PotionContents.EMPTY).getColor();
	}
}
