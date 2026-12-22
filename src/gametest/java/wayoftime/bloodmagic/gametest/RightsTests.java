package wayoftime.bloodmagic.gametest;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.animal.Pig;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.ChestBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;
import wayoftime.bloodmagic.BloodMagic;
import wayoftime.bloodmagic.common.block.BlockShapedExplosive;
import wayoftime.bloodmagic.common.block.BloodMagicBlocks;
import wayoftime.bloodmagic.common.item.BloodMagicItems;
import wayoftime.bloodmagic.common.tile.TileMasterRitualStone;
import wayoftime.bloodmagic.common.tile.TileVeinMineCharge;
import wayoftime.bloodmagic.core.data.Binding;
import wayoftime.bloodmagic.core.data.SoulNetwork;
import wayoftime.bloodmagic.core.data.SoulTicket;
import wayoftime.bloodmagic.ritual.Ritual;
import wayoftime.bloodmagic.util.Utils;
import wayoftime.bloodmagic.util.helper.Actors;
import wayoftime.bloodmagic.util.helper.BindableHelper;
import wayoftime.bloodmagic.util.helper.BlockProtectionHelper;
import wayoftime.bloodmagic.util.helper.NetworkHelper;
import wayoftime.bloodmagic.util.helper.RitualHelper;

import java.util.ArrayList;
import java.util.List;
import java.util.TreeMap;
import java.util.Map;
import java.util.UUID;

/** Whatever the mod does counts for the player who owns it, online or not, and stops where that player may not act. */
@GameTestHolder(BloodMagicTests.MODID)
@PrefixGameTestTemplate(false)
public class RightsTests
{
	private static final BlockPos MIDDLE = new BlockPos(8, 5, 8);

	@GameTest(template = BloodMagicTests.ARENA)
	public static void offlineOwnersActUnderTheirOwnId(GameTestHelper helper)
	{
		UUID owner = UUID.randomUUID();
		ServerPlayer actor = Actors.resolve(helper.getLevel(), owner);
		helper.assertTrue(actor.getUUID().equals(owner), "The offline owner acts as " + actor.getUUID());
		helper.assertTrue(Actors.isFake(actor), "An offline owner is no real player");
		helper.assertTrue(Actors.resolve(helper.getLevel(), null).getUUID().equals(Actors.NOBODY.getId()), "Without an owner it has to be nobody");
		helper.succeed();
	}

	@GameTest(template = BloodMagicTests.ARENA)
	public static void claimsHoldAgainstStrangersAndNobody(GameTestHelper helper)
	{
		UUID owner = Claims.claimArena(helper);
		ServerLevel level = helper.getLevel();
		BlockPos pos = helper.absolutePos(MIDDLE);
		level.setBlockAndUpdate(pos, Blocks.STONE.defaultBlockState());

		helper.assertFalse(BlockProtectionHelper.tryBreakBlock(level, pos, (UUID) null), "Nobody broke a claimed block");
		helper.assertFalse(BlockProtectionHelper.tryBreakBlock(level, pos, UUID.randomUUID()), "A stranger broke a claimed block");
		helper.assertFalse(BlockProtectionHelper.tryPlaceBlock(level, pos.above(), Blocks.DIRT.defaultBlockState(), UUID.randomUUID()), "A stranger built in a claim");
		helper.assertBlockPresent(Blocks.STONE, MIDDLE);
		helper.assertTrue(BlockProtectionHelper.tryBreakBlock(level, pos, owner), "The owner could not break their own block");
		helper.assertBlockPresent(Blocks.AIR, MIDDLE);
		helper.succeed();
	}

	@GameTest(template = BloodMagicTests.ARENA)
	public static void nobodyBreaksBedrock(GameTestHelper helper)
	{
		helper.setBlock(MIDDLE, Blocks.BEDROCK);
		BlockPos pos = helper.absolutePos(MIDDLE);
		UUID owner = UUID.randomUUID();
		helper.assertFalse(BlockProtectionHelper.tryRemoveBlock(helper.getLevel(), pos, owner), "Bedrock was removed");
		helper.assertFalse(BlockProtectionHelper.tryReplaceBlock(helper.getLevel(), pos, Blocks.STONE.defaultBlockState(), owner), "Bedrock was replaced");
		helper.assertBlockPresent(Blocks.BEDROCK, MIDDLE);
		helper.succeed();
	}

