package wayoftime.bloodmagic.network;

import java.util.List;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ComponentSerialization;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import wayoftime.bloodmagic.BloodMagic;

/**
 * Chat lines that replace the ones sent this way before.
 */
public record NoSpamChatPacket(List<Component> lines) implements CustomPacketPayload
{
	public static final Type<NoSpamChatPacket> TYPE = new Type<>(BloodMagic.rl("no_spam_chat"));

	public static final StreamCodec<RegistryFriendlyByteBuf, NoSpamChatPacket> STREAM_CODEC = StreamCodec.composite(ComponentSerialization.STREAM_CODEC.apply(ByteBufCodecs.list()), NoSpamChatPacket::lines, NoSpamChatPacket::new);

	@Override
	public Type<NoSpamChatPacket> type()
	{
		return TYPE;
	}
}
