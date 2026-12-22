package wayoftime.bloodmagic.recipe;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import wayoftime.bloodmagic.util.Constants;
import javax.annotation.Nonnull;
import com.google.common.base.Preconditions;
import net.minecraft.core.NonNullList;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import wayoftime.bloodmagic.common.recipe.BloodMagicRecipeType;
import wayoftime.bloodmagic.common.registries.BloodMagicRecipeSerializers;

public class RecipeLivingDowngrade extends BloodMagicRecipe
{
	public static final MapCodec<RecipeLivingDowngrade> CODEC = RecordCodecBuilder.mapCodec(i -> i.group(
			RecipeCodecs.INPUT.forGetter(RecipeLivingDowngrade::getInput),
			ResourceLocation.CODEC.fieldOf(Constants.JSON.RESOURCE).forGetter(RecipeLivingDowngrade::getLivingArmourResource)).apply(i, RecipeLivingDowngrade::new));

	@Nonnull
	private final Ingredient input;
	@Nonnull
	private final ResourceLocation livingArmourRL;

	public RecipeLivingDowngrade(@Nonnull Ingredient input, @Nonnull ResourceLocation livingArmourRL)
	{
		Preconditions.checkNotNull(input, "input cannot be null.");
		Preconditions.checkNotNull(livingArmourRL, "output cannot be null.");

		this.input = input;
		this.livingArmourRL = livingArmourRL;
	}

	@Nonnull
	public final Ingredient getInput()
	{
		return input;
	}

	@Override
	public final NonNullList<Ingredient> getIngredients()
	{
		NonNullList<Ingredient> list = NonNullList.create();
		list.add(getInput());
		return list;
	}

	@Nonnull
	public final ResourceLocation getLivingArmourResource()
	{
		return livingArmourRL;
	}

	@Override
	public RecipeSerializer<RecipeLivingDowngrade> getSerializer()
	{
		return BloodMagicRecipeSerializers.LIVINGDOWNGRADE.getRecipeSerializer();
	}

	@Override
	public RecipeType<RecipeLivingDowngrade> getType()
	{
		return BloodMagicRecipeType.LIVINGDOWNGRADE.get();
	}
}