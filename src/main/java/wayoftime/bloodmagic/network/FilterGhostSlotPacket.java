package wayoftime.bloodmagic.network;

import java.util.List;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import wayoftime.bloodmagic.BloodMagic;
import wayoftime.bloodmagic.common.container.item.ContainerFilter;

/**
 * Puts an item dragged from an item list into a ghost slot of the filter whose menu the sender has open.
 */
public record FilterGhostSlotPacket(int ghostSlot, ItemStack stack) implements CustomPacketPayload
{
	public static final Type<FilterGhostSlotPacket> TYPE = new Type<>(BloodMagic.rl("filter_ghost_slot"));

	public static final StreamCodec<RegistryFriendlyByteBuf, FilterGhostSlotPacket> STREAM_CODEC = StreamCodec.composite(ByteBufCodecs.VAR_INT, FilterGhostSlotPacket::ghostSlot, ItemStack.OPTIONAL_STREAM_CODEC, FilterGhostSlotPacket::stack, FilterGhostSlotPacket::new);

	private static final List<DataComponentType<?>> KEPT = List.of(DataComponents.ENCHANTMENTS, DataComponents.STORED_ENCHANTMENTS, DataComponents.POTION_CONTENTS);

	@Override
	public Type<FilterGhostSlotPacket> type()
	{
		return TYPE;
	}

	public void handle(ServerPlayer player)
	{
		if (PacketGuard.openMenu(player, ContainerFilter.class) instanceof ContainerFilter menu && ghostSlot >= 0 && ghostSlot < menu.inventoryFilter.getSlots())
			menu.inventoryFilter.setStackInSlot(ghostSlot, sanitize(stack));
	}

	/**
	 * The stack comes from the client, so only what a filter can match on is kept of
	 * it: one item, its enchantments and its potion.
	 */
	public static ItemStack sanitize(ItemStack stack)
	{
		if (stack.isEmpty())
			return ItemStack.EMPTY;

		ItemStack clean = new ItemStack(stack.getItem());
		for (DataComponentType<?> type : KEPT)
			copy(type, stack, clean);
		return clean;
	}

	private static <T> void copy(DataComponentType<T> type, ItemStack from, ItemStack to)
	{
		T value = from.get(type);
		if (value != null)
			to.set(type, value);
	}
}
