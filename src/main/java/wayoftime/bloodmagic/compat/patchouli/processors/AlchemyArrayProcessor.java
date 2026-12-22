package wayoftime.bloodmagic.compat.patchouli.processors;

import net.minecraft.world.item.crafting.RecipeHolder;
import java.util.Arrays;
import java.util.Optional;
import java.util.stream.Collectors;
import net.minecraft.world.level.Level;
import org.apache.logging.log4j.LogManager;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.crafting.Recipe;
import vazkii.patchouli.api.IComponentProcessor;
import vazkii.patchouli.api.IVariable;
import vazkii.patchouli.api.IVariableProvider;
import wayoftime.bloodmagic.common.recipe.BloodMagicRecipeType;
import wayoftime.bloodmagic.recipe.RecipeAlchemyArray;

/*
 * Example Page:
 * 
 * {
 *   "type": "bloodmagic:crafting_array",    // Corresponding Template.
 *   "heading": "Title",    // (Optional) Title.
 *   "recipe": "recipe_id",    // Recipe ID.
 *   "text": "Extra text."    // (Optional) Extra text to go under the entry.
 * },
 */

public class AlchemyArrayProcessor implements IComponentProcessor
{
	private RecipeAlchemyArray recipe;

	@Override
	public void setup(Level level, IVariableProvider variables)
	{
		ResourceLocation id = ResourceLocation.parse(variables.get("recipe", level.registryAccess()).asString());
		Optional<? extends Recipe<?>> recipeHandler = level.getRecipeManager().byKey(id).map(RecipeHolder::value);
		if (recipeHandler.isPresent())
		{
			Recipe<?> recipe = recipeHandler.get();
			if (recipe.getType().equals(BloodMagicRecipeType.ARRAY.get()))
			{
				this.recipe = (RecipeAlchemyArray) recipe;
			}
		}
		if (this.recipe == null)
		{
			LogManager.getLogger().warn("Guidebook missing Alchemy Array recipe {}", id);
		}
	}

	@Override
	public IVariable process(Level level, String key)
	{
		if (recipe == null)
		{
			return null;
		}
		switch (key)
		{
		case "baseinput":
			return IVariable.wrapList(Arrays.stream(recipe.getBaseInput().getItems()).map(item -> IVariable.from(item, level.registryAccess())).collect(Collectors.toList()), level.registryAccess());
		case "addedinput":
			return IVariable.wrapList(Arrays.stream(recipe.getAddedInput().getItems()).map(item -> IVariable.from(item, level.registryAccess())).collect(Collectors.toList()), level.registryAccess());
		case "output":
			return IVariable.from(recipe.getOutput(), level.registryAccess());
		default:
			return null;
		}
	}

}
