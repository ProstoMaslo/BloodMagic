package wayoftime.bloodmagic.clienttest;

import com.mojang.logging.LogUtils;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Difficulty;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.LevelSettings;
import net.minecraft.world.level.WorldDataConfiguration;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.WorldOptions;
import net.minecraft.world.level.levelgen.presets.WorldPresets;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import org.slf4j.Logger;
import wayoftime.bloodmagic.common.item.routing.ItemCompositeFilter;
import wayoftime.bloodmagic.common.item.sigil.ItemSigilHolding;
import wayoftime.bloodmagic.gametest.BloodMagicTests;
import wayoftime.bloodmagic.network.KeyProcessorPacket;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;
import java.util.Set;
import java.util.TreeSet;
import java.util.function.Consumer;

/**
 * Walks a real client past everything the mod adds. A crash ends the game and so the test; what is missing or does not
 * open is collected and named at the end.
 */
@EventBusSubscriber(modid = BloodMagicTests.MODID, value = Dist.CLIENT)
public class ClientTour
{
	private static final Logger LOGGER = LogUtils.getLogger();
	private static final boolean ENABLED = Boolean.getBoolean("bloodmagic.clientTest");
	private static final Set<String> PROBLEMS = new TreeSet<>();
	private static final Deque<Step> STEPS = new ArrayDeque<>();
	private static int wait = 40;
	private static boolean created, planned;

	private record Step(int ticksAfter, Runnable action)
	{
	}

	@SubscribeEvent
	public static void onTick(ClientTickEvent.Post event)
	{
		Minecraft minecraft = Minecraft.getInstance();
		if (!ENABLED || --wait > 0)
			return;

		if (!created)
		{
			if (!(minecraft.screen instanceof TitleScreen))
				return;
			created = true;
			LOGGER.info("CLIENT TEST title screen reached");
			minecraft.createWorldOpenFlows().createFreshLevel("clienttest", new LevelSettings("clienttest", GameType.CREATIVE, false, Difficulty.PEACEFUL, true, new GameRules(), WorldDataConfiguration.DEFAULT), WorldOptions.defaultWithRandomSeed(), registries -> registries.registryOrThrow(Registries.WORLD_PRESET).getHolderOrThrow(WorldPresets.FLAT).value().createWorldDimensions(), minecraft.screen);
			return;
		}
		if (minecraft.level == null || minecraft.player == null || minecraft.getSingleplayerServer() == null)
			return;
		if (!planned)
		{
			planned = true;
			plan(minecraft);
			wait = 60;
			return;
		}

		Step step = STEPS.poll();
		if (step == null)
		{
			LOGGER.info(PROBLEMS.isEmpty() ? "CLIENT TEST PASSED" : "CLIENT TEST FAILED " + PROBLEMS.size() + ": " + PROBLEMS);
			minecraft.stop();
			wait = Integer.MAX_VALUE;
			return;
		}
		wait = step.ticksAfter;
		step.action.run();
	}

	private static void plan(Minecraft minecraft)
	{
		List<Block> blocks = ours(BuiltInRegistries.BLOCK);
		List<Item> items = ours(BuiltInRegistries.ITEM);
		List<EntityType<?>> entities = ours(BuiltInRegistries.ENTITY_TYPE);
		LOGGER.info("CLIENT TEST in the world: {} blocks, {} items, {} entities", blocks.size(), items.size(), entities.size());

		STEPS.add(new Step(1, () -> checkModels(minecraft, blocks, items)));
		STEPS.add(new Step(1, () -> onServer(minecraft, player -> {
			if (player.server.getLevel(ResourceKey.create(Registries.DIMENSION, ResourceLocation.parse("bloodmagic:dungeon"))) == null)
				PROBLEMS.add("no dungeon dimension");
		})));

		// Sixteen blocks at a time, close enough for everything on them to be drawn.
		for (int start = 0; start < blocks.size(); start += 16)
		{
			List<Block> part = blocks.subList(start, Math.min(start + 16, blocks.size()));
			STEPS.add(new Step(12, () -> onServer(minecraft, player -> {
				for (int i = 0; i < 16; i++) player.serverLevel().setBlock(stand(player, i), i < part.size() ? part.get(i).defaultBlockState() : Blocks.AIR.defaultBlockState(), Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE);
				player.connection.teleport(player.getX(), player.getY(), player.getZ(), 0, 25);
			})));
		}
		STEPS.add(new Step(5, () -> onServer(minecraft, player -> {
			for (int i = 0; i < 16; i++) player.serverLevel().setBlock(stand(player, i), Blocks.AIR.defaultBlockState(), Block.UPDATE_CLIENTS);
		})));

		// The screens of the blocks.
		for (Block block : blocks)
		{
			if (!(block instanceof EntityBlock))
				continue;
			STEPS.add(new Step(4, () -> onServer(minecraft, player -> {
				BlockPos pos = stand(player, 0);
				player.serverLevel().setBlock(pos, block.defaultBlockState(), Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE);
				if (player.serverLevel().getBlockEntity(pos) instanceof MenuProvider menu)
					open(minecraft, BuiltInRegistries.BLOCK.getKey(block).getPath(), () -> onServer(minecraft, again -> again.openMenu(menu, pos)));
			})));
		}

		// The screens of the items, and the items in hand and on the ground.
		for (Item item : items)
		{
			STEPS.add(new Step(item instanceof MenuProvider ? 5 : 1, () -> onServer(minecraft, player -> {
				ItemStack stack = new ItemStack(item);
				player.setItemInHand(InteractionHand.MAIN_HAND, stack);
				if (item instanceof MenuProvider && !(item instanceof ItemCompositeFilter)) // That one has no screen on purpose.
					open(minecraft, BuiltInRegistries.ITEM.getKey(item).getPath(), () -> onServer(minecraft, again -> {
						if (item instanceof ItemSigilHolding)
							new KeyProcessorPacket(false).handle(again);
						else
							item.use(again.level(), again, InteractionHand.MAIN_HAND);
					}));
			})));
		}

		for (EntityType<?> type : entities)
		{
			STEPS.add(new Step(6, () -> onServer(minecraft, player -> {
				Entity entity = type.create(player.serverLevel());
				if (entity == null)
				{
					PROBLEMS.add("no entity " + EntityType.getKey(type));
					return;
				}
				entity.setPos(player.getX(), player.getY() + 1, player.getZ() + 4);
				entity.setNoGravity(true);
				player.serverLevel().addFreshEntity(entity);
			})));
		}
	}

