package wayoftime.bloodmagic.network;

import net.minecraft.core.BlockPos;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.neoforged.neoforge.fluids.FluidStack;
import wayoftime.bloodmagic.BloodMagic;
import wayoftime.bloodmagic.common.tile.TileAlchemicalReactionChamber;

public record ARCTanksPacket(BlockPos pos, FluidStack input, FluidStack output) implements CustomPacketPayload
{
	public static final Type<ARCTanksPacket> TYPE = new Type<>(BloodMagic.rl("arctanks"));

	public static final StreamCodec<RegistryFriendlyByteBuf, ARCTanksPacket> STREAM_CODEC = StreamCodec.composite(BlockPos.STREAM_CODEC, ARCTanksPacket::pos, FluidStack.OPTIONAL_STREAM_CODEC, ARCTanksPacket::input, FluidStack.OPTIONAL_STREAM_CODEC, ARCTanksPacket::output, ARCTanksPacket::new);

	public ARCTanksPacket(TileAlchemicalReactionChamber tile)
	{
		this(tile.getBlockPos(), tile.inputTank.getFluid().copy(), tile.outputTank.getFluid().copy());
	}

	@Override
	public Type<ARCTanksPacket> type()
	{
		return TYPE;
	}
}
