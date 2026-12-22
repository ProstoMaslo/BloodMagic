package wayoftime.bloodmagic.util.helper;

import it.unimi.dsi.fastutil.objects.Object2IntMap;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentHelper;

import java.util.LinkedHashMap;
import java.util.Map;

/** Enchantments live in data packs now, so they are looked up by key and handled as holders. */
public final class EnchantHelper
{
	private EnchantHelper()
	{
	}

	/** What the stack is enchanted with, or for a book what it stores, in a fixed order. */
	public static Map<Holder<Enchantment>, Integer> get(ItemStack stack)
	{
		Map<Holder<Enchantment>, Integer> enchantments = new LinkedHashMap<>();
		for (Object2IntMap.Entry<Holder<Enchantment>> entry : EnchantmentHelper.getEnchantmentsForCrafting(stack).entrySet())
			enchantments.put(entry.getKey(), entry.getIntValue());
		return enchantments;
	}

	public static Holder<Enchantment> holder(ResourceKey<Enchantment> key)
	{
		return RegistryHelper.lookup().lookupOrThrow(Registries.ENCHANTMENT).getOrThrow(key);
	}

	public static int level(ResourceKey<Enchantment> key, ItemStack stack)
	{
		return stack.isEnchanted() ? stack.getEnchantmentLevel(holder(key)) : 0;
	}
}
