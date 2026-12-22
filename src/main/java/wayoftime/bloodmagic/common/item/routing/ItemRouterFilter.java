package wayoftime.bloodmagic.common.item.routing;

import wayoftime.bloodmagic.util.helper.RegistryHelper;
import wayoftime.bloodmagic.util.helper.NBTHelper;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.TagKey;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import net.neoforged.neoforge.items.IItemHandler;
import org.apache.commons.lang3.tuple.Pair;
import org.jetbrains.annotations.NotNull;
import wayoftime.bloodmagic.common.container.item.ContainerFilter;
import wayoftime.bloodmagic.common.item.inventory.DataFilter;
import wayoftime.bloodmagic.common.item.inventory.InventoryFilter;
import wayoftime.bloodmagic.common.routing.BasicItemFilter;
import wayoftime.bloodmagic.common.routing.BlacklistItemFilter;
import wayoftime.bloodmagic.common.routing.IItemFilter;
import wayoftime.bloodmagic.util.BMLog;
import wayoftime.bloodmagic.util.Constants;
import wayoftime.bloodmagic.util.GhostItemHelper;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Stream;

public class ItemRouterFilter extends Item implements MenuProvider, IItemFilterProvider
{
	public static final int inventorySize = 9;
	public static final int maxUpgrades = 9;

	public static final String FILTER_INV = "filterInventory";

    public static final int DATA_SLOT = 0;
    public static final int DATA_BWLIST = DATA_SLOT + 1;
    public static final int DATA_TAG = DATA_BWLIST + 1; // + slot (0-8)
    public static final int DATA_ENCHANT = DATA_TAG + 9; // + slot (0-8)
    public static final int DATA_ENCHANT_LVL = DATA_ENCHANT + 9; // + slot (0-8)

    public static final int BUTTON_BWLIST = 0;
    public static final int BUTTON_TAG = 1;
    public static final int BUTTON_ENCHANT_KIND = 2;
    public static final int BUTTON_ENCHANT_LEVEL = 3;

	public ItemRouterFilter()
	{
		super(new Item.Properties().stacksTo(16));
	}

    // had to copy-paste on standard filter because composite filter shouldnt have a gui and standard inherits from composite -.-
	@Override
	public InteractionResultHolder<ItemStack> use(Level world, Player player, InteractionHand hand)
	{
        ItemStack stack = player.getItemInHand(hand);
        if (hand == InteractionHand.OFF_HAND) {
            return InteractionResultHolder.pass(stack); // TODO since there probably is no good way to tell the MenuProvider part which hand is used, it'll be mainhand only for now
        }

		if (!world.isClientSide)
		{
			if (player instanceof ServerPlayer)
			{
				((ServerPlayer) player).openMenu(this, buf -> {
                    buf.writeBoolean(hasTagButton());
                    buf.writeBoolean(hasEnchantButtons());
                });
			}
		}

		return new InteractionResultHolder<>(InteractionResult.sidedSuccess(world.isClientSide), stack);
	}

    public boolean hasTagButton() {
        return false;
    }

    public boolean hasEnchantButtons() {
        return false;
    }

