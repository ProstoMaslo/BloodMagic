package wayoftime.bloodmagic.util.helper;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.GameMasterBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.common.util.BlockSnapshot;
import net.neoforged.neoforge.event.level.BlockEvent;

import javax.annotation.Nullable;
import java.util.Collections;
import java.util.List;
import java.util.UUID;

/**
 * Every change the mod makes to the world goes through here. The change counts for a player, found by {@link Actors},
 * and happens only where that player could make it by hand: inside the world border, outside spawn protection, in a
 * loaded chunk, not on an unbreakable block, and only if no protection mod cancels the break or place event.
 */
public final class BlockProtectionHelper
{
	private BlockProtectionHelper()
	{
	}

	/** Breaks the block with its drops. True if it is gone afterwards. */
	public static boolean tryBreakBlock(Level level, BlockPos pos, @Nullable Player player)
	{
		BlockState state = loadedState(level, pos);
		if (state == null)
			return false;
		return state.isAir() || fireBreakEvent(level, pos, state, player) && level.destroyBlock(pos, true, player);
	}

	/** Breaks the block without drops. True if it is gone afterwards. */
	public static boolean tryBreakBlockNoDrops(Level level, BlockPos pos, @Nullable Player player)
	{
		BlockState state = loadedState(level, pos);
		if (state == null)
			return false;
		return state.isAir() || fireBreakEvent(level, pos, state, player) && level.destroyBlock(pos, false, player);
	}

	/** Removes the block without drops, sound or particles. True if it is gone afterwards. */
	public static boolean tryRemoveBlock(Level level, BlockPos pos, @Nullable Player player)
	{
		BlockState state = loadedState(level, pos);
		if (state == null)
			return false;
		return state.isAir() || fireBreakEvent(level, pos, state, player) && level.removeBlock(pos, false);
	}

	public static boolean tryPlaceBlock(Level level, BlockPos pos, BlockState newState, @Nullable Player player)
	{
		return tryPlaceBlock(level, pos, newState, player, Block.UPDATE_ALL);
	}

	public static boolean tryPlaceBlock(Level level, BlockPos pos, BlockState newState, @Nullable Player player, int updateFlags)
	{
		BlockState oldState = loadedState(level, pos);
		return oldState != null && firePlaceEvent(level, pos, oldState, newState, player) && level.setBlock(pos, newState, updateFlags);
	}

	/** Puts a block where another one stands, which needs the right to break the old one as well. */
	public static boolean tryReplaceBlock(Level level, BlockPos pos, BlockState newState, @Nullable Player player)
	{
		return canReplaceBlock(level, pos, newState, player) && level.setBlock(pos, newState, Block.UPDATE_ALL);
	}

	public static boolean canReplaceBlock(Level level, BlockPos pos, BlockState newState, @Nullable Player player)
	{
		BlockState oldState = loadedState(level, pos);
		return oldState != null && (oldState.isAir() || fireBreakEvent(level, pos, oldState, player)) && firePlaceEvent(level, pos, oldState, newState, player);
	}

	public static boolean canBreakBlock(Level level, BlockPos pos, @Nullable Player player)
	{
		BlockState state = loadedState(level, pos);
		return state != null && fireBreakEvent(level, pos, state, player);
	}

	public static boolean canPlaceBlock(Level level, BlockPos pos, BlockState newState, @Nullable Player player)
	{
		BlockState oldState = loadedState(level, pos);
		return oldState != null && firePlaceEvent(level, pos, oldState, newState, player);
	}

	/** Whether the player may change what is at the position, when the new state is not known yet. */
	public static boolean canPlaceBlock(Level level, BlockPos pos, @Nullable Player player)
	{
		BlockState oldState = loadedState(level, pos);
		return oldState != null && firePlaceEvent(level, pos, oldState, oldState, player);
	}

	// The same by owner.

