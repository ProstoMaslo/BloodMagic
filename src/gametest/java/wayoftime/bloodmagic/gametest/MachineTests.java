package wayoftime.bloodmagic.gametest;

import com.google.gson.JsonParser;
import com.mojang.serialization.JsonOps;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.ChestBlockEntity;
import net.minecraft.world.level.dimension.LevelStem;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;
import org.apache.commons.lang3.tuple.Pair;
import wayoftime.bloodmagic.BloodMagic;
import wayoftime.bloodmagic.anointment.Anointment;
import wayoftime.bloodmagic.common.block.BloodMagicBlocks;
import wayoftime.bloodmagic.common.item.BloodMagicItems;
import wayoftime.bloodmagic.common.tile.TileAltar;
import wayoftime.bloodmagic.common.tile.TileDungeonController;
import wayoftime.bloodmagic.common.tile.TileSoulForge;
import wayoftime.bloodmagic.common.tile.routing.TileInputRoutingNode;
import wayoftime.bloodmagic.common.tile.routing.TileMasterRoutingNode;
import wayoftime.bloodmagic.common.tile.routing.TileOutputRoutingNode;
import wayoftime.bloodmagic.core.AnointmentRegistrar;
import wayoftime.bloodmagic.core.LivingArmorRegistrar;
import wayoftime.bloodmagic.core.living.LivingUpgrade;
import wayoftime.bloodmagic.network.FilterGhostSlotPacket;
import wayoftime.bloodmagic.structures.DungeonRoom;
import wayoftime.bloodmagic.structures.DungeonRoomRegistry;
import wayoftime.bloodmagic.structures.DungeonSynthesizer;
import wayoftime.bloodmagic.structures.ModRoomPools;
import wayoftime.bloodmagic.util.Constants;
import wayoftime.bloodmagic.util.helper.NBTHelper;

import java.util.List;
import java.util.Set;
import java.util.TreeSet;
import java.util.UUID;

/** The machines: nothing for free, nothing lost, nothing left behind by a restart. */
@GameTestHolder(BloodMagicTests.MODID)
@PrefixGameTestTemplate(false)
public class MachineTests
{
	private static final BlockPos MIDDLE = new BlockPos(8, 4, 8);

	@GameTest(template = BloodMagicTests.ARENA, timeoutTicks = 700)
	public static void theAltarMakesAnOrb(GameTestHelper helper)
	{
		TileAltar altar = altar(helper, new ItemStack(Items.DIAMOND));
		helper.succeedWhen(() -> helper.assertTrue(altar.getItem(0).is(BloodMagicItems.WEAK_BLOOD_ORB.get()), "Still " + altar.getItem(0) + " at " + altar.getProgress()));
	}

	/** The altar used to remember the recipe and turn whatever lay in it at the end into the result. */
	@GameTest(template = BloodMagicTests.ARENA, timeoutTicks = 700)
	public static void swappingTheInputMakesNothing(GameTestHelper helper)
	{
		TileAltar altar = altar(helper, ItemStack.EMPTY);
		// Started off the beat: every 100 ticks the altar looks at its recipe anew, and that must not be what saves it.
		helper.runAfterDelay(37, () -> {
			altar.setItem(0, new ItemStack(Items.DIAMOND));
			altar.startCycle();
		});
		boolean[] swapped = { false };
		helper.onEachTick(() -> {
			if (!swapped[0] && altar.getProgress() >= 1950)
			{
				swapped[0] = true;
				altar.setItem(0, new ItemStack(Items.DIRT));
			}
		});
		helper.runAfterDelay(600, () -> {
			helper.assertTrue(swapped[0], "The altar never came close to the end: " + altar.getProgress());
			helper.assertTrue(altar.getItem(0).is(Items.DIRT), "Dirt became " + altar.getItem(0));
			helper.succeed();
		});
	}

	/** Taking items out of a stack used to give blood back: progress went past the goal and the drain turned negative. */
	@GameTest(template = BloodMagicTests.ARENA, timeoutTicks = 700)
	public static void takingItemsOutGivesNoBloodBack(GameTestHelper helper)
	{
		TileAltar altar = altar(helper, new ItemStack(Items.DIAMOND, 4));
		int[] blood = { altar.getCurrentBlood() };
		helper.onEachTick(() -> {
			helper.assertTrue(altar.getCurrentBlood() <= blood[0], "Blood rose from " + blood[0] + " to " + altar.getCurrentBlood());
			blood[0] = altar.getCurrentBlood();
		});
		helper.runAfterDelay(560, () -> altar.setItem(0, new ItemStack(Items.DIAMOND)));
		helper.runAfterDelay(600, helper::succeed);
	}

	@GameTest(template = BloodMagicTests.ARENA)
	public static void routingMovesItems(GameTestHelper helper)
	{
		ChestBlockEntity target = routing(helper, UUID.randomUUID());
		helper.succeedWhen(() -> helper.assertTrue(target.countItem(Items.COBBLESTONE) > 0, "Nothing arrived"));
	}

