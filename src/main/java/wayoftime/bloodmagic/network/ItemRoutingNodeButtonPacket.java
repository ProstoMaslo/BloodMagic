package wayoftime.bloodmagic.network;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;
import wayoftime.bloodmagic.BloodMagic;
import wayoftime.bloodmagic.common.container.tile.ContainerItemRoutingNode;

/**
 * A button of the routing node screen: 0 to 5 choose a side, the two others change its priority.
 * The node is the one whose menu the sender has open.
 */
public record ItemRoutingNodeButtonPacket(int button) implements CustomPacketPayload
{
	public static final Type<ItemRoutingNodeButtonPacket> TYPE = new Type<>(BloodMagic.rl("item_routing_node_button"));

	public static final StreamCodec<RegistryFriendlyByteBuf, ItemRoutingNodeButtonPacket> STREAM_CODEC = StreamCodec.composite(ByteBufCodecs.VAR_INT, ItemRoutingNodeButtonPacket::button, ItemRoutingNodeButtonPacket::new);

	public static final int INCREASE_PRIORITY = 6;
	public static final int DECREASE_PRIORITY = 7;

	@Override
	public Type<ItemRoutingNodeButtonPacket> type()
	{
		return TYPE;
	}

	public void handle(ServerPlayer player)
	{
		if (!(PacketGuard.openMenu(player, ContainerItemRoutingNode.class) instanceof ContainerItemRoutingNode menu))
			return;

		switch (button)
		{
		case 0, 1, 2, 3, 4, 5 -> menu.tileNode.swapFilters(button);
		case INCREASE_PRIORITY -> menu.tileNode.incrementCurrentPriotiryToMaximum(9);
		case DECREASE_PRIORITY -> menu.tileNode.decrementCurrentPriority();
		default ->
		{
		}
		}
	}
}
