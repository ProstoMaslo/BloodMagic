package wayoftime.bloodmagic.recipe;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import wayoftime.bloodmagic.util.Constants;
import java.util.ArrayList;
import java.util.List;
import javax.annotation.Nonnull;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import wayoftime.bloodmagic.common.item.routing.ICompositeItemFilterProvider;
import wayoftime.bloodmagic.common.item.routing.INestableItemFilterProvider;
import wayoftime.bloodmagic.common.registries.BloodMagicRecipeSerializers;

public class RecipeFilterMergeAlchemyTable extends RecipeAlchemyTable
{
	public static final MapCodec<RecipeFilterMergeAlchemyTable> FILTER_CODEC = RecordCodecBuilder.mapCodec(i -> i.group(
			Ingredient.CODEC_NONEMPTY.fieldOf(Constants.JSON.FILTER).forGetter(r -> r.filterIngredient),
			RecipeCodecs.inputs(MAX_INPUTS - 1).forGetter(r -> r.input),
			RecipeCodecs.OUTPUT.forGetter(r -> r.getOutput()),
			RecipeCodecs.SYPHON.forGetter(RecipeAlchemyTable::getSyphon),
			RecipeCodecs.TICKS.forGetter(RecipeAlchemyTable::getTicks),
			RecipeCodecs.TIER.forGetter(RecipeAlchemyTable::getMinimumTier)).apply(i, RecipeFilterMergeAlchemyTable::new));

	final Ingredient filterIngredient;

	public RecipeFilterMergeAlchemyTable(Ingredient filterIngredient, List<Ingredient> input, ItemStack output, int syphon, int ticks, int minimumTier)
	{
		super(input, output, syphon, ticks, minimumTier);
		this.filterIngredient = filterIngredient;
	}

	@Nonnull
	@Override
	public ItemStack getOutput(List<ItemStack> inputs)
	{
		int index = -1;
		for (int i = 0; i < inputs.size(); i++)
		{
			if (filterIngredient.test(inputs.get(i)))
			{
				index = i;
			}
		}

		if (index == -1)
		{
			return ItemStack.EMPTY;
		}

		ItemStack filterStack = inputs.get(index);
		if (!(filterStack.getItem() instanceof ICompositeItemFilterProvider))
		{
			return ItemStack.EMPTY;
		}

//		filterStack = filterStack.copy();
		// TODO: Add logic for combining.
		for (int i = 0; i < inputs.size(); i++)
		{
			if (i == index || inputs.get(i).isEmpty())
			{
				continue;
			}

			ItemStack inputStack = inputs.get(i);
			if (!(inputStack.getItem() instanceof INestableItemFilterProvider))
			{
				continue;
			}

			if (((ICompositeItemFilterProvider) filterStack.getItem()).canReceiveNestedFilter(filterStack, inputStack))
			{
				filterStack = ((ICompositeItemFilterProvider) filterStack.getItem()).nestFilter(filterStack, inputStack);
			} else {
                return ItemStack.EMPTY;
            }
		}

		return filterStack;
	}

	@Override
	public List<Ingredient> getInput()
	{
		List<Ingredient> returnInputs = new ArrayList<Ingredient>(input);
		returnInputs.add(filterIngredient);
		return returnInputs;
	}

	@Override
	public RecipeSerializer<RecipeFilterMergeAlchemyTable> getSerializer()
	{
		return BloodMagicRecipeSerializers.FILTERALCHEMYTABLE.getRecipeSerializer();
	}
}