	@GameTest(template = BloodMagicTests.ARENA, timeoutTicks = 120)
	public static void routingLeavesForeignChestsAlone(GameTestHelper helper)
	{
		Claims.claimArena(helper);
		ChestBlockEntity target = routing(helper, UUID.randomUUID());
		helper.runAfterDelay(100, () -> {
			helper.assertTrue(target.isEmpty(), "Items left a chest in a foreign claim");
			helper.succeed();
		});
	}

	@GameTest(template = BloodMagicTests.ARENA)
	public static void theForgeReturnsEveryBottle(GameTestHelper helper)
	{
		helper.setBlock(MIDDLE, BloodMagicBlocks.SOUL_FORGE.get());
		TileSoulForge forge = helper.getBlockEntity(MIDDLE);
		forge.setItem(0, new ItemStack(Items.HONEY_BOTTLE, 16));
		forge.consumeInventory();
		helper.assertTrue(forge.getItem(0).is(Items.HONEY_BOTTLE) && forge.getItem(0).getCount() == 15, "Of 16 bottles of honey there is left " + forge.getItem(0));
		helper.assertItemEntityPresent(Items.GLASS_BOTTLE);
		helper.succeed();
	}

	@GameTest(template = BloodMagicTests.ARENA)
	public static void filtersKeepNothingAClientMadeUp(GameTestHelper helper)
	{
		ItemStack sent = new ItemStack(Items.DIAMOND_SWORD);
		sent.setCount(64);
		sent.set(DataComponents.CUSTOM_NAME, Component.literal("x".repeat(1000)));
		sent.set(DataComponents.UNBREAKABLE, new net.minecraft.world.item.component.Unbreakable(true));
		ItemStack kept = FilterGhostSlotPacket.sanitize(sent);
		helper.assertTrue(kept.getCount() == 1 && ItemStack.isSameItemSameComponents(kept, new ItemStack(Items.DIAMOND_SWORD)), "Kept " + kept + " " + kept.getComponentsPatch());
		helper.succeed();
	}

	/** A dedicated server has no assets, so everything it reads from the jar has to be in data. */
	@GameTest(template = BloodMagicTests.ARENA)
	public static void theServerFindsItsDungeons(GameTestHelper helper)
	{
		Set<String> missing = new TreeSet<>();
		for (ResourceLocation id : DungeonRoomRegistry.unloadedDungeonRooms)
		{
			DungeonRoom room = DungeonRoomRegistry.getDungeonRoom(id);
			if (room == null)
				missing.add("room " + id);
			else
				room.structureMap.keySet().stream().filter(name -> helper.getLevel().getServer().getStructureManager().get(ResourceLocation.parse(name)).isEmpty()).forEach(name -> missing.add("structure " + name));
		}
		for (ResourceLocation id : DungeonRoomRegistry.unloadedDungeonRoomPools)
		{
			List<Pair<ResourceLocation, Integer>> pool = DungeonRoomRegistry.roomPoolTable.get(id);
			if (pool == null || pool.isEmpty())
				missing.add("pool " + id);
			else
				pool.stream().map(Pair::getLeft).filter(room -> DungeonRoomRegistry.getDungeonRoom(room) == null).forEach(room -> missing.add("room " + room + " of pool " + id));
		}
		helper.assertTrue(DungeonRoomRegistry.unloadedDungeonRooms.size() > 30, "Only " + DungeonRoomRegistry.unloadedDungeonRooms.size() + " rooms");
		helper.assertTrue(missing.isEmpty(), "Missing: " + missing);
		helper.succeed();
	}

	/** The game test server has no dimensions from data, so the file is read by hand. */
	@GameTest(template = BloodMagicTests.ARENA)
	public static void theDungeonDimensionIsValid(GameTestHelper helper) throws java.io.IOException
	{
		ServerLevel level = helper.getLevel();
		try (var reader = level.getServer().getResourceManager().openAsReader(BloodMagic.rl("dimension/dungeon.json")))
		{
			var result = LevelStem.CODEC.parse(level.registryAccess().createSerializationContext(JsonOps.INSTANCE), JsonParser.parseReader(reader));
			helper.assertTrue(result.isSuccess(), "The dimension does not load: " + result.error());
		}
		helper.succeed();
	}

