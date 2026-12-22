package wayoftime.bloodmagic.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.chat.Component;
import wayoftime.bloodmagic.common.tile.TileAlchemicalReactionChamber;
import wayoftime.bloodmagic.common.tile.TileAlchemyTable;
import wayoftime.bloodmagic.network.ARCTanksPacket;
import wayoftime.bloodmagic.network.AlchemyTableFlagPacket;
import wayoftime.bloodmagic.network.ClientPayloadHandler;
import wayoftime.bloodmagic.network.DemonAuraClientPacket;
import wayoftime.bloodmagic.network.NoSpamChatPacket;
import wayoftime.bloodmagic.network.SetClientHealthPacket;
import wayoftime.bloodmagic.network.SetClientVelocityPacket;

public class ClientPayloads implements ClientPayloadHandler
{
	@Override
	public void arcTanks(ARCTanksPacket packet)
	{
		ClientLevel level = Minecraft.getInstance().level;
		if (level != null && level.getBlockEntity(packet.pos()) instanceof TileAlchemicalReactionChamber arc)
		{
			arc.inputTank.setFluid(packet.input());
			arc.outputTank.setFluid(packet.output());
		}
	}

	@Override
	public void alchemyTableFlags(AlchemyTableFlagPacket packet)
	{
		ClientLevel level = Minecraft.getInstance().level;
		if (level != null && level.getBlockEntity(packet.pos()) instanceof TileAlchemyTable table)
		{
			table.setOrbFlagForGui(packet.orbFlag());
			table.setLPFlagForGui(packet.lpFlag());
			if (!packet.orbFlag() && !packet.lpFlag())
				table.burnTime = 0;
		}
	}

	@Override
	public void demonAura(DemonAuraClientPacket packet)
	{
		ClientHandler.currentAura = packet.will();
	}

	@Override
	public void health(SetClientHealthPacket packet)
	{
		LocalPlayer player = Minecraft.getInstance().player;
		if (player != null)
			player.setHealth(packet.health());
	}

	@Override
	public void velocity(SetClientVelocityPacket packet)
	{
		LocalPlayer player = Minecraft.getInstance().player;
		if (player != null)
			player.setDeltaMovement(packet.motionX(), packet.motionY(), packet.motionZ());
	}

	@Override
	public void noSpamChat(NoSpamChatPacket packet)
	{
		for (Component line : packet.lines())
			Minecraft.getInstance().gui.getChat().addMessage(line);
	}
}