	public static boolean tryBreakBlock(Level level, BlockPos pos, @Nullable UUID owner)
	{
		return level instanceof ServerLevel serverLevel && tryBreakBlock(level, pos, (Player) Actors.resolve(serverLevel, owner));
	}

	public static boolean tryBreakBlockNoDrops(Level level, BlockPos pos, @Nullable UUID owner)
	{
		return level instanceof ServerLevel serverLevel && tryBreakBlockNoDrops(level, pos, (Player) Actors.resolve(serverLevel, owner));
	}

	public static boolean tryRemoveBlock(Level level, BlockPos pos, @Nullable UUID owner)
	{
		return level instanceof ServerLevel serverLevel && tryRemoveBlock(level, pos, (Player) Actors.resolve(serverLevel, owner));
	}

	public static boolean tryPlaceBlock(Level level, BlockPos pos, BlockState newState, @Nullable UUID owner)
	{
		return level instanceof ServerLevel serverLevel && tryPlaceBlock(level, pos, newState, (Player) Actors.resolve(serverLevel, owner));
	}

	public static boolean tryReplaceBlock(Level level, BlockPos pos, BlockState newState, @Nullable UUID owner)
	{
		return level instanceof ServerLevel serverLevel && tryReplaceBlock(level, pos, newState, (Player) Actors.resolve(serverLevel, owner));
	}

	public static boolean canReplaceBlock(Level level, BlockPos pos, BlockState newState, @Nullable UUID owner)
	{
		return level instanceof ServerLevel serverLevel && canReplaceBlock(level, pos, newState, (Player) Actors.resolve(serverLevel, owner));
	}

	public static boolean canBreakBlock(Level level, BlockPos pos, @Nullable UUID owner)
	{
		return level instanceof ServerLevel serverLevel && canBreakBlock(level, pos, (Player) Actors.resolve(serverLevel, owner));
	}

	public static boolean canPlaceBlock(Level level, BlockPos pos, BlockState newState, @Nullable UUID owner)
	{
		return level instanceof ServerLevel serverLevel && canPlaceBlock(level, pos, newState, (Player) Actors.resolve(serverLevel, owner));
	}

	public static boolean canPlaceBlock(Level level, BlockPos pos, @Nullable UUID owner)
	{
		return level instanceof ServerLevel serverLevel && canPlaceBlock(level, pos, (Player) Actors.resolve(serverLevel, owner));
	}

	// The same by entity.

	public static boolean tryBreakBlock(Level level, BlockPos pos, @Nullable Entity entity)
	{
		return level instanceof ServerLevel serverLevel && tryBreakBlock(level, pos, (Player) Actors.resolve(serverLevel, Actors.ownerOf(entity)));
	}

	public static boolean tryBreakBlockNoDrops(Level level, BlockPos pos, @Nullable Entity entity)
	{
		return level instanceof ServerLevel serverLevel && tryBreakBlockNoDrops(level, pos, (Player) Actors.resolve(serverLevel, Actors.ownerOf(entity)));
	}

	public static boolean tryRemoveBlock(Level level, BlockPos pos, @Nullable Entity entity)
	{
		return level instanceof ServerLevel serverLevel && tryRemoveBlock(level, pos, (Player) Actors.resolve(serverLevel, Actors.ownerOf(entity)));
	}

	public static boolean tryPlaceBlock(Level level, BlockPos pos, BlockState newState, @Nullable Entity entity)
	{
		return level instanceof ServerLevel serverLevel && tryPlaceBlock(level, pos, newState, (Player) Actors.resolve(serverLevel, Actors.ownerOf(entity)));
	}

	public static boolean tryReplaceBlock(Level level, BlockPos pos, BlockState newState, @Nullable Entity entity)
	{
		return level instanceof ServerLevel serverLevel && tryReplaceBlock(level, pos, newState, (Player) Actors.resolve(serverLevel, Actors.ownerOf(entity)));
	}