	/** Builds the entrance far away from the tests, opens it up with a key and reads the plan back. */
	@GameTest(template = BloodMagicTests.ARENA, timeoutTicks = 400)
	public static void dungeonsGrowAndSurviveARestart(GameTestHelper helper)
	{
		ServerLevel dungeon = helper.getLevel();
		BlockPos start = new BlockPos(8, 128, 8);
		DungeonSynthesizer plan = new DungeonSynthesizer();
		plan.generateInitialRoom(ModRoomPools.STANDARD_DUNGEON_ENTRANCES, dungeon.random, dungeon, start);
		helper.assertTrue(dungeon.getBlockEntity(start) instanceof TileDungeonController, "No controller at the start");
		TileDungeonController controller = (TileDungeonController) dungeon.getBlockEntity(start);
		int rooms = controller.dungeon.descriptorList.size();
		helper.assertTrue(rooms > 0, "The entrance is not part of the plan");

		List<wayoftime.bloodmagic.common.tile.TileDungeonSeal> seals = BlockPos.betweenClosedStream(BoundingBox.fromCorners(start.offset(-32, -16, -32), start.offset(32, 16, 32))).map(dungeon::getBlockEntity)
				.filter(wayoftime.bloodmagic.common.tile.TileDungeonSeal.class::isInstance).map(wayoftime.bloodmagic.common.tile.TileDungeonSeal.class::cast).toList();
		helper.assertTrue(!seals.isEmpty(), "The entrance has no doors");
		ItemStack key = new ItemStack(BloodMagicItems.DUNGEON_SIMPLE_KEY.get(), 16);
		int result = seals.get(0).requestRoomFromController(null, key);
		helper.assertTrue(result != -1, "The key does not fit");
		helper.assertTrue(controller.dungeon.descriptorList.size() > rooms, "The dungeon did not grow, answer " + result);

		CompoundTag saved = controller.saveWithoutMetadata(dungeon.registryAccess());
		TileDungeonController loaded = new TileDungeonController(start, controller.getBlockState());
		loaded.loadWithComponents(saved, dungeon.registryAccess());
		helper.assertTrue(loaded.dungeon.descriptorList.size() == controller.dungeon.descriptorList.size(), "Rooms were lost: " + loaded.dungeon.descriptorList.size());
		helper.succeed();
	}

	/** Upgrades and anointments whose numbers were not found do nothing at all. */
	@GameTest(template = BloodMagicTests.ARENA)
	public static void upgradesHaveTheirNumbers(GameTestHelper helper)
	{
		long dummies = LivingArmorRegistrar.UPGRADE_MAP.values().stream().filter(upgrade -> upgrade == LivingUpgrade.DUMMY).count();
		long emptyOils = AnointmentRegistrar.ANOINTMENT_MAP.values().stream().filter(anointment -> anointment == Anointment.DUMMY).count();
		helper.assertTrue(LivingArmorRegistrar.UPGRADE_MAP.size() > 20 && dummies == 0, LivingArmorRegistrar.UPGRADE_MAP.size() + " upgrades, " + dummies + " empty");
		helper.assertTrue(AnointmentRegistrar.ANOINTMENT_MAP.size() > 10 && emptyOils == 0, AnointmentRegistrar.ANOINTMENT_MAP.size() + " anointments, " + emptyOils + " empty");
		helper.succeed();
	}

	private static TileAltar altar(GameTestHelper helper, ItemStack input)
	{
		helper.setBlock(MIDDLE, BloodMagicBlocks.BLOOD_ALTAR.get());
		TileAltar altar = helper.getBlockEntity(MIDDLE);
		altar.fillMainTank(10_000);
		altar.setItem(0, input);
		altar.startCycle();
		return altar;
	}

	/** A filter that keeps nothing back. */
	private static ItemStack everything()
	{
		ItemStack filter = new ItemStack(BloodMagicItems.ITEM_ROUTER_FILTER.get());
		NBTHelper.putInt(filter, Constants.NBT.BLACKWHITELIST, 1);
		return filter;
	}

	/** Chest, input node, master, output node, chest, all in a row. */
	private static ChestBlockEntity routing(GameTestHelper helper, UUID owner)
	{
		helper.setBlock(MIDDLE.west(2), Blocks.CHEST);
		helper.setBlock(MIDDLE.east(2), Blocks.CHEST);
		helper.setBlock(MIDDLE, BloodMagicBlocks.MASTER_ROUTING_NODE_BLOCK.get());
		helper.setBlock(MIDDLE.west(), BloodMagicBlocks.INPUT_ROUTING_NODE_BLOCK.get());
		helper.setBlock(MIDDLE.east(), BloodMagicBlocks.OUTPUT_ROUTING_NODE_BLOCK.get());
		((ChestBlockEntity) helper.getBlockEntity(MIDDLE.west(2))).setItem(0, new ItemStack(Items.COBBLESTONE, 64));
		TileMasterRoutingNode master = helper.getBlockEntity(MIDDLE);
		TileInputRoutingNode input = helper.getBlockEntity(MIDDLE.west());
		TileOutputRoutingNode output = helper.getBlockEntity(MIDDLE.east());
		for (var node : List.of(input, output))
		{
			node.setOwner(owner);
			for (int side = 0; side < 6; side++) node.setItem(side, everything());
			node.addConnection(master.getBlockPos());
			master.addNodeToList(node);
			node.connectMasterToRemainingNode(helper.getLevel(), new java.util.ArrayList<>(), master);
		}
		return helper.getBlockEntity(MIDDLE.east(2));
	}
}
