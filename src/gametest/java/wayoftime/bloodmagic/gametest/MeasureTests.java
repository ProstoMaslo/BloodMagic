package wayoftime.bloodmagic.gametest;

import com.mojang.logging.LogUtils;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.level.block.Blocks;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;
import wayoftime.bloodmagic.BloodMagic;
import wayoftime.bloodmagic.common.block.BloodMagicBlocks;
import wayoftime.bloodmagic.common.tile.TileAltar;
import wayoftime.bloodmagic.ritual.Ritual;
import wayoftime.bloodmagic.ritual.RitualComponent;
import wayoftime.bloodmagic.util.helper.Actors;
import wayoftime.bloodmagic.util.helper.BlockProtectionHelper;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/** Puts numbers on the optimisations in the log, next to what the code did before. They fail only if the gain is gone. */
@GameTestHolder(BloodMagicTests.MODID)
@PrefixGameTestTemplate(false)
public class MeasureTests
{
	private static final int ROUNDS = 2000;

	@GameTest(template = BloodMagicTests.ARENA, batch = "measure")
	public static void ritualRunes(GameTestHelper helper)
	{
		List<Ritual> rituals = List.copyOf(BloodMagic.RITUAL_MANAGER.getRituals());
		compare(helper, "runes of all " + rituals.size() + " rituals", () -> {
			int runes = 0;
			for (Ritual ritual : rituals)
			{
				List<RitualComponent> built = new ArrayList<>();
				ritual.gatherComponents(built::add);
				runes += built.size();
			}
			return runes;
		}, () -> rituals.stream().mapToInt(ritual -> ritual.getComponents().size()).sum());
	}

	@GameTest(template = BloodMagicTests.ARENA, batch = "measure")
	public static void containerRights(GameTestHelper helper)
	{
		Claims.claimArena(helper);
		BlockPos pos = new BlockPos(8, 4, 8);
		helper.setBlock(pos, Blocks.CHEST);
		UUID owner = UUID.randomUUID();
		compare(helper, "right to use a container", () -> BlockProtectionHelper.canPlaceBlock(helper.getLevel(), helper.absolutePos(pos), owner) ? 1 : 0, () -> Actors.mayUseContainer(helper.getLevel(), owner, helper.absolutePos(pos)) ? 1 : 0);
	}

	@GameTest(template = BloodMagicTests.ARENA, batch = "measure")
	public static void altarUpdate(GameTestHelper helper)
	{
		BlockPos pos = new BlockPos(8, 4, 8);
		helper.setBlock(pos, BloodMagicBlocks.BLOOD_ALTAR.get());
		TileAltar altar = helper.getBlockEntity(pos);
		long start = System.nanoTime();
		int size = 0;
		for (int i = 0; i < ROUNDS; i++) size = altar.getUpdateTag(helper.getLevel().registryAccess()).sizeInBytes();
		LogUtils.getLogger().info("MEASURE altar update: {} ns and {} bytes in memory for each one; it was sent every tick, now only on change and at most every 4 ticks", (System.nanoTime() - start) / ROUNDS, size);
		helper.succeed();
	}

	private static void compare(GameTestHelper helper, String what, java.util.function.IntSupplier before, java.util.function.IntSupplier after)
	{
		long[] times = new long[2];
		java.util.function.IntSupplier[] ways = { before, after };
		for (int warmup = 0; warmup < 2; warmup++)
		{
			for (int way = 0; way < 2; way++)
			{
				long start = System.nanoTime();
				for (int i = 0; i < ROUNDS; i++) ways[way].getAsInt();
				times[way] = (System.nanoTime() - start) / ROUNDS;
			}
		}
		helper.assertTrue(before.getAsInt() == after.getAsInt(), "The two ways disagree on " + what);
		LogUtils.getLogger().info("MEASURE {}: before {} ns, now {} ns", what, times[0], times[1]);
		helper.assertTrue(times[1] < times[0], what + " got slower: " + times[0] + " ns before, " + times[1] + " ns now");
		helper.succeed();
	}
}
