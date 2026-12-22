package wayoftime.bloodmagic.recipe;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.Optional;
import wayoftime.bloodmagic.util.Constants;
import javax.annotation.Nonnull;
import net.minecraft.core.NonNullList;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import wayoftime.bloodmagic.common.recipe.BloodMagicRecipeType;
import wayoftime.bloodmagic.common.registries.BloodMagicRecipeSerializers;

public class RecipeAlchemyArray extends BloodMagicRecipe
{
	public static final MapCodec<RecipeAlchemyArray> CODEC = RecordCodecBuilder.mapCodec(i -> i.group(
			ResourceLocation.CODEC.optionalFieldOf(Constants.JSON.TEXTURE).forGetter(r -> Optional.ofNullable(r.texture)),
			Ingredient.CODEC.fieldOf(Constants.JSON.BASEINPUT).forGetter(RecipeAlchemyArray::getBaseInput),
			Ingredient.CODEC.fieldOf(Constants.JSON.ADDEDINPUT).forGetter(RecipeAlchemyArray::getAddedInput),
			RecipeCodecs.OPTIONAL_OUTPUT.forGetter(RecipeAlchemyArray::getOutput)).apply(i, (texture, base, added, output) -> new RecipeAlchemyArray(texture.orElse(null), base, added, output)));

	private final ResourceLocation texture;
	@Nonnull
	private final Ingredient baseInput;
	@Nonnull
	private final Ingredient addedInput;
	@Nonnull
	private final ItemStack output;

	public RecipeAlchemyArray(ResourceLocation texture, @Nonnull Ingredient baseIngredient, @Nonnull Ingredient addedIngredient, @Nonnull ItemStack result)
	{
		this.texture = texture;
		this.baseInput = baseIngredient;
		this.addedInput = addedIngredient;
		this.output = result;
	}

	@Nonnull
	public final ResourceLocation getTexture()
	{
		return texture;
	}

	@Nonnull
	public final Ingredient getBaseInput()
	{
		return baseInput;
	}

	@Nonnull
	public final Ingredient getAddedInput()
	{
		return addedInput;
	}

	@Override
	public final NonNullList<Ingredient> getIngredients()
	{
		NonNullList<Ingredient> list = NonNullList.create();
		list.add(getBaseInput());
		list.add(getAddedInput());
		return list;
	}

	@Nonnull
	public final ItemStack getOutput()
	{
		return output;
	}

	@Override
	public RecipeSerializer<RecipeAlchemyArray> getSerializer()
	{
		return BloodMagicRecipeSerializers.ARRAY.getRecipeSerializer();
	}

	@Override
	public RecipeType<RecipeAlchemyArray> getType()
	{
		return BloodMagicRecipeType.ARRAY.get();
	}
}