	private static void checkModels(Minecraft minecraft, List<Block> blocks, List<Item> items)
	{
		BakedModel missing = minecraft.getModelManager().getMissingModel();
		for (Block block : blocks)
		{
			for (BlockState state : block.getStateDefinition().getPossibleStates())
			{
				if (state.getRenderShape() == RenderShape.MODEL && minecraft.getBlockRenderer().getBlockModel(state) == missing)
				{
					PROBLEMS.add("no model for block " + BuiltInRegistries.BLOCK.getKey(block).getPath());
					break;
				}
			}
			checkName(block.getDescriptionId());
		}
		for (Item item : items)
		{
			if (minecraft.getItemRenderer().getModel(new ItemStack(item), minecraft.level, minecraft.player, 0) == missing)
				PROBLEMS.add("no model for item " + BuiltInRegistries.ITEM.getKey(item).getPath());
			checkName(item.getDescriptionId(new ItemStack(item)));
			// Tooltips are client code that nothing else in the tests runs.
			for (ItemStack stack : List.of(new ItemStack(item), bound(minecraft, item)))
			{
				try
				{
					stack.getTooltipLines(Item.TooltipContext.of(minecraft.level), minecraft.player, net.minecraft.world.item.TooltipFlag.ADVANCED);
				} catch (RuntimeException e)
				{
					PROBLEMS.add("tooltip of " + BuiltInRegistries.ITEM.getKey(item).getPath() + ": " + e);
				}
			}
		}
	}

	private static ItemStack bound(Minecraft minecraft, Item item)
	{
		ItemStack stack = new ItemStack(item);
		wayoftime.bloodmagic.util.helper.BindableHelper.applyBinding(stack, minecraft.player);
		return stack;
	}

	private static void checkName(String key)
	{
		if (!net.minecraft.client.resources.language.I18n.exists(key))
			PROBLEMS.add("no name " + key);
	}

	/** Opens a screen right after this step, looks at it, and closes it. */
	private static void open(Minecraft minecraft, String name, Runnable open)
	{
		minecraft.execute(() -> {
			STEPS.addFirst(new Step(2, () -> {
				if (!(minecraft.screen instanceof AbstractContainerScreen<?>))
					PROBLEMS.add("no screen for " + name);
				else
					LOGGER.info("CLIENT TEST screen {}: {}", name, minecraft.screen.getClass().getSimpleName());
				if (minecraft.player != null)
					minecraft.player.closeContainer();
			}));
			STEPS.addFirst(new Step(10, open));
		});
	}

	private static BlockPos stand(ServerPlayer player, int index)
	{
		return player.blockPosition().offset(index % 8 - 4, 0, 3 + index / 8 * 2);
	}

	private static void onServer(Minecraft minecraft, Consumer<ServerPlayer> action)
	{
		MinecraftServer server = minecraft.getSingleplayerServer();
		server.execute(() -> {
			try
			{
				action.accept(server.getPlayerList().getPlayers().get(0));
			} catch (RuntimeException e)
			{
				LOGGER.error("CLIENT TEST server step failed", e);
				minecraft.execute(() -> PROBLEMS.add("server: " + e));
			}
		});
	}

	private static <T> List<T> ours(net.minecraft.core.Registry<T> registry)
	{
		List<T> found = new ArrayList<>();
		for (ResourceLocation id : registry.keySet())
		{
			if (id.getNamespace().equals("bloodmagic"))
				found.add(registry.get(id));
		}
		return found;
	}
}
