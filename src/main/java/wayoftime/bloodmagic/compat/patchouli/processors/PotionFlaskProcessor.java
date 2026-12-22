package wayoftime.bloodmagic.compat.patchouli.processors;

import net.minecraft.world.item.crafting.RecipeHolder;
import java.util.Arrays;
import java.util.Optional;
import java.util.stream.Collectors;
import net.minecraft.world.level.Level;
import org.apache.logging.log4j.LogManager;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Recipe;
import vazkii.patchouli.api.IComponentProcessor;
import vazkii.patchouli.api.IVariable;
import vazkii.patchouli.api.IVariableProvider;
import wayoftime.bloodmagic.common.item.BloodMagicItems;
import wayoftime.bloodmagic.common.item.potion.ItemAlchemyFlask;
import wayoftime.bloodmagic.common.recipe.BloodMagicRecipeType;
import wayoftime.bloodmagic.recipe.flask.RecipePotionFlaskBase;

/*
 * Example Page:
 * 
 * {
 *   "type": "bloodmagic:crafting_flask",    // Corresponding Template.
 *   "heading": "Title",    // (Optional) Title.
 *   "recipe": "recipe_id",    // Recipe ID.
 *   "text": "Extra text."    // (Optional) Extra text to go under the entry.
 * },
 */

public class PotionFlaskProcessor implements IComponentProcessor
{
	private RecipePotionFlaskBase recipe;
	private ResourceLocation recipeId;

	@Override
	public void setup(Level level, IVariableProvider variables)
	{
		ResourceLocation id = ResourceLocation.parse(variables.get("recipe", level.registryAccess()).asString());
		recipeId = id;
		Optional<? extends Recipe<?>> recipeHandler = level.getRecipeManager().byKey(id).map(RecipeHolder::value);
		if (recipeHandler.isPresent())
		{
			Recipe<?> recipe = recipeHandler.get();
			if (recipe.getType().equals(BloodMagicRecipeType.POTIONFLASK.get()))
			{
				this.recipe = (RecipePotionFlaskBase) recipe;
			}
		}
		if (this.recipe == null)
		{
			LogManager.getLogger().warn("Guidebook missing Potion Flask recipe {}", id);
		}
	}

	@Override
	public IVariable process(Level level,String key)
	{
		if (recipe == null)
		{
			return null;
		} else if (key.startsWith("input"))
		{
			int index = Integer.parseInt(key.substring(5)) - 1;
			if (recipe.getInput().size() > index)
			{
				return IVariable.wrapList(Arrays.stream(recipe.getInput().get(index).getItems()).map(item -> IVariable.from(item, level.registryAccess())).collect(Collectors.toList()), level.registryAccess());
			} else if (recipe.getInput().size() == index)
			{
				return IVariable.from(recipe.getExamplePotionFlask(), level.registryAccess());
			} else
			{
				return null;
			}
		}
		switch (key)
		{
		case "output":
		{
			ItemStack flaskStack = recipe.getExamplePotionFlask();
			ItemStack outputStack = recipe.getOutput(flaskStack, ((ItemAlchemyFlask) flaskStack.getItem()).getEffectHoldersOfFlask(flaskStack));
			((ItemAlchemyFlask) flaskStack.getItem()).resyncEffectInstances(outputStack);
			return IVariable.from(outputStack, level.registryAccess());
		}
		case "syphon":
			return IVariable.wrap(recipe.getSyphon());
		case "time":
			return IVariable.wrap(recipe.getTicks());
		case "tier":
			return IVariable.wrap(recipe.getMinimumTier());
		case "orb":
			switch (recipe.getMinimumTier())
			{
			case 0: // same as Case 1
			case 1:
				return IVariable.from(new ItemStack(BloodMagicItems.WEAK_BLOOD_ORB.get()), level.registryAccess());
			case 2:
				return IVariable.from(new ItemStack(BloodMagicItems.APPRENTICE_BLOOD_ORB.get()), level.registryAccess());
			case 3:
				return IVariable.from(new ItemStack(BloodMagicItems.MAGICIAN_BLOOD_ORB.get()), level.registryAccess());
			case 4:
				return IVariable.from(new ItemStack(BloodMagicItems.MASTER_BLOOD_ORB.get()), level.registryAccess());
			// case 5: return IVariable.from(new
			// ItemStack(BloodMagicItems.ARCHMAGES_BLOOD_ORB.get()));
			// case 6: return IVariable.from(new
			// ItemStack(BloodMagicItems.TRANSCENDENT_BLOOD_ORB.get()));
			default:
				LogManager.getLogger().warn("Guidebook unable to find large enough Blood Orb for {}", recipeId);
				return IVariable.from(new ItemStack(Items.BARRIER), level.registryAccess());
			}
		default:
			return null;
		}
	}

}