	public static boolean canReplaceBlock(Level level, BlockPos pos, BlockState newState, @Nullable Entity entity)
	{
		return level instanceof ServerLevel serverLevel && canReplaceBlock(level, pos, newState, (Player) Actors.resolve(serverLevel, Actors.ownerOf(entity)));
	}

	public static boolean canBreakBlock(Level level, BlockPos pos, @Nullable Entity entity)
	{
		return level instanceof ServerLevel serverLevel && canBreakBlock(level, pos, (Player) Actors.resolve(serverLevel, Actors.ownerOf(entity)));
	}

	public static boolean canPlaceBlock(Level level, BlockPos pos, BlockState newState, @Nullable Entity entity)
	{
		return level instanceof ServerLevel serverLevel && canPlaceBlock(level, pos, newState, (Player) Actors.resolve(serverLevel, Actors.ownerOf(entity)));
	}

	public static boolean canPlaceBlock(Level level, BlockPos pos, @Nullable Entity entity)
	{
		return level instanceof ServerLevel serverLevel && canPlaceBlock(level, pos, (Player) Actors.resolve(serverLevel, Actors.ownerOf(entity)));
	}

	/** What the block would drop to the actor, or nothing if the actor may not break it. Does not break the block. */
	public static List<ItemStack> getDropsIfBreakAllowed(ServerLevel level, BlockPos pos, @Nullable Player player, ItemStack tool)
	{
		ServerPlayer actor = actor(level, player);
		BlockState state = loadedState(level, pos);
		if (state == null || !fireBreakEvent(level, pos, state, actor))
			return Collections.emptyList();
		return Block.getDrops(state, level, pos, level.getBlockEntity(pos), actor, tool);
	}

	public static boolean fireBreakEvent(Level level, BlockPos pos, BlockState state, @Nullable Player player)
	{
		if (!(level instanceof ServerLevel serverLevel))
			return false;

		ServerPlayer actor = actor(serverLevel, player);
		if (!mayTouch(serverLevel, pos, actor))
			return false;
		if (!actor.isCreative() && state.getDestroySpeed(level, pos) < 0)
			return false;
		if (state.getBlock() instanceof GameMasterBlock && !actor.canUseGameMasterBlocks())
			return false;
		return !NeoForge.EVENT_BUS.post(new BlockEvent.BreakEvent(level, pos, state, actor)).isCanceled();
	}

	public static boolean firePlaceEvent(Level level, BlockPos pos, BlockState oldState, BlockState newState, @Nullable Player player)
	{
		if (!(level instanceof ServerLevel serverLevel))
			return false;

		ServerPlayer actor = actor(serverLevel, player);
		if (!mayTouch(serverLevel, pos, actor))
			return false;
		// Placing over an unbreakable block would remove it.
		if (!actor.isCreative() && !oldState.isAir() && oldState.getDestroySpeed(level, pos) < 0)
			return false;
		BlockSnapshot snapshot = BlockSnapshot.create(serverLevel.dimension(), serverLevel, pos);
		return !NeoForge.EVENT_BUS.post(new BlockEvent.EntityPlaceEvent(snapshot, oldState, actor)).isCanceled();
	}

	private static boolean mayTouch(ServerLevel level, BlockPos pos, ServerPlayer actor)
	{
		return level.isInWorldBounds(pos) && level.isLoaded(pos) && level.mayInteract(actor, pos);
	}

	private static ServerPlayer actor(ServerLevel level, @Nullable Player player)
	{
		return player instanceof ServerPlayer actor ? actor : Actors.resolve(level, null);
	}

	/** The state at the position, or null if it isn't loaded. Reading it any other way would load or generate the chunk. */
	@Nullable
	private static BlockState loadedState(Level level, BlockPos pos)
	{
		return !level.isClientSide && level.isInWorldBounds(pos) && level.isLoaded(pos) ? level.getBlockState(pos) : null;
	}
}