	@Override
	public AbstractContainerMenu createMenu(int containerId, Inventory playerInv, Player player)
    {
        assert player.getCommandSenderWorld() != null;
        ItemStack stack = player.getMainHandItem(); // TODO figure out if theres a way to let this know whether to use main- or offhand
        List<Integer> content = new ArrayList<>(2 + 3 * 9);
        for (int i = 0; i < (2 + 3 * 9); i++) {
            content.add(0);
        }
        CompoundTag tag = NBTHelper.read(stack);

        InventoryFilter filterInv = new InventoryFilter(9) {
            @Override
            public boolean isItemValid(int slot, @NotNull ItemStack stack) {
                return !(stack.getItem() instanceof ItemRouterFilter);
            }

            @Override
            public void setStackInSlot(int slot, @NotNull ItemStack contentStack) {
                super.setStackInSlot(slot, contentStack);
                // save NBT here, ALSO print the NBT here to make sure it gets the ghost size on server side!
                tag.put(Constants.NBT.ITEM_INVENTORY, this.serializeNBT(RegistryHelper.lookup()));
                NBTHelper.setTag(stack, tag);
            }
        };

        filterInv.deserializeNBT(RegistryHelper.lookup(), tag.getCompound(Constants.NBT.ITEM_INVENTORY));
        // tag.getInt returns 0 if its not there. we only save on change, so screens without a button still have no NBT for it
        if (tag.contains(Constants.NBT.SELECTED_SLOT)) {
            content.set(DATA_SLOT, tag.getInt(Constants.NBT.SELECTED_SLOT));
        } else {
            content.set(DATA_SLOT, -1); // default isnt 0 here
        }
        content.set(DATA_BWLIST, tag.getInt(Constants.NBT.BLACKWHITELIST));
        for (int i = 0; i < 9; i++) {
            content.set(DATA_TAG + i, tag.getInt(Constants.NBT.ITEMTAG + i));
            content.set(DATA_ENCHANT + i, tag.getInt(Constants.NBT.ENCHANT + i));
            content.set(DATA_ENCHANT_LVL + i, tag.getInt(Constants.NBT.ENCHANT_LVL + i));
        }

        DataFilter data = new DataFilter(content) {
            @Override
            public void save(int index) {
                if (index == DATA_SLOT) {
                    tag.putInt(Constants.NBT.SELECTED_SLOT, content.get(index));
                    NBTHelper.setTag(stack, tag);
                    return;
                }
                if (index == DATA_BWLIST) {
                    tag.putInt(Constants.NBT.BLACKWHITELIST, content.get(index));
                    NBTHelper.setTag(stack, tag);
                    return;
                }

                String nbt = "";
                int offset = -1;
                if (index >= DATA_ENCHANT_LVL) {
                    nbt = Constants.NBT.ENCHANT_LVL;
                    offset = index - DATA_ENCHANT_LVL;

                } else if (index >= DATA_ENCHANT) {
                    nbt = Constants.NBT.ENCHANT;
                    offset = index - DATA_ENCHANT;

                } else if (index >= DATA_TAG) {
                    nbt = Constants.NBT.ITEMTAG;
                    offset = index - DATA_TAG;
                    if (content.get(index) != 0) {
                        CompoundTag ghostTag = NBTHelper.read(filterInv.getStackInSlot(offset));
                        tag.putString(Constants.NBT.TAG + offset, ghostTag.getString(Constants.NBT.TAG));
                    } else {
                        tag.remove(Constants.NBT.TAG + offset);
                    }
                }

                if (nbt.equalsIgnoreCase("") || offset == -1) {
                    BMLog.DEFAULT.warn("Trying to save index {} but its unknown", index);
                    return;
                }

                tag.putInt(nbt + offset, content.get(index));
                NBTHelper.setTag(stack, tag);
            }
        };

        return new ContainerFilter(containerId, player, playerInv, filterInv, data, hasTagButton(), hasEnchantButtons());
    }

	@Override
	public Component getDisplayName()
	{
        // this should be overridden by the actual filter classes and return a Component#translatable instead
		return Component.literal("Whoops, forgot to override getDisplayName here I guess");
	}

	@Override
	public ItemStack getContainedStackForItem(ItemStack filterStack, ItemStack keyStack)
	{
		ItemStack copyStack = keyStack.copy();
		GhostItemHelper.setItemGhostAmount(copyStack, 0);
		copyStack.setCount(1);
		return copyStack;
	}

	protected IItemFilter getFilterTypeFromConfig(ItemStack filterStack)
	{
		int state = getCurrentButtonState(filterStack, Constants.BUTTONID.BLACKWHITELIST, 0);
		if (state == 1)
		{
			return new BlacklistItemFilter();
		}

		return new BasicItemFilter();
	}

	@Override
	public IFilterKey getFilterKey(ItemStack filterStack, int slot, ItemStack ghostStack, int amount)
	{
		return new BasicFilterKey(ghostStack, amount);
	}

    public static InventoryFilter getInv(ItemStack filterStack) {
        InventoryFilter ret = new InventoryFilter(9);
        ret.deserializeNBT(RegistryHelper.lookup(), NBTHelper.read(filterStack).getCompound(Constants.NBT.ITEM_INVENTORY));
        return ret;
    }

