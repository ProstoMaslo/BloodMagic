package wayoftime.bloodmagic.gametest;

import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.AABB;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.AttackEntityEvent;
import net.neoforged.neoforge.event.level.BlockEvent;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/** Stands in for a claim mod: inside a claim only its owner may break, place and attack. */
@EventBusSubscriber(modid = BloodMagicTests.MODID)
public class Claims
{
	private static final Map<AABB, UUID> CLAIMS = new ConcurrentHashMap<>();

	/** Claims the whole arena of the test until the server stops. Arenas are never used twice. */
	public static UUID claimArena(GameTestHelper helper)
	{
		UUID owner = UUID.randomUUID();
		CLAIMS.put(helper.getBounds().inflate(1), owner);
		return owner;
	}

	private static boolean forbidden(BlockPos pos, Entity actor)
	{
		return CLAIMS.entrySet().stream().anyMatch(claim -> claim.getKey().contains(pos.getCenter()) && (actor == null || !claim.getValue().equals(actor.getUUID())));
	}

	@SubscribeEvent
	public static void onBreak(BlockEvent.BreakEvent event)
	{
		if (forbidden(event.getPos(), event.getPlayer()))
			event.setCanceled(true);
	}

	@SubscribeEvent
	public static void onPlace(BlockEvent.EntityPlaceEvent event)
	{
		if (forbidden(event.getPos(), event.getEntity()))
			event.setCanceled(true);
	}

	@SubscribeEvent
	public static void onAttack(AttackEntityEvent event)
	{
		if (forbidden(event.getTarget().blockPosition(), event.getEntity()))
			event.setCanceled(true);
	}
}
