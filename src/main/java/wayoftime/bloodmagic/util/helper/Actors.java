package wayoftime.bloodmagic.util.helper;

import net.minecraft.world.level.Level;
import net.minecraft.resources.ResourceKey;

import net.minecraft.core.BlockPos;
import java.util.HashMap;

import java.util.Map;
import com.mojang.authlib.GameProfile;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.OwnableEntity;
import net.minecraft.world.entity.TraceableEntity;
import net.minecraft.world.entity.player.Player;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.common.util.FakePlayer;
import net.neoforged.neoforge.common.util.FakePlayerFactory;
import net.neoforged.neoforge.event.entity.player.AttackEntityEvent;
import javax.annotation.Nullable;
import java.nio.charset.StandardCharsets;
import java.util.Optional;
import java.util.UUID;

/**
 * Finds the player that something the mod does should count for, so that claims, protection and logs judge a ritual
 * or a machine by the rights of whoever owns it.
 * <ul>
 * <li>Owner online: the player.</li>
 * <li>Owner offline: a fake player with the owner's id and name, which has exactly the owner's rights.</li>
 * <li>No owner known, as with blocks from an old world: a fixed fake player that owns nothing and is a member nowhere.</li>
 * </ul>
 */
public final class Actors
{
	public static final GameProfile NOBODY = new GameProfile(UUID.nameUUIDFromBytes("bloodmagic:nobody".getBytes(StandardCharsets.UTF_8)), "[BloodMagic]");

	private static final int CONTAINER_TICKS = 200;
	/** When each question was answered; negative for a no. Only the server thread asks. */
	private static final Map<ContainerKey, Long> CONTAINERS = new HashMap<>();

	private Actors()
	{
	}

	public static ServerPlayer resolve(ServerLevel level, @Nullable UUID owner)
	{
		if (owner == null || owner.equals(NOBODY.getId()))
			return FakePlayerFactory.get(level, NOBODY);

		ServerPlayer online = level.getServer().getPlayerList().getPlayer(owner);
		if (online != null)
			return online;

		// The cache only looks at names this server has already seen and never asks the network.
		Optional<GameProfile> known = Optional.ofNullable(level.getServer().getProfileCache()).flatMap(cache -> cache.get(owner));
		return FakePlayerFactory.get(level, new GameProfile(owner, known.map(GameProfile::getName).orElse("[BloodMagic]")));
	}

	/** The player behind an entity: itself, whoever shot or threw it, or whoever owns it. */
	@Nullable
	public static UUID ownerOf(@Nullable Entity entity)
	{
		if (entity instanceof Player)
			return entity.getUUID();
		if (entity instanceof OwnableEntity pet && pet.getOwnerUUID() != null)
			return pet.getOwnerUUID();
		if (entity instanceof TraceableEntity projectile && projectile.getOwner() instanceof Player owner)
			return owner.getUUID();
		return null;
	}

	/**
	 * Whether the owner may hurt, drain or move the target. Owners may always do so to themselves. Everything else is
	 * announced as an attack by the owner, which is what protection mods listen for.
	 */
	public static boolean mayAffect(ServerLevel level, @Nullable UUID owner, Entity target)
	{
		if (target.getUUID().equals(owner))
			return true;

		ServerPlayer actor = resolve(level, owner);
		if (target instanceof Player victim && !actor.canHarmPlayer(victim))
			return false;
		return !NeoForge.EVENT_BUS.post(new AttackEntityEvent(actor, target)).isCanceled();
	}

	/**
	 * Whether the owner may take from and put into the container. It counts as changing the block there, since protection
	 * mods agree on what that means. The answer is kept for ten seconds: machines ask many times a second.
	 */
	public static boolean mayUseContainer(ServerLevel level, @Nullable UUID owner, BlockPos pos)
	{
		long now = level.getServer().getTickCount();
		ContainerKey key = new ContainerKey(level.dimension(), pos.immutable(), owner);
		Long known = CONTAINERS.get(key);
		if (known != null && Math.abs(now - Math.abs(known)) < CONTAINER_TICKS)
			return known > 0;

		if (CONTAINERS.size() >= 4096)
			CONTAINERS.clear();
		boolean allowed = BlockProtectionHelper.canPlaceBlock(level, pos, owner);
		CONTAINERS.put(key, allowed ? now + 1 : -now - 1);
		return allowed;
	}

	public static void forgetAnswers()
	{
		CONTAINERS.clear();
	}

	private record ContainerKey(ResourceKey<Level> dimension, BlockPos pos, @Nullable UUID owner)
	{
	}

	public static boolean isFake(Player player)
	{
		return player instanceof FakePlayer;
	}
}
