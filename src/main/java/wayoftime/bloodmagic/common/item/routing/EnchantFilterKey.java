package wayoftime.bloodmagic.common.item.routing;

import net.minecraft.core.Holder;
import wayoftime.bloodmagic.util.helper.EnchantHelper;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.ItemStack;

public class EnchantFilterKey implements IFilterKey
{
	private Holder<Enchantment> enchantment;
	private int enchantLevel;
	private boolean isFuzzy;
	private int count;

	public EnchantFilterKey(Holder<Enchantment> enchantment, int enchantLevel, boolean isFuzzy, int count)
	{
		this.enchantment = enchantment;
		this.enchantLevel = enchantLevel;
		this.isFuzzy = isFuzzy;
		this.count = count;
	}

	@Override
	public boolean doesStackMatch(ItemStack testStack)
	{
		int level = EnchantHelper.get(testStack).getOrDefault(enchantment, 0);
		return isFuzzy ? level > 0 : level == enchantLevel;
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