package wayoftime.bloodmagic.util;

import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import wayoftime.bloodmagic.common.tile.TileMasterRitualStone;
import wayoftime.bloodmagic.ritual.Ritual;

import javax.annotation.Nullable;

/**
 * What code shared by both sides may ask of the client. The client replaces {@link #get()} when it starts; on a
 * dedicated server, whose jar holds no client classes, every call does nothing.
 */
public interface ClientAccess
{
	static ClientAccess get()
	{
		return Holder.instance;
	}

	static void set(ClientAccess access)
	{
		Holder.instance = access;
	}

	@Nullable
	default Player player()
	{
		return null;
	}

	/** The key that opens the Sigil of Holding, as the player has it bound. */
	default Component holdingKey()
	{
		return Component.empty();
	}

	default void setDayTime(Level level, long time)
	{
	}

	default void openHudEditor()
	{
	}

	default void showRitual(TileMasterRitualStone stone, Ritual ritual, Direction direction)
	{
	}

	default void hideRitual()
	{
	}

	default void showRitualRange(TileMasterRitualStone stone)
	{
	}

	final class Holder
	{
		private static ClientAccess instance = new ClientAccess()
		{
		};

		private Holder()
		{
		}
	}
}
