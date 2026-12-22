package wayoftime.bloodmagic.network;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import wayoftime.bloodmagic.BloodMagic;
import wayoftime.bloodmagic.api.compat.EnumDemonWillType;
import wayoftime.bloodmagic.will.DemonWillHolder;

public record DemonAuraClientPacket(DemonWillHolder will) implements CustomPacketPayload
{
	public static final Type<DemonAuraClientPacket> TYPE = new Type<>(BloodMagic.rl("demon_aura_client"));

	public static final StreamCodec<RegistryFriendlyByteBuf, DemonAuraClientPacket> STREAM_CODEC = StreamCodec.of(DemonAuraClientPacket::encode, DemonAuraClientPacket::decode);

	private static void encode(RegistryFriendlyByteBuf buf, DemonAuraClientPacket packet)
	{
		for (EnumDemonWillType type : EnumDemonWillType.values())
			buf.writeDouble(packet.will.willMap.getOrDefault(type, 0D));
	}

	private static DemonAuraClientPacket decode(RegistryFriendlyByteBuf buf)
	{
		DemonWillHolder holder = new DemonWillHolder();
		for (EnumDemonWillType type : EnumDemonWillType.values())
			holder.willMap.put(type, buf.readDouble());
		return new DemonAuraClientPacket(holder);
	}

	@Override
	public Type<DemonAuraClientPacket> type()
	{
		return TYPE;
	}
}
