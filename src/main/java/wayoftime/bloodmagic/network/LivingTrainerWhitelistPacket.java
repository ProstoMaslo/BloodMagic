package wayoftime.bloodmagic.network;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import wayoftime.bloodmagic.BloodMagic;
import wayoftime.bloodmagic.common.container.item.ContainerTrainingBracelet;
import wayoftime.bloodmagic.common.item.ItemLivingTrainer;

public record LivingTrainerWhitelistPacket(boolean isWhitelist) implements CustomPacketPayload
{
	public static final Type<LivingTrainerWhitelistPacket> TYPE = new Type<>(BloodMagic.rl("living_trainer_whitelist"));

	public static final StreamCodec<RegistryFriendlyByteBuf, LivingTrainerWhitelistPacket> STREAM_CODEC = StreamCodec.composite(ByteBufCodecs.BOOL, LivingTrainerWhitelistPacket::isWhitelist, LivingTrainerWhitelistPacket::new);

	@Override
	public Type<LivingTrainerWhitelistPacket> type()
	{
		return TYPE;
	}

	public void handle(ServerPlayer player)
	{
		if (!(PacketGuard.openMenu(player, ContainerTrainingBracelet.class) instanceof ContainerTrainingBracelet menu))
			return;

		ItemStack stack = menu.trainerStack;
		if (stack.getItem() instanceof ItemLivingTrainer trainer)
			trainer.setIsWhitelist(stack, isWhitelist);
	}
}
