package wayoftime.bloodmagic.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import wayoftime.bloodmagic.client.hud.GuiEditHUD;
import wayoftime.bloodmagic.client.key.KeyBindings;
import wayoftime.bloodmagic.common.tile.TileMasterRitualStone;
import wayoftime.bloodmagic.ritual.Ritual;
import wayoftime.bloodmagic.util.ClientAccess;

import javax.annotation.Nullable;

final class ClientAccessImpl implements ClientAccess
{
	@Nullable
	@Override
	public Player player()
	{
		return Minecraft.getInstance().player;
	}

	@Override
	public Component holdingKey()
	{
		return KeyBindings.OPEN_HOLDING.getKey().getTranslatedKeyMessage();
	}

	@Override
	public void setDayTime(Level level, long time)
	{
		if (level instanceof ClientLevel clientLevel)
			clientLevel.setDayTime(time);
	}

	@Override
	public void openHudEditor()
	{
		Minecraft minecraft = Minecraft.getInstance();
		minecraft.setScreen(new GuiEditHUD(minecraft.screen));
	}

	@Override
	public void showRitual(TileMasterRitualStone stone, Ritual ritual, Direction direction)
	{
		ClientHandler.setRitualHolo(stone, ritual, direction, true);
	}

	@Override
	public void hideRitual()
	{
		ClientHandler.setRitualHoloToNull();
	}

	@Override
	public void showRitualRange(TileMasterRitualStone stone)
	{
		ClientHandler.setRitualRangeHolo(stone, true);
	}
}
