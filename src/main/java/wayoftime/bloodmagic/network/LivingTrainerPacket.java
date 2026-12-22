package wayoftime.bloodmagic.network;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemStack;
import wayoftime.bloodmagic.BloodMagic;
import wayoftime.bloodmagic.common.container.item.ContainerTrainingBracelet;
import wayoftime.bloodmagic.common.item.ItemLivingTrainer;

/**
 * Sets the level limit of one upgrade in the training bracelet whose menu the sender has open.
 */
public record LivingTrainerPacket(int ghostSlot, int level) implements CustomPacketPayload
{
	public static final Type<LivingTrainerPacket> TYPE = new Type<>(BloodMagic.rl("living_trainer"));

	public static final StreamCodec<RegistryFriendlyByteBuf, LivingTrainerPacket> STREAM_CODEC = StreamCodec.composite(ByteBufCodecs.VAR_INT, LivingTrainerPacket::ghostSlot, ByteBufCodecs.VAR_INT, LivingTrainerPacket::level, LivingTrainerPacket::new);

	@Override
	public Type<LivingTrainerPacket> type()
	{
		return TYPE;
	}

	public void handle(ServerPlayer player)
	{
		if (!(PacketGuard.openMenu(player, ContainerTrainingBracelet.class) instanceof ContainerTrainingBracelet menu))
			return;
		if (ghostSlot < 0 || ghostSlot >= menu.inventoryTrainer.getContainerSize())
			return;

		ItemStack stack = menu.trainerStack;
		if (stack.getItem() instanceof ItemLivingTrainer trainer)
			trainer.setTomeLevel(stack, ghostSlot, Mth.clamp(level, 0, 100));
	}
}
