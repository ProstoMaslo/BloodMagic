package wayoftime.bloodmagic.common.item.routing;

import net.minecraft.core.Holder;
import wayoftime.bloodmagic.util.helper.EnchantHelper;

import java.util.Map;
import java.util.Map.Entry;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.ItemStack;

public class CollectionEnchantFilterKey implements IFilterKey
{
	private Map<Holder<Enchantment>, Integer> enchantMap;
	private boolean isFuzzy;
	private boolean matchAll;
	private int count;

	public CollectionEnchantFilterKey(Map<Holder<Enchantment>, Integer> enchantMap, boolean isFuzzy, boolean matchAll, int count)
	{
		this.enchantMap = enchantMap;
		this.isFuzzy = isFuzzy;
		this.matchAll = matchAll;
		this.count = count;
	}

	@Override
	public boolean doesStackMatch(ItemStack testStack)
	{
		Map<Holder<Enchantment>, Integer> enchants = EnchantHelper.get(testStack);
		for (Entry<Holder<Enchantment>, Integer> entry : enchantMap.entrySet())
		{
			int level = enchants.getOrDefault(entry.getKey(), 0);
			boolean matches = isFuzzy ? level > 0 : level == entry.getValue();
			if (matches != matchAll)
				return matches;
		}

		return matchAll;
	}

	@Override
	public int getCount()
	{
		return count;
	}

	@Override
	public void setCount(int count)
	{
		this.count = count;
	}

	@Override
	public void shrink(int changeAmount)
	{
		this.count -= changeAmount;
	}

	@Override
	public void grow(int changeAmount)
	{
		this.count += changeAmount;
	}

	@Override
	public boolean isEmpty()
	{
		return count == 0;
	}
}