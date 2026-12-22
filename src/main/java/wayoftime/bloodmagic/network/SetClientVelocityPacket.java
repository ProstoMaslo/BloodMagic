package wayoftime.bloodmagic.network;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import wayoftime.bloodmagic.BloodMagic;

public record SetClientVelocityPacket(double motionX, double motionY, double motionZ) implements CustomPacketPayload
{
	public static final Type<SetClientVelocityPacket> TYPE = new Type<>(BloodMagic.rl("set_client_velocity"));

	public static final StreamCodec<RegistryFriendlyByteBuf, SetClientVelocityPacket> STREAM_CODEC = StreamCodec.composite(ByteBufCodecs.DOUBLE, SetClientVelocityPacket::motionX, ByteBufCodecs.DOUBLE, SetClientVelocityPacket::motionY, ByteBufCodecs.DOUBLE, SetClientVelocityPacket::motionZ, SetClientVelocityPacket::new);

	@Override
	public Type<SetClientVelocityPacket> type()
	{
		return TYPE;
	}
}
