package wayoftime.bloodmagic.recipe;

import net.minecraft.core.HolderLookup;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeInput;
import net.minecraft.world.level.Level;

/** Recipes the mod's own machines look up through {@code BloodMagicRecipeRegistrar}; vanilla crafting never matches them. */
public abstract class BloodMagicRecipe implements Recipe<RecipeInput>
{
	@Override
	public boolean matches(RecipeInput input, Level level)
	{
		return false;
	}

	@Override
	public boolean isSpecial()
	{
		return true;
	}

	@Override
	public ItemStack assemble(RecipeInput input, HolderLookup.Provider registries)
	{
		return ItemStack.EMPTY;
	}

	@Override
	public boolean canCraftInDimensions(int width, int height)
	{
		return true;
	}

	@Override
	public ItemStack getResultItem(HolderLookup.Provider registries)
	{
		return ItemStack.EMPTY;
	}
}
