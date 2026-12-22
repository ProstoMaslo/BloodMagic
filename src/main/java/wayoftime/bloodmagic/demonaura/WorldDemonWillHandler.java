package wayoftime.bloodmagic.demonaura;

import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.chunk.LevelChunk;
import net.neoforged.neoforge.event.level.ChunkDataEvent;
import wayoftime.bloodmagic.api.compat.EnumDemonWillType;
import wayoftime.bloodmagic.common.BloodMagicAttachments;
import wayoftime.bloodmagic.will.DemonWillHolder;

import javax.annotation.Nullable;

/**
 * The demon will in the aura of each chunk. It is kept on the chunk itself, so it
 * is loaded, saved and forgotten together with it.
 * <p>
 * Nothing here loads a chunk: one that is not loaded has no will to give and takes
 * none.
 */
public class WorldDemonWillHandler
{
	/**
	 * @return the aura of the chunk, for reading, or null when it is not loaded.
	 */
	@Nullable
	public static DemonWillHolder getWillHolder(Level world, BlockPos pos)
	{
		LevelChunk chunk = getChunk(world, pos);
		return chunk == null ? null : chunk.getData(BloodMagicAttachments.DEMON_WILL);
	}

	public static EnumDemonWillType getHighestDemonWillType(Level world, BlockPos pos)
	{
		double currentMax = 0;
		EnumDemonWillType currentHighest = EnumDemonWillType.DEFAULT;

		for (EnumDemonWillType type : EnumDemonWillType.values())
		{
			double will = getCurrentWill(world, pos, type);
			if (will > currentMax)
			{
				currentMax = will;
				currentHighest = type;
			}
		}

		return currentHighest;
	}

	/**
	 * @return how much was drained, or could be when {@code doDrain} is false.
	 */
	public static double drainWill(Level world, BlockPos pos, EnumDemonWillType type, double amount, boolean doDrain)
	{
		LevelChunk chunk = getChunk(world, pos);
		if (chunk == null || amount <= 0)
			return 0;

		DemonWillHolder will = chunk.getData(BloodMagicAttachments.DEMON_WILL);
		double drain = Math.min(will.getWill(type), amount);
		if (!doDrain || drain <= 0)
			return drain;

		drain = will.drainWill(type, drain);
		chunk.setUnsaved(true);
		return drain;
	}

	/**
	 * @return how much was added, or could be when {@code doFill} is false.
	 */
	public static double fillWillToMaximum(Level world, BlockPos pos, EnumDemonWillType type, double amount, double max, boolean doFill)
	{
		LevelChunk chunk = getChunk(world, pos);
		if (chunk == null)
			return 0;

		DemonWillHolder will = chunk.getData(BloodMagicAttachments.DEMON_WILL);
		double fill = Math.min(amount, max - will.getWill(type));
		if (fill <= 0)
			return 0;
		if (!doFill)
			return fill;

		fill = will.addWill(type, amount, max);
		chunk.setUnsaved(true);
		return fill;
	}

	public static double fillWill(Level world, BlockPos pos, EnumDemonWillType type, double amount, boolean doFill)
	{
		LevelChunk chunk = getChunk(world, pos);
		if (chunk == null)
			return 0;
		if (!doFill)
			return amount;

		chunk.getData(BloodMagicAttachments.DEMON_WILL).addWill(type, amount);
		chunk.setUnsaved(true);
		return amount;
	}

	public static double getCurrentWill(Level world, BlockPos pos, EnumDemonWillType type)
	{
		DemonWillHolder will = getWillHolder(world, pos);
		return will == null ? 0 : will.getWill(type);
	}

	/**
	 * Takes over the aura that versions before 1.21 wrote into the chunk's own data.
	 */
	public static void loadOldData(ChunkDataEvent.Load event)
	{
		CompoundTag old = event.getData().getCompound("BloodMagic");
		if (!old.contains("current") || !(event.getChunk() instanceof LevelChunk chunk) || chunk.hasData(BloodMagicAttachments.DEMON_WILL))
			return;

		chunk.getData(BloodMagicAttachments.DEMON_WILL).readFromNBT(old, "current");
	}

	@Nullable
	private static LevelChunk getChunk(Level world, BlockPos pos)
	{
		return world.getChunkSource().getChunkNow(pos.getX() >> 4, pos.getZ() >> 4);
	}
}