	@GameTest(template = BloodMagicTests.ARENA)
	public static void swappingBlocksNeedsRightsAtBothEnds(GameTestHelper helper)
	{
		UUID owner = Claims.claimArena(helper);
		ServerLevel level = helper.getLevel();
		BlockPos a = helper.absolutePos(MIDDLE), b = a.above(2);
		level.setBlockAndUpdate(a, Blocks.DIAMOND_BLOCK.defaultBlockState());
		level.setBlockAndUpdate(b, Blocks.DIRT.defaultBlockState());

		helper.assertFalse(Utils.swapLocations(level, a, level, b, UUID.randomUUID(), false), "A stranger swapped claimed blocks");
		helper.assertBlockPresent(Blocks.DIAMOND_BLOCK, MIDDLE);
		helper.assertTrue(Utils.swapLocations(level, a, level, b, owner, false), "The owner could not swap");
		helper.assertBlockPresent(Blocks.DIRT, MIDDLE);
		helper.succeed();
	}

	@GameTest(template = BloodMagicTests.ARENA)
	public static void swappingAChestMovesItsItemsOnce(GameTestHelper helper)
	{
		ServerLevel level = helper.getLevel();
		BlockPos a = helper.absolutePos(MIDDLE), b = a.above(2);
		level.setBlockAndUpdate(a, Blocks.CHEST.defaultBlockState());
		((ChestBlockEntity) level.getBlockEntity(a)).setItem(0, new ItemStack(Items.DIAMOND, 5));

		helper.assertTrue(Utils.swapLocations(level, a, level, b, UUID.randomUUID(), false), "The swap did not happen");
		helper.assertTrue(level.getBlockEntity(b) instanceof ChestBlockEntity chest && chest.getItem(0).getCount() == 5, "The items did not come along");
		helper.assertItemEntityNotPresent(Items.DIAMOND);
		helper.succeed();
	}

	@GameTest(template = BloodMagicTests.ARENA)
	public static void ritualsLeaveForeignContainersAlone(GameTestHelper helper)
	{
		UUID owner = Claims.claimArena(helper);
		helper.setBlock(MIDDLE.above(), Blocks.CHEST);
		BlockPos chest = helper.absolutePos(MIDDLE.above());
		helper.assertTrue(stone(helper, UUID.randomUUID()).getContainer(chest) == null, "A stranger's ritual reached into the chest");
		helper.assertTrue(stone(helper, owner).getContainer(chest) != null, "The owner's ritual cannot use the owner's chest");
		helper.succeed();
	}

	@GameTest(template = BloodMagicTests.ARENA)
	public static void crystalsWorkOnlyForTheirOwner(GameTestHelper helper)
	{
		TileMasterRitualStone stone = stone(helper, null);
		Player thief = helper.makeMockPlayer(GameType.SURVIVAL);
		UUID victim = UUID.randomUUID();
		NetworkHelper.getSoulNetwork(victim).setCurrentEssence(1_000_000);
		ItemStack crystal = new ItemStack(BloodMagicItems.WEAK_ACTIVATION_CRYSTAL.get());
		Ritual water = BloodMagic.RITUAL_MANAGER.getRitual("water");

		BindableHelper.applyBinding(crystal, new Binding(victim, "victim"));
		helper.assertFalse(stone.activateRitual(crystal, thief, water), "A stranger started a ritual on the victim's blood");
		helper.assertTrue(NetworkHelper.getSoulNetwork(victim).getCurrentEssence() == 1_000_000, "The victim paid");

		BindableHelper.applyBinding(crystal, new Binding(thief.getUUID(), "me"));
		NetworkHelper.getSoulNetwork(thief).setCurrentEssence(1_000_000);
		helper.assertTrue(stone.activateRitual(crystal, thief, water), "The owner could not start the ritual");
		helper.assertTrue(thief.getUUID().equals(stone.getOwner()), "The ritual belongs to someone else");
		helper.succeed();
	}

