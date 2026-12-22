package wayoftime.bloodmagic.network;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import wayoftime.bloodmagic.BloodMagic;

public record SetClientHealthPacket(float health) implements CustomPacketPayload
{
	public static final Type<SetClientHealthPacket> TYPE = new Type<>(BloodMagic.rl("set_client_health"));

	public static final StreamCodec<RegistryFriendlyByteBuf, SetClientHealthPacket> STREAM_CODEC = StreamCodec.composite(ByteBufCodecs.FLOAT, SetClientHealthPacket::health, SetClientHealthPacket::new);

	@Override
	public Type<SetClientHealthPacket> type()
	{
		return TYPE;
	}
}
