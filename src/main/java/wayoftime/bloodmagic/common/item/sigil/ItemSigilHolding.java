package wayoftime.bloodmagic.common.item.sigil;

import wayoftime.bloodmagic.api.compat.IAltarReader;
import net.minecraft.ChatFormatting;
import net.minecraft.core.NonNullList;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.BlockHitResult;
import wayoftime.bloodmagic.common.container.item.ContainerHolding;
import wayoftime.bloodmagic.common.item.IBindable;
import wayoftime.bloodmagic.common.item.IKeybindable;
import wayoftime.bloodmagic.common.item.inventory.InventoryHolding;
import wayoftime.bloodmagic.util.ClientAccess;
import wayoftime.bloodmagic.util.Constants;
import wayoftime.bloodmagic.util.Utils;
import wayoftime.bloodmagic.util.helper.BindableHelper;
import wayoftime.bloodmagic.util.helper.NBTHelper;
import wayoftime.bloodmagic.util.helper.PlayerHelper;
import wayoftime.bloodmagic.util.helper.RegistryHelper;
import javax.annotation.Nonnull;
import javax.annotation.Nullable;
import java.util.List;
import java.util.function.Supplier;

/**
 * Holds up to five sigils and uses the selected one. While a sigil is used or ticked it takes the holder's place in
 * the player's hand, so it works as if held by itself, and whatever it changed is written back into the holder.
 */
public class ItemSigilHolding extends ItemSigilBase implements IKeybindable, IAltarReader, ISigil.Holding, MenuProvider
{
	public static final int inventorySize = 5;
	/** What the mouse wheel sends for one notch. */
	private static final int WHEEL = 120;

	public ItemSigilHolding()
	{
		super("holding");
	}

	@Override
	public void onKeyPressed(ItemStack stack, Player player, boolean showInChat)
	{
		if (stack != player.getMainHandItem() || player.level().isClientSide)
			return;

		Utils.setUUID(stack);
		player.openMenu(this, buf -> ItemStack.OPTIONAL_STREAM_CODEC.encode(buf, stack));
	}

	@Override
	public void appendHoverText(ItemStack stack, Item.TooltipContext world, List<Component> tooltip, TooltipFlag flag)
	{
		super.appendHoverText(stack, world, tooltip, flag);
		tooltip.add(Component.translatable("tooltip.bloodmagic.sigil.holding.press", ClientAccess.get().holdingKey().copy().withStyle(ChatFormatting.ITALIC)).withStyle(ChatFormatting.GRAY));

		if (!NBTHelper.hasTag(stack))
			return;

		List<ItemStack> inv = getInternalInventory(stack);
		int currentSlot = getCurrentItemOrdinal(stack);
		for (int i = 0; i < inventorySize; i++)
		{
			ItemStack invStack = inv.get(i);
			if (invStack.isEmpty())
				continue;
			Component name = i == currentSlot ? invStack.getHoverName().plainCopy().withStyle(ChatFormatting.ITALIC, ChatFormatting.UNDERLINE) : invStack.getHoverName();
			tooltip.add(Component.translatable("tooltip.bloodmagic.sigil.holding.sigilInSlot", i + 1, name));
		}
	}

	@Override
	public InteractionResult useOn(UseOnContext context)
	{
		Player player = context.getPlayer();
		if (player == null || PlayerHelper.isFakePlayer(player))
			return InteractionResult.FAIL;

		BlockHitResult hit = new BlockHitResult(context.getClickLocation(), context.getClickedFace(), context.getClickedPos(), context.isInside());
		return withSelected(player, context.getHand(), InteractionResult.PASS, () -> player.getItemInHand(context.getHand()).getItem().useOn(new UseOnContext(player, context.getHand(), hit)));
	}

	@Override
	public InteractionResultHolder<ItemStack> use(Level world, Player player, InteractionHand hand)
	{
		ItemStack holder = player.getItemInHand(hand);
		if (PlayerHelper.isFakePlayer(player))
			return InteractionResultHolder.fail(holder);

		InteractionResult result = withSelected(player, hand, InteractionResult.PASS, () -> player.getItemInHand(hand).getItem().use(world, player, hand).getResult());
		return new InteractionResultHolder<>(result, holder);
	}

	private static InteractionResult withSelected(Player player, InteractionHand hand, InteractionResult otherwise, Supplier<InteractionResult> action)
	{
		ItemStack holder = player.getItemInHand(hand);
		int slot = getCurrentItemOrdinal(holder);
		NonNullList<ItemStack> inv = getInternalInventory(holder);
		ItemStack sigil = inv.get(slot);
		if (!(sigil.getItem() instanceof IBindable bindable) || bindable.getBinding(sigil) == null || !BindableHelper.mayUse(player, sigil))
			return otherwise;

		swapHand(player, hand, sigil);
		try
		{
			return action.get();
		} finally
		{
			inv.set(slot, player.getItemInHand(hand));
			swapHand(player, hand, holder);
			if (!player.level().isClientSide)
				saveInventory(holder, inv);
		}
	}