	@GameTest(template = BloodMagicTests.ARENA)
	public static void fakePlayersCannotPayWithHealth(GameTestHelper helper)
	{
		UUID owner = UUID.randomUUID();
		SoulNetwork network = NetworkHelper.getSoulNetwork(owner);
		helper.assertFalse(network.syphonAndDamage(Actors.resolve(helper.getLevel(), owner), new SoulTicket(500)).isSuccess(), "A machine used a sigil for free");
		network.setCurrentEssence(500);
		helper.assertTrue(network.syphonAndDamage(Actors.resolve(helper.getLevel(), owner), new SoulTicket(500)).isSuccess(), "A machine with blood could not pay");
		helper.assertTrue(network.getCurrentEssence() == 0, "The price was not taken");
		helper.succeed();
	}

	/** Runs every ritual there is, for a stranger, in the middle of someone's claim. */
	@GameTest(template = BloodMagicTests.ARENA)
	public static void noRitualTouchesAForeignClaim(GameTestHelper helper)
	{
		Claims.claimArena(helper);
		furnish(helper);
		Pig pig = helper.spawnWithNoFreeWill(EntityType.PIG, MIDDLE.offset(1, 1, 0));
		Map<BlockPos, BlockState> before = blocks(helper);
		List<String> broken = new ArrayList<>();
		runAllRituals(helper, UUID.randomUUID(), broken, name -> {
			for (Map.Entry<BlockPos, BlockState> entry : blocks(helper).entrySet())
			{
				if (!entry.getValue().equals(before.get(entry.getKey())))
				{
					broken.add(name + " changed " + before.get(entry.getKey()) + " to " + entry.getValue());
					helper.getLevel().setBlockAndUpdate(entry.getKey(), before.get(entry.getKey()));
				}
			}
			if (((ChestBlockEntity) helper.getBlockEntity(MIDDLE.offset(0, 1, 0))).getItem(0).getCount() != 32)
				broken.add(name + " used the chest");
			if (!pig.isAlive() || pig.getHealth() < pig.getMaxHealth())
				broken.add(name + " hurt the pig");
		});
		helper.assertTrue(broken.isEmpty(), "In a foreign claim " + broken);
		helper.succeed();
	}

	/** The same without a claim: no ritual may throw, whoever owns it. */
	@GameTest(template = BloodMagicTests.ARENA)
	public static void everyRitualRunsForAnOfflineOwner(GameTestHelper helper)
	{
		furnish(helper);
		helper.spawnWithNoFreeWill(EntityType.PIG, MIDDLE.offset(1, 1, 0));
		List<String> broken = new ArrayList<>();
		runAllRituals(helper, UUID.randomUUID(), broken, name -> {
		});
		helper.assertTrue(broken.isEmpty(), broken.toString());
		helper.succeed();
	}

	@GameTest(template = BloodMagicTests.ARENA)
	public static void emptyNetworksGetNothingForFree(GameTestHelper helper)
	{
		TileMasterRitualStone stone = stone(helper, UUID.randomUUID());
		stone.getOwnerNetwork().setCurrentEssence(0);
		run(stone, "water");
		helper.assertBlockPresent(Blocks.AIR, MIDDLE.above());
		stone.getOwnerNetwork().setCurrentEssence(1000);
		run(stone, "water");
		helper.assertBlockPresent(Blocks.WATER, MIDDLE.above());
		helper.assertTrue(stone.getOwnerNetwork().getCurrentEssence() == 975, "One water source cost " + (1000 - stone.getOwnerNetwork().getCurrentEssence()));
		helper.succeed();
	}

