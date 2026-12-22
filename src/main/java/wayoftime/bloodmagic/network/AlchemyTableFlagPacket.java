package wayoftime.bloodmagic.network;

import net.minecraft.core.BlockPos;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import wayoftime.bloodmagic.BloodMagic;
import wayoftime.bloodmagic.common.tile.TileAlchemyTable;

public record AlchemyTableFlagPacket(BlockPos pos, boolean orbFlag, boolean lpFlag) implements CustomPacketPayload
{
	public static final Type<AlchemyTableFlagPacket> TYPE = new Type<>(BloodMagic.rl("alchemy_table_flag"));

	public static final StreamCodec<RegistryFriendlyByteBuf, AlchemyTableFlagPacket> STREAM_CODEC = StreamCodec.composite(BlockPos.STREAM_CODEC, AlchemyTableFlagPacket::pos, ByteBufCodecs.BOOL, AlchemyTableFlagPacket::orbFlag, ByteBufCodecs.BOOL, AlchemyTableFlagPacket::lpFlag, AlchemyTableFlagPacket::new);

	public AlchemyTableFlagPacket(TileAlchemyTable tile)
	{
		this(tile.getBlockPos(), tile.getOrbFlagForGui(), tile.getLPFlagforGui());
	}

	@Override
	public Type<AlchemyTableFlagPacket> type()
	{
		return TYPE;
	}
}
