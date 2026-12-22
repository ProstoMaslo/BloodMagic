package wayoftime.bloodmagic.network;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import wayoftime.bloodmagic.BloodMagic;
import wayoftime.bloodmagic.common.item.sigil.ItemSigilHolding;

public record SigilHoldingPacket(int slot, int mode) implements CustomPacketPayload
{
	public static final Type<SigilHoldingPacket> TYPE = new Type<>(BloodMagic.rl("sigil_holding"));

	public static final StreamCodec<RegistryFriendlyByteBuf, SigilHoldingPacket> STREAM_CODEC = StreamCodec.composite(ByteBufCodecs.VAR_INT, SigilHoldingPacket::slot, ByteBufCodecs.INT, SigilHoldingPacket::mode, SigilHoldingPacket::new);

	@Override
	public Type<SigilHoldingPacket> type()
	{
		return TYPE;
	}

	public void handle(ServerPlayer player)
	{
		ItemStack stack = PacketGuard.hotbarStack(player, slot);
		if (stack.getItem() instanceof ItemSigilHolding && ItemSigilHolding.isValidMode(mode))
			ItemSigilHolding.cycleToNextSigil(stack, mode);
	}
}
