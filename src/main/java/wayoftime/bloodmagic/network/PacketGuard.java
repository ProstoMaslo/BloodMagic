package wayoftime.bloodmagic.network;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;

/**
 * The checks every packet from a client goes through before the server acts on it.
 */
public final class PacketGuard
{
	private static final RateLimiter LIMITER = new RateLimiter(40, 1);

	private PacketGuard()
	{
	}

	/**
	 * @return whether the sender may act at all now: alive, not spectating and not
	 *         flooding.
	 */
	public static boolean mayAct(ServerPlayer player)
	{
		if (!LIMITER.tryAcquire(player.getUUID(), player.server.getTickCount()))
			return false;
		return player.isAlive() && !player.isSpectator();
	}

	/**
	 * @return the menu the player really has open, if it is of this type and may still
	 *         be used from where the player stands, and otherwise null.
	 */
	public static <T extends AbstractContainerMenu> T openMenu(ServerPlayer player, Class<T> type)
	{
		AbstractContainerMenu menu = player.containerMenu;
		return type.isInstance(menu) && menu.stillValid(player) ? type.cast(menu) : null;
	}

	public static ItemStack hotbarStack(ServerPlayer player, int slot)
	{
		return Inventory.isHotbarSlot(slot) ? player.getInventory().getItem(slot) : ItemStack.EMPTY;
	}

	public static void forget(ServerPlayer player)
	{
		LIMITER.forget(player.getUUID());
	}
}