	@GameTest(template = BloodMagicTests.ARENA)
	public static void aProtectedBlockGivesNoDrops(GameTestHelper helper)
	{
		UUID owner = Claims.claimArena(helper);
		helper.setBlock(MIDDLE.below(), Blocks.DIAMOND_BLOCK);
		TileMasterRitualStone stone = stone(helper, UUID.randomUUID());
		for (int i = 0; i < 5; i++) run(stone, "crushing");
		helper.assertItemEntityNotPresent(Items.DIAMOND_BLOCK);
		helper.assertBlockPresent(Blocks.DIAMOND_BLOCK, MIDDLE.below());

		run(stone(helper, owner), "crushing");
		helper.assertBlockPresent(Blocks.AIR, MIDDLE.below());
		int drops = helper.getEntities(EntityType.ITEM).stream().map(ItemEntity::getItem).filter(stack -> stack.is(Items.DIAMOND_BLOCK)).mapToInt(ItemStack::getCount).sum();
		helper.assertTrue(drops == 1, "One block gave " + drops);
		helper.succeed();
	}

	@GameTest(template = BloodMagicTests.ARENA)
	public static void chargesRememberTheirOwner(GameTestHelper helper)
	{
		TileVeinMineCharge charge = charge(helper, UUID.randomUUID());
		CompoundTag saved = charge.saveWithFullMetadata(helper.getLevel().registryAccess());
		TileVeinMineCharge loaded = new TileVeinMineCharge(charge.getBlockPos(), charge.getBlockState());
		loaded.loadWithComponents(saved, helper.getLevel().registryAccess());
		helper.assertTrue(charge.getOwnerUUID().equals(loaded.getOwnerUUID()), "After a restart the charge belongs to " + loaded.getOwnerUUID());
		helper.succeed();
	}

	@GameTest(template = BloodMagicTests.ARENA, timeoutTicks = 200)
	public static void foreignChargesDoNotBreakClaims(GameTestHelper helper)
	{
		Claims.claimArena(helper);
		charge(helper, UUID.randomUUID());
		helper.runAfterDelay(150, () -> {
			helper.assertBlockPresent(Blocks.IRON_ORE, MIDDLE.below());
			helper.assertBlockPresent(Blocks.IRON_ORE, MIDDLE.below(2));
			helper.succeed();
		});
	}

	@GameTest(template = BloodMagicTests.ARENA, timeoutTicks = 200)
	public static void chargesMineTheVeinOfTheirOwner(GameTestHelper helper)
	{
		charge(helper, Claims.claimArena(helper));
		helper.runAfterDelay(150, () -> {
			helper.assertBlockPresent(Blocks.AIR, MIDDLE.below());
			helper.assertBlockPresent(Blocks.AIR, MIDDLE.below(2));
			helper.succeed();
		});
	}

	@GameTest(template = BloodMagicTests.ARENA)
	public static void claimedAnimalsAreNotForStrangers(GameTestHelper helper)
	{
		UUID owner = Claims.claimArena(helper);
		LivingEntity pig = helper.spawnWithNoFreeWill(EntityType.PIG, MIDDLE);
		helper.assertFalse(Actors.mayAffect(helper.getLevel(), UUID.randomUUID(), pig), "A stranger may hurt the pig");
		helper.assertFalse(Actors.mayAffect(helper.getLevel(), null, pig), "Nobody may hurt the pig");
		helper.assertTrue(Actors.mayAffect(helper.getLevel(), owner, pig), "The owner may not touch the pig");
		helper.succeed();
	}

	private static TileVeinMineCharge charge(GameTestHelper helper, UUID owner)
	{
		helper.setBlock(MIDDLE.below(), Blocks.IRON_ORE);
		helper.setBlock(MIDDLE.below(2), Blocks.IRON_ORE);
		helper.setBlock(MIDDLE, BloodMagicBlocks.VEINMINE_CHARGE.get().defaultBlockState().setValue(BlockShapedExplosive.ATTACHED, Direction.UP));
		TileVeinMineCharge charge = helper.getBlockEntity(MIDDLE);
		charge.setOwnerUUID(owner);
		return charge;
	}

