package wayoftime.bloodmagic.network;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import wayoftime.bloodmagic.BloodMagic;
import wayoftime.bloodmagic.common.item.IKeybindable;

/**
 * The sender pressed the "open" key while holding an item that reacts to it.
 */
public record KeyProcessorPacket(boolean showInChat) implements CustomPacketPayload
{
	public static final Type<KeyProcessorPacket> TYPE = new Type<>(BloodMagic.rl("key_processor"));

	public static final StreamCodec<RegistryFriendlyByteBuf, KeyProcessorPacket> STREAM_CODEC = StreamCodec.composite(ByteBufCodecs.BOOL, KeyProcessorPacket::showInChat, KeyProcessorPacket::new);

	@Override
	public Type<KeyProcessorPacket> type()
	{
		return TYPE;
	}

	public void handle(ServerPlayer player)
	{
		ItemStack stack = player.getMainHandItem();
		if (stack.getItem() instanceof IKeybindable keybindable)
			keybindable.onKeyPressed(stack, player, showInChat);
	}
}
