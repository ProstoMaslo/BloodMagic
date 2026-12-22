package wayoftime.bloodmagic.common.item.routing;

import net.minecraft.core.Holder;
import wayoftime.bloodmagic.util.helper.EnchantHelper;

import wayoftime.bloodmagic.util.helper.NBTHelper;
import net.minecraft.world.item.Item;

import net.minecraft.ChatFormatting;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.level.Level;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import org.apache.commons.lang3.tuple.Pair;
import wayoftime.bloodmagic.common.container.item.ContainerFilter;
import wayoftime.bloodmagic.common.item.inventory.InventoryFilter;
import wayoftime.bloodmagic.common.item.inventory.ItemInventory;
import wayoftime.bloodmagic.util.Constants;
import wayoftime.bloodmagic.util.GhostItemHelper;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;

public class ItemEnchantFilterCore extends ItemRouterFilter implements INestableItemFilterProvider
{
    @Override
    public boolean hasEnchantButtons() {
        return true;
    }

    public ItemEnchantFilterCore()
	{
		super();
	}


    @Override
    public Component getDisplayName() {
        return Component.translatable("gui.bloodmagic.filter.enchant");
    }

    @Override
	@OnlyIn(Dist.CLIENT)
	public void appendHoverText(ItemStack filterStack, Item.TooltipContext world, List<Component> tooltip, TooltipFlag flag)
	{
//		super.addInformation(filterStack, world, tooltip, flag);
		tooltip.add(Component.translatable("tooltip.bloodmagic.enchantfilter.desc").withStyle(ChatFormatting.ITALIC).withStyle(ChatFormatting.GRAY));

		if (NBTHelper.read(filterStack) == null)
		{
			return;
		}

		boolean sneaking = flag.hasShiftDown();
		if (!sneaking)
		{
			tooltip.add(Component.translatable("tooltip.bloodmagic.extraInfo").withStyle(ChatFormatting.BLUE));
		} else
		{
			int whitelistState = this.getCurrentButtonState(filterStack, Constants.BUTTONID.BLACKWHITELIST, 0);
			boolean isWhitelist = whitelistState == 0;

			if (isWhitelist)
			{
				tooltip.add(Component.translatable("tooltip.bloodmagic.filter.whitelist").withStyle(ChatFormatting.GRAY));
			} else
			{
				tooltip.add(Component.translatable("tooltip.bloodmagic.filter.blacklist").withStyle(ChatFormatting.GRAY));
			}

			InventoryFilter inv = getInv(filterStack);
			for (int i = 0; i < inv.getSlots(); i++)
			{
				ItemStack stack = inv.getStackInSlot(i);
				if (stack.isEmpty())
				{
					continue;
				}

				List<Component> list = this.getTextForHoverItem(filterStack, Constants.BUTTONID.ENCHANT, i);
				List<Component> fuzzyList = this.getTextForHoverItem(filterStack, Constants.BUTTONID.ENCHANT_LVL, i);
				if (list.size() <= 0 || fuzzyList.size() <= 0)
				{
					continue;
				}

				Component fuzzyText = Component.translatable("tooltip.bloodmagic.filter.enchant_combination", fuzzyList.get(0), list.get(0));

				if (isWhitelist)
				{
					int amount = GhostItemHelper.getItemGhostAmount(stack);
					if (amount > 0)
					{
						tooltip.add(Component.translatable("tooltip.bloodmagic.filter.count", amount, fuzzyText));
					} else
					{
						tooltip.add(Component.translatable("tooltip.bloodmagic.filter.all", fuzzyText));
					}

				} else
				{
					tooltip.add(fuzzyText);
				}

				for (int j = 1; j < list.size(); j++)
				{
					tooltip.add(list.get(j));
				}
			}
		}
	}

	@Override
	public IFilterKey getFilterKey(ItemStack filterStack, int slot, ItemStack ghostStack, int amount)
	{
		int index = getEnchantmentIndex(filterStack, slot);
		boolean isFuzzy = getIsFuzzy(filterStack, slot);
		if (index == 0 || index == 1)
		{
			Map<Holder<Enchantment>, Integer> enchants = EnchantHelper.get(ghostStack);
			if (enchants.size() <= 0)
			{
				return new NoEnchantsFilterKey(amount);
			} else
			{
				boolean matchAll = index == 1;
				return new CollectionEnchantFilterKey(enchants, isFuzzy, matchAll, amount);
			}
		} else
		{
			Pair<Holder<Enchantment>, Integer> enchant = getEnchantment(filterStack, slot);
			if (enchant != null)
			{
				return new EnchantFilterKey(enchant.getKey(), enchant.getRight(), isFuzzy, amount);
			} else
			{
				return new NoEnchantsFilterKey(amount);
			}
		}
	}