	private static TileMasterRitualStone stone(GameTestHelper helper, UUID owner)
	{
		helper.setBlock(MIDDLE, BloodMagicBlocks.MASTER_RITUAL_STONE.get());
		TileMasterRitualStone stone = helper.getBlockEntity(MIDDLE);
		if (owner != null)
		{
			stone.setOwner(owner);
			stone.setCachedNetwork(NetworkHelper.getSoulNetwork(owner));
			stone.getOwnerNetwork().setCurrentEssence(1_000_000);
		}
		return stone;
	}

	private static void run(TileMasterRitualStone stone, String id)
	{
		Ritual ritual = BloodMagic.RITUAL_MANAGER.getRitual(id);
		stone.setCurrentRitual(ritual);
		stone.setBlockRanges(ritual.getModableRangeMap());
		ritual.performRitual(stone);
	}

	private static void runAllRituals(GameTestHelper helper, UUID owner, List<String> broken, java.util.function.Consumer<String> check)
	{
		helper.assertTrue(BloodMagic.RITUAL_MANAGER.getRituals().size() > 30, "Only " + BloodMagic.RITUAL_MANAGER.getRituals().size() + " rituals registered");
		for (Ritual template : BloodMagic.RITUAL_MANAGER.getRituals())
		{
			String id = BloodMagic.RITUAL_MANAGER.getId(template);
			TileMasterRitualStone stone = helper.getBlockEntity(MIDDLE);
			stone.setOwner(owner);
			stone.setCachedNetwork(NetworkHelper.getSoulNetwork(owner));
			stone.getOwnerNetwork().setCurrentEssence(10_000_000);
			try
			{
				for (int i = 0; i < 3; i++) run(stone, id);
				template.stopRitual(stone, Ritual.BreakType.DEACTIVATE);
			} catch (RuntimeException | LinkageError e)
			{
				broken.add(id + " threw " + e + " at " + (e.getStackTrace().length > 0 ? e.getStackTrace()[0] : "?"));
			}
			check.accept(id);
			if (!(helper.getLevel().getBlockEntity(helper.absolutePos(MIDDLE)) instanceof TileMasterRitualStone))
				furnish(helper);
		}
	}

	/** Something for each ritual to be tempted by. */
	private static void furnish(GameTestHelper helper)
	{
		stone(helper, null);
		for (int x = 4; x <= 12; x++)
		{
			for (int z = 4; z <= 12; z++) helper.setBlock(new BlockPos(x, 2, z), Blocks.STONE);
		}
		helper.setBlock(MIDDLE.offset(0, 1, 0), Blocks.CHEST);
		((ChestBlockEntity) helper.getBlockEntity(MIDDLE.offset(0, 1, 0))).setItem(0, new ItemStack(Items.IRON_INGOT, 32));
		helper.setBlock(MIDDLE.offset(0, -1, 0), Blocks.DIRT);
		helper.setBlock(MIDDLE.offset(1, 0, 0), Blocks.GRASS_BLOCK);
		helper.setBlock(MIDDLE.offset(2, -1, 0), Blocks.IRON_ORE);
		helper.setBlock(MIDDLE.offset(-2, -1, 0), Blocks.FARMLAND);
		helper.setBlock(MIDDLE.offset(-1, -1, 1), Blocks.COBBLESTONE);
		helper.setBlock(MIDDLE.offset(-2, 0, 0), Blocks.WHEAT.defaultBlockState().setValue(net.minecraft.world.level.block.CropBlock.AGE, 7));
		helper.setBlock(MIDDLE.offset(2, 0, 2), Blocks.OAK_LOG);
		helper.setBlock(MIDDLE.offset(2, 1, 2), Blocks.OAK_LEAVES);
	}

	private static Map<BlockPos, BlockState> blocks(GameTestHelper helper)
	{
		Map<BlockPos, BlockState> blocks = new TreeMap<>();
		BlockPos min = helper.absolutePos(BlockPos.ZERO);
		for (BlockPos pos : BlockPos.betweenClosed(min, min.offset(16, 9, 16))) blocks.put(pos.immutable(), helper.getLevel().getBlockState(pos));
		return blocks;
	}
}
