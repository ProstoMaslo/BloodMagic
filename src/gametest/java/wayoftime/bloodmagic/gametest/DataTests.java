package wayoftime.bloodmagic.gametest;

import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.FileToIdConverter;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;
import wayoftime.bloodmagic.common.item.BloodMagicItems;
import wayoftime.bloodmagic.recipe.RecipeARC;
import wayoftime.bloodmagic.recipe.RecipeAlchemyTable;
import wayoftime.bloodmagic.recipe.RecipeBloodAltar;
import wayoftime.bloodmagic.recipe.RecipeTartaricForge;

import java.util.List;
import java.util.Set;
import java.util.TreeSet;
import java.util.stream.Collectors;

/** What the mod ships as data must load: a recipe or loot table that fails to parse is only a line in the log. */
@GameTestHolder(BloodMagicTests.MODID)
@PrefixGameTestTemplate(false)
public class DataTests
{
	/** Meteors are left out of the count: some belong to mods that aren't there in the tests. */
	@GameTest(template = BloodMagicTests.ARENA)
	public static void everyRecipeLoads(GameTestHelper helper)
	{
		MinecraftServer server = helper.getLevel().getServer();
		Set<ResourceLocation> missing = new TreeSet<>(FileToIdConverter.json("recipe").listMatchingResources(server.getResourceManager()).keySet().stream()
				.map(FileToIdConverter.json("recipe")::fileToId).filter(id -> id.getNamespace().equals("bloodmagic") && !id.getPath().startsWith("meteor/")).collect(Collectors.toSet()));
		int files = missing.size();
		server.getRecipeManager().getRecipes().forEach(recipe -> missing.remove(recipe.id()));
		helper.assertTrue(files > 700, "Only " + files + " recipe files found");
		helper.assertTrue(missing.isEmpty(), missing.size() + " of " + files + " recipes did not load: " + missing);
		helper.succeed();
	}

	@GameTest(template = BloodMagicTests.ARENA)
	public static void everyLootTableLoads(GameTestHelper helper)
	{
		MinecraftServer server = helper.getLevel().getServer();
		FileToIdConverter files = FileToIdConverter.json("loot_table");
		Set<ResourceLocation> missing = new TreeSet<>(files.listMatchingResources(server.getResourceManager()).keySet().stream().map(files::fileToId).filter(id -> id.getNamespace().equals("bloodmagic")).collect(Collectors.toSet()));
		int count = missing.size();
		missing.removeAll(server.reloadableRegistries().getKeys(Registries.LOOT_TABLE));
		helper.assertTrue(count > 200, "Only " + count + " loot tables found");
		helper.assertTrue(missing.isEmpty(), missing.size() + " loot tables did not load: " + missing);
		helper.succeed();
	}

	/** An ingredient naming a tag nobody fills makes a recipe that can never be made. */
	@GameTest(template = BloodMagicTests.ARENA)
	public static void recipesCanBeMade(GameTestHelper helper)
	{
		Set<String> dead = new TreeSet<>();
		for (RecipeHolder<?> holder : helper.getLevel().getRecipeManager().getRecipes())
		{
			if (!holder.id().getNamespace().equals("bloodmagic"))
				continue;
			List<Ingredient> inputs = switch (holder.value())
			{
			case RecipeBloodAltar altar -> List.of(altar.getInput());
			case RecipeARC arc -> List.of(arc.getInput(), arc.getTool());
			case RecipeAlchemyTable table -> table.getInput();
			case RecipeTartaricForge forge -> forge.getInput();
			default -> holder.value().getIngredients();
			};
			for (Ingredient input : inputs)
			{
				if (input != Ingredient.EMPTY && input.hasNoItems())
					dead.add(holder.id().getPath());
			}
		}
		helper.assertTrue(dead.isEmpty(), dead.size() + " recipes have an input nothing fits: " + dead);
		helper.succeed();
	}

	@GameTest(template = BloodMagicTests.ARENA)
	public static void toolsKeepWorking(GameTestHelper helper)
	{
		helper.assertTrue(new ItemStack(BloodMagicItems.SENTIENT_PICKAXE.get()).is(net.minecraft.tags.ItemTags.PICKAXES), "The sentient pickaxe is no pickaxe");
		helper.succeed();
	}

	/** A block entity that does not accept its own block throws as soon as the block is placed. */
	@GameTest(template = BloodMagicTests.ARENA)
	public static void everyBlockCanBePlaced(GameTestHelper helper)
	{
		Set<String> broken = new TreeSet<>();
		for (var entry : net.minecraft.core.registries.BuiltInRegistries.BLOCK.entrySet())
		{
			if (!entry.getKey().location().getNamespace().equals("bloodmagic"))
				continue;
			try
			{
				helper.setBlock(new net.minecraft.core.BlockPos(8, 4, 8), entry.getValue());
			} catch (RuntimeException e)
			{
				broken.add(entry.getKey().location().getPath() + ": " + e.getMessage());
			}
		}
		helper.assertTrue(broken.isEmpty(), broken.toString());
		helper.succeed();
	}
}