	/** Sets the slot directly: going through the player would play equip sounds and send updates for the brief swap. */
	private static void swapHand(Player player, InteractionHand hand, ItemStack stack)
	{
		Inventory inventory = player.getInventory();
		if (hand == InteractionHand.MAIN_HAND)
			inventory.items.set(inventory.selected, stack);
		else
			inventory.offhand.set(0, stack);
	}

	@Nonnull
	@Override
	public ItemStack getHeldItem(ItemStack holdingStack, @Nullable Player player)
	{
		return getInternalInventory(holdingStack).get(getCurrentItemOrdinal(holdingStack));
	}

	public static void saveInventory(ItemStack holder, NonNullList<ItemStack> inventory)
	{
		CompoundTag tag = NBTHelper.read(holder);
		ContainerHelper.saveAllItems(tag, inventory, RegistryHelper.lookup());
		NBTHelper.setTag(holder, tag);
	}

	@Override
	public void inventoryTick(ItemStack holder, Level world, Entity entity, int itemSlot, boolean isSelected)
	{
		if (world.isClientSide || !(entity instanceof Player player) || !hasActiveSigil(holder))
			return;

		NonNullList<ItemStack> inv = getInternalInventory(holder);
		boolean changed = false;
		for (ItemStack sigil : inv)
		{
			if (!(sigil.getItem() instanceof IBindable bindable) || bindable.getBinding(sigil) == null)
				continue;
			ItemStack before = sigil.copy();
			sigil.getItem().inventoryTick(sigil, world, player, itemSlot, isSelected);
			changed |= !ItemStack.matches(before, sigil);
		}
		if (changed)
			saveInventory(holder, inv);
	}

	/**
	 * Looks at the raw data for a sigil that is switched on or cooling down. Reading the sigils out of the holder is
	 * far more work, and this runs every tick for every holder in every inventory.
	 */
	@SuppressWarnings("deprecation")
	private static boolean hasActiveSigil(ItemStack holder)
	{
		ListTag items = holder.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY).getUnsafe().getList("Items", Tag.TAG_COMPOUND);
		for (int i = 0; i < items.size(); i++)
		{
			CompoundTag data = items.getCompound(i).getCompound("components").getCompound("minecraft:custom_data");
			if (data.getBoolean(Constants.NBT.ACTIVATED) || data.getInt(Constants.NBT.TICKS_REMAINING) > 0)
				return true;
		}
		return false;
	}

	public static int next(int slot)
	{
		return (slot + 1) % inventorySize;
	}

	public static int prev(int slot)
	{
		return (slot + inventorySize - 1) % inventorySize;
	}

	public static ItemStack getItemStackInSlot(ItemStack holder, int slot)
	{
		return holder.getItem() instanceof ItemSigilHolding ? getInternalInventory(holder).get(Mth.clamp(slot, 0, inventorySize - 1)) : ItemStack.EMPTY;
	}

	public static int getCurrentItemOrdinal(ItemStack holder)
	{
		CompoundTag tag = NBTHelper.read(holder);
		return tag.contains(Constants.NBT.CURRENT_SIGIL) ? Mth.clamp(tag.getInt(Constants.NBT.CURRENT_SIGIL), 0, inventorySize - 1) : inventorySize - 1;
	}

	public static NonNullList<ItemStack> getInternalInventory(ItemStack holder)
	{
		NonNullList<ItemStack> inv = NonNullList.withSize(inventorySize, ItemStack.EMPTY);
		ContainerHelper.loadAllItems(NBTHelper.read(holder), inv, RegistryHelper.lookup());
		return inv;
	}

	/** A mode is either a slot to select or one notch of the mouse wheel. */
	public static boolean isValidMode(int mode)
	{
		return mode == WHEEL || mode == -WHEEL || mode >= 0 && mode < inventorySize;
	}

	public static void cycleToNextSigil(ItemStack holder, int mode)
	{
		if (!(holder.getItem() instanceof ItemSigilHolding) || !isValidMode(mode))
			return;

		int slot = mode;
		if (mode == WHEEL || mode == -WHEEL)
		{
			NonNullList<ItemStack> inv = getInternalInventory(holder);
			slot = getCurrentItemOrdinal(holder);
			for (int i = 0; i < inventorySize; i++)
			{
				slot = mode < 0 ? next(slot) : prev(slot);
				if (!inv.get(slot).isEmpty())
					break;
			}
		}
		NBTHelper.putInt(holder, Constants.NBT.CURRENT_SIGIL, slot);
	}

	@Override
	public AbstractContainerMenu createMenu(int windowId, Inventory playerInventory, Player player)
	{
		return new ContainerHolding(windowId, player, playerInventory, new InventoryHolding(player.getMainHandItem()));
	}

	@Override
	public Component getDisplayName()
	{
		return getDescription();
	}
}
