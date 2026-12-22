package wayoftime.bloodmagic.util.helper;

import wayoftime.bloodmagic.ConfigManager;
import net.minecraft.network.chat.Component;

import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.nbt.CompoundTag;
import wayoftime.bloodmagic.core.data.Binding;
import wayoftime.bloodmagic.event.ItemBindEvent;
import wayoftime.bloodmagic.util.Constants;

public class BindableHelper
{

	public static void applyBinding(ItemStack stack, Player player)
	{
		Binding binding = new Binding(player.getGameProfile().getId(), player.getGameProfile().getName());
		applyBinding(stack, binding);
	}

	public static void applyBinding(ItemStack stack, Binding binding)
	{
		if (!NBTHelper.hasTag(stack))
			NBTHelper.setTag(stack, new CompoundTag());

		NBTHelper.put(stack, "binding", binding.serializeNBT());
	}

	/**
	 * Sets the Owner Name of the item without checking if it is already bound. Also
	 * bypasses {@link ItemBindEvent}.
	 *
	 * @param stack     - The ItemStack to bind
	 * @param ownerName - The username to bind the ItemStack to
	 */
	public static void setItemOwnerName(ItemStack stack, String ownerName)
	{

		NBTHelper.putString(stack, Constants.NBT.OWNER_NAME, ownerName);
	}

	/**
	 * Sets the Owner UUID of the item without checking if it is already bound. Also
	 * bypasses {@link ItemBindEvent}.
	 *
	 * @param stack     - The ItemStack to bind
	 * @param ownerUUID - The UUID to bind the ItemStack to
	 */
	public static void setItemOwnerUUID(ItemStack stack, String ownerUUID)
	{

		NBTHelper.putString(stack, Constants.NBT.OWNER_UUID, ownerUUID);
	}

	/** Whether the player may spend the life essence behind the item: it is their own, or the server allows lending. */
	public static boolean mayUse(Player player, ItemStack stack)
	{
		Binding binding = Binding.fromStack(stack);
		return binding == null || binding.getOwnerId().equals(player.getUUID()) || !ConfigManager.COMMON.requireBindingOwner.get();
	}

	/** Like {@link #mayUse}, and tells the player why nothing happens. */
	public static boolean checkUse(Player player, ItemStack stack)
	{
		if (mayUse(player, stack))
			return true;
		if (!player.level().isClientSide)
			player.displayClientMessage(Component.translatable("chat.bloodmagic.boundToOther", Binding.fromStack(stack).getOwnerName()), true);
		return false;
	}
}
