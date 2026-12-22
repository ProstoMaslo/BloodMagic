package wayoftime.bloodmagic.network;

import net.minecraft.core.BlockPos;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.neoforged.neoforge.common.util.FakePlayer;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;

import java.util.function.BiConsumer;

public class BloodMagicPacketHandler
{
	private static final String PROTOCOL_VERSION = "2";

	private static ClientPayloadHandler client;

	public static void setClientHandler(ClientPayloadHandler handler)
	{
		client = handler;
	}

	public void register(RegisterPayloadHandlersEvent event)
	{
		PayloadRegistrar registrar = event.registrar(PROTOCOL_VERSION);

		toClient(registrar, NoSpamChatPacket.TYPE, NoSpamChatPacket.STREAM_CODEC, ClientPayloadHandler::noSpamChat);
		toClient(registrar, ARCTanksPacket.TYPE, ARCTanksPacket.STREAM_CODEC, ClientPayloadHandler::arcTanks);
		toClient(registrar, DemonAuraClientPacket.TYPE, DemonAuraClientPacket.STREAM_CODEC, ClientPayloadHandler::demonAura);
		toClient(registrar, SetClientHealthPacket.TYPE, SetClientHealthPacket.STREAM_CODEC, ClientPayloadHandler::health);
		toClient(registrar, SetClientVelocityPacket.TYPE, SetClientVelocityPacket.STREAM_CODEC, ClientPayloadHandler::velocity);
		toClient(registrar, AlchemyTableFlagPacket.TYPE, AlchemyTableFlagPacket.STREAM_CODEC, ClientPayloadHandler::alchemyTableFlags);

		toServer(registrar, KeyProcessorPacket.TYPE, KeyProcessorPacket.STREAM_CODEC, KeyProcessorPacket::handle);
		toServer(registrar, SigilHoldingPacket.TYPE, SigilHoldingPacket.STREAM_CODEC, SigilHoldingPacket::handle);
		toServer(registrar, AlchemyTableButtonPacket.TYPE, AlchemyTableButtonPacket.STREAM_CODEC, AlchemyTableButtonPacket::handle);
		toServer(registrar, ItemRoutingNodeButtonPacket.TYPE, ItemRoutingNodeButtonPacket.STREAM_CODEC, ItemRoutingNodeButtonPacket::handle);
		toServer(registrar, LivingTrainerPacket.TYPE, LivingTrainerPacket.STREAM_CODEC, LivingTrainerPacket::handle);
		toServer(registrar, LivingTrainerWhitelistPacket.TYPE, LivingTrainerWhitelistPacket.STREAM_CODEC, LivingTrainerWhitelistPacket::handle);
		toServer(registrar, CycleRitualDivinerPacket.TYPE, CycleRitualDivinerPacket.STREAM_CODEC, CycleRitualDivinerPacket::handle);
		toServer(registrar, FilterGhostSlotPacket.TYPE, FilterGhostSlotPacket.STREAM_CODEC, FilterGhostSlotPacket::handle);
	}

	private static <T extends CustomPacketPayload> void toClient(PayloadRegistrar registrar, CustomPacketPayload.Type<T> type, StreamCodec<RegistryFriendlyByteBuf, T> codec, BiConsumer<ClientPayloadHandler, T> handler)
	{
		registrar.playToClient(type, codec, (packet, context) -> {
			if (client != null)
				handler.accept(client, packet);
		});
	}

	/**
	 * Handlers run on the server thread. Nothing a client sends reaches a handler
	 * without passing {@link PacketGuard#mayAct}.
	 */
	private static <T extends CustomPacketPayload> void toServer(PayloadRegistrar registrar, CustomPacketPayload.Type<T> type, StreamCodec<RegistryFriendlyByteBuf, T> codec, BiConsumer<T, ServerPlayer> handler)
	{
		registrar.playToServer(type, codec, (packet, context) -> {
			if (context.player() instanceof ServerPlayer player && PacketGuard.mayAct(player))
				handler.accept(packet, player);
		});
	}

	public void sendTo(CustomPacketPayload message, ServerPlayer player)
	{
		// A fake player has no connection to send to.
		if (!(player instanceof FakePlayer))
			PacketDistributor.sendToPlayer(player, message);
	}

	public void sendToServer(CustomPacketPayload message)
	{
		PacketDistributor.sendToServer(message);
	}

	public void sendToAllTracking(CustomPacketPayload message, BlockEntity tile)
	{
		sendToAllTracking(message, tile.getLevel(), tile.getBlockPos());
	}

	public void sendToAllTracking(CustomPacketPayload message, Level level, BlockPos pos)
	{
		if (level instanceof ServerLevel serverLevel)
			PacketDistributor.sendToPlayersTrackingChunk(serverLevel, new ChunkPos(pos), message);
	}
}
