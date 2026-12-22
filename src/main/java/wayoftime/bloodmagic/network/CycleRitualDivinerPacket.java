package wayoftime.bloodmagic.network;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import wayoftime.bloodmagic.BloodMagic;
import wayoftime.bloodmagic.common.item.ItemRitualDiviner;

public record CycleRitualDivinerPacket(int slot) implements CustomPacketPayload
{
	public static final Type<CycleRitualDivinerPacket> TYPE = new Type<>(BloodMagic.rl("cycle_ritual_diviner"));

	public static final StreamCodec<RegistryFriendlyByteBuf, CycleRitualDivinerPacket> STREAM_CODEC = StreamCodec.composite(ByteBufCodecs.VAR_INT, CycleRitualDivinerPacket::slot, CycleRitualDivinerPacket::new);

	@Override
	public Type<CycleRitualDivinerPacket> type()
	{
		return TYPE;
	}

	public void handle(ServerPlayer player)
	{
		ItemStack stack = PacketGuard.hotbarStack(player, slot);
		if (stack.getItem() instanceof ItemRitualDiviner diviner)
			diviner.cycleRitual(stack, player, true);
	}
}
