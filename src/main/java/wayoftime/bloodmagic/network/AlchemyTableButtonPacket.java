package wayoftime.bloodmagic.network;

import net.minecraft.core.Direction;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;
import wayoftime.bloodmagic.BloodMagic;
import wayoftime.bloodmagic.common.container.tile.ContainerAlchemyTable;

/**
 * Opens or closes one side of an alchemy table for one slot.
 * The table is the one whose menu the sender has open; the client does not get to name a position.
 */
public record AlchemyTableButtonPacket(int slot, Direction dir, boolean enable) implements CustomPacketPayload
{
	public static final Type<AlchemyTableButtonPacket> TYPE = new Type<>(BloodMagic.rl("alchemy_table_button"));

	public static final StreamCodec<RegistryFriendlyByteBuf, AlchemyTableButtonPacket> STREAM_CODEC = StreamCodec.composite(ByteBufCodecs.VAR_INT, AlchemyTableButtonPacket::slot, Direction.STREAM_CODEC, AlchemyTableButtonPacket::dir, ByteBufCodecs.BOOL, AlchemyTableButtonPacket::enable, AlchemyTableButtonPacket::new);

	@Override
	public Type<AlchemyTableButtonPacket> type()
	{
		return TYPE;
	}

	public void handle(ServerPlayer player)
	{
		if (slot >= 0 && slot < 8 && PacketGuard.openMenu(player, ContainerAlchemyTable.class) instanceof ContainerAlchemyTable menu)
			menu.tileTable.setSlotEnabled(enable, slot, dir);
	}
}