	@Override
	public IItemFilter getInputItemFilter(ItemStack filterStack, BlockEntity tile, IItemHandler handler)
	{
		IItemFilter testFilter = getFilterTypeFromConfig(filterStack);

		List<IFilterKey> filteredList = new ArrayList<>();
		InventoryFilter inv = getInv(filterStack);

		for (int i = 0; i < inv.getSlots(); i++)
		{
			ItemStack stack = inv.getStackInSlot(i);
			if (stack.isEmpty())
			{
				continue;
			}

			int amount = GhostItemHelper.getItemGhostAmount(stack);
			ItemStack ghostStack = GhostItemHelper.getSingleStackFromGhost(stack);

			IFilterKey key = getFilterKey(filterStack, i, ghostStack, amount);

			filteredList.add(key);
		}

		testFilter.initializeFilter(filteredList, tile, handler, false);
		return testFilter;
	}

	@Override
	public IItemFilter getOutputItemFilter(ItemStack filterStack, BlockEntity tile, IItemHandler handler)
	{
		IItemFilter testFilter = getFilterTypeFromConfig(filterStack);

		List<IFilterKey> filteredList = new ArrayList<>();
		InventoryFilter inv = getInv(filterStack);

		for (int i = 0; i < inv.getSlots(); i++)
		{
			ItemStack stack = inv.getStackInSlot(i);
			if (stack.isEmpty())
			{
				continue;
			}

			int amount = GhostItemHelper.getItemGhostAmount(stack);
			ItemStack ghostStack = GhostItemHelper.getSingleStackFromGhost(stack);
			if (amount == 0)
			{
				amount = Integer.MAX_VALUE;
			}

			IFilterKey key = getFilterKey(filterStack, i, ghostStack, amount);

			filteredList.add(key);
		}

		testFilter.initializeFilter(filteredList, tile, handler, true);

		return testFilter;
	}

	@Override
	public void setGhostItemAmount(ItemStack filterStack, int ghostItemSlot, int amount)
	{
		InventoryFilter inv = getInv(filterStack);
		ItemStack stack = inv.getStackInSlot(ghostItemSlot);
		if (!stack.isEmpty())
		{
			GhostItemHelper.setItemGhostAmount(stack, amount);

			CompoundTag tag = NBTHelper.read(filterStack);

            tag.put(Constants.NBT.ITEM_INVENTORY, inv.serializeNBT(RegistryHelper.lookup()));
            NBTHelper.setTag(filterStack, tag);
		}
	}

	@Override
	public int getCurrentButtonState(ItemStack filterStack, String buttonKey, int ghostItemSlot)
	{
		CompoundTag tag = NBTHelper.read(filterStack);
		if (tag != null)
		{
			if (buttonKey.equals(Constants.BUTTONID.BLACKWHITELIST))
			{
				int state = tag.getInt(Constants.NBT.BLACKWHITELIST);
				return state;
			}
		}

		return -1;
	}

	@Override
	public List<Component> getTextForHoverItem(ItemStack filterStack, String buttonKey, int ghostItemSlot)
	{
		List<Component> componentList = new ArrayList<Component>();

		int currentState = getCurrentButtonState(filterStack, buttonKey, ghostItemSlot);
		if (buttonKey.equals(Constants.BUTTONID.BLACKWHITELIST))
		{
			switch (currentState)
			{
			case 1:
				componentList.add(Component.translatable("filter.bloodmagic.blacklist"));
				break;
			default:
				componentList.add(Component.translatable("filter.bloodmagic.whitelist"));
			}
		}

		return componentList;
	}

	@Override
	public IItemFilter getUninitializedItemFilter(ItemStack filterStack)
	{
		IItemFilter testFilter = getFilterTypeFromConfig(filterStack);

		List<IFilterKey> filteredList = new ArrayList<>();
		InventoryFilter inv = getInv(filterStack);

		for (int i = 0; i < inv.getSlots(); i++)
		{
			ItemStack stack = inv.getStackInSlot(i);
			if (stack.isEmpty())
			{
				continue;
			}

			int amount = GhostItemHelper.getItemGhostAmount(stack);
			ItemStack ghostStack = GhostItemHelper.getSingleStackFromGhost(stack);

			IFilterKey key = getFilterKey(filterStack, i, ghostStack, amount);

			filteredList.add(key);
		}

		testFilter.initializeFilter(filteredList);

		return testFilter;
	}
}
