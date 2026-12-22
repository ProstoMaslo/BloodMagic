package wayoftime.bloodmagic.common.item.routing;

import java.util.List;


import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.network.chat.Component;
import net.neoforged.neoforge.items.IItemHandler;
import wayoftime.bloodmagic.common.routing.IItemFilter;

public interface IItemFilterProvider extends IRoutingFilterProvider
{
	IItemFilter getInputItemFilter(ItemStack stack, BlockEntity tile, IItemHandler handler);

	IItemFilter getOutputItemFilter(ItemStack stack, BlockEntity tile, IItemHandler handler);

	// Only used for filters that check ItemStacks and do not transfer items to/from
	// a connected inventory.
	IItemFilter getUninitializedItemFilter(ItemStack stack);

	void setGhostItemAmount(ItemStack filterStack, int ghostItemSlot, int amount);

	List<Component> getTextForHoverItem(ItemStack filterStack, String buttonKey, int ghostItemSlot);

	// -1 equals an invalid button input;
	int getCurrentButtonState(ItemStack filterStack, String buttonKey, int ghostItemSlot);

	IFilterKey getFilterKey(ItemStack filterStack, int slot, ItemStack ghostStack, int amount);
}