	public int getEnchantmentIndex(ItemStack filterStack, int slot)
	{
		CompoundTag tag = NBTHelper.read(filterStack);
		if (tag == null)
		{
			tag = new CompoundTag();
			NBTHelper.setTag(filterStack, tag);
		}

		return tag.getInt(Constants.NBT.ENCHANT + slot);
	}

	public Pair<Holder<Enchantment>, Integer> getEnchantment(ItemStack filterStack, int slot)
	{
		int index = getEnchantmentIndex(filterStack, slot);
		if (index <= 0)
		{
			return null;
		}

		index -= 2;

		InventoryFilter inv = getInv(filterStack);

		ItemStack ghostStack = inv.getStackInSlot(slot);
		if (ghostStack.isEmpty())
		{
			return null;
		}

		Map<Holder<Enchantment>, Integer> enchants = EnchantHelper.get(ghostStack);

		if (index < 0 || index >= enchants.size())
		{
			return null;
		}

		ArrayList<Entry<Holder<Enchantment>, Integer>> enchantList = new ArrayList<>(enchants.entrySet());
		Entry<Holder<Enchantment>, Integer> entry = enchantList.get(index);

		return Pair.of(entry.getKey(), entry.getValue());
	}

	public boolean getIsFuzzy(ItemStack filterStack, int slot)
	{
		CompoundTag tag = NBTHelper.read(filterStack);
		if (tag == null)
		{
			tag = new CompoundTag();
			NBTHelper.setTag(filterStack, tag);
		}

		return tag.getBoolean(Constants.NBT.ENCHANT_LVL + slot);
	}

	@Override
	public int getCurrentButtonState(ItemStack filterStack, String buttonKey, int ghostItemSlot)
	{
		CompoundTag tag = NBTHelper.read(filterStack);
		if (tag != null)
		{
			if (buttonKey.equals(Constants.BUTTONID.ENCHANT))
			{
				int state = getEnchantmentIndex(filterStack, ghostItemSlot);
				return state;
			} else if (buttonKey.equals(Constants.BUTTONID.ENCHANT_LVL))
			{
				return getIsFuzzy(filterStack, ghostItemSlot) ? 1 : 0;
			}
		}

		return super.getCurrentButtonState(filterStack, buttonKey, ghostItemSlot);
	}

	@Override
	public List<Component> getTextForHoverItem(ItemStack filterStack, String buttonKey, int ghostItemSlot)
	{
		List<Component> componentList = super.getTextForHoverItem(filterStack, buttonKey, ghostItemSlot);
		if (ghostItemSlot < 0)
		{
			return componentList;
		}

		int currentState = getCurrentButtonState(filterStack, buttonKey, ghostItemSlot);
		if (buttonKey.equals(Constants.BUTTONID.ENCHANT))
		{
			if (currentState == 0 || currentState == 1)
			{
				InventoryFilter inv = getInv(filterStack);

				ItemStack ghostStack = inv.getStackInSlot(ghostItemSlot);
				if (ghostStack.isEmpty())
				{
					componentList.add(Component.translatable("filter.bloodmagic.noenchant"));
					return componentList;
				}

				Map<Holder<Enchantment>, Integer> enchants = EnchantHelper.get(ghostStack);

				if (enchants.size() > 0)
				{
					if (currentState == 0)
					{
						componentList.add(Component.translatable("filter.bloodmagic.anyenchant"));
					} else
					{
						componentList.add(Component.translatable("filter.bloodmagic.allenchant"));
					}
					for (Entry<Holder<Enchantment>, Integer> entry : enchants.entrySet())
					{
						componentList.add(Enchantment.getFullname(entry.getKey(), entry.getValue()));
					}
				} else
				{
					componentList.add(Component.translatable("filter.bloodmagic.noenchant"));
					return componentList;
				}
			} else
			{
				Pair<Holder<Enchantment>, Integer> enchant = getEnchantment(filterStack, ghostItemSlot);
				if (enchant != null)
				{
					componentList.add(Enchantment.getFullname(enchant.getLeft(), enchant.getRight()));
				}
			}
		} else if (buttonKey.equals(Constants.BUTTONID.ENCHANT_LVL))
		{
			boolean isFuzzy = this.getIsFuzzy(filterStack, ghostItemSlot);
			if (isFuzzy)
			{
				componentList.add(Component.translatable("filter.bloodmagic.enchantfuzzy"));
			} else
			{
				componentList.add(Component.translatable("filter.bloodmagic.enchantnotfuzzy"));
			}
		}

		return componentList;
	}

}
