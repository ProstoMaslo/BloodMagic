package wayoftime.bloodmagic.recipe;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.stream.Stream;
import java.util.Optional;
import wayoftime.bloodmagic.util.Constants;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.Codec;
import java.util.List;
import javax.annotation.Nonnegative;
import javax.annotation.Nonnull;
import com.google.common.base.Preconditions;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import wayoftime.bloodmagic.common.recipe.BloodMagicRecipeType;
import wayoftime.bloodmagic.common.registries.BloodMagicRecipeSerializers;

public class RecipeTartaricForge extends BloodMagicRecipe
{
	public static final int MAX_INPUTS = 4;
	/** Written as input0, input1 and so on. */
	private static final MapCodec<List<Ingredient>> INPUTS = RecordCodecBuilder.<List<Ingredient>>mapCodec(i -> i.group(slot(0), slot(1), slot(2), slot(3)).apply(i, (a, b, c, d) -> Stream.of(a, b, c, d).flatMap(Optional::stream).toList()))
			.validate(list -> list.isEmpty() ? DataResult.error(() -> "A soul forge recipe needs at least one input") : DataResult.success(list));

	private static RecordCodecBuilder<List<Ingredient>, Optional<Ingredient>> slot(int index)
	{
		return Ingredient.CODEC_NONEMPTY.optionalFieldOf(Constants.JSON.INPUT + index).forGetter(list -> index < list.size() ? Optional.of(list.get(index)) : Optional.empty());
	}

	public static final MapCodec<RecipeTartaricForge> CODEC = RecordCodecBuilder.mapCodec(i -> i.group(
			INPUTS.forGetter(RecipeTartaricForge::getInput),
			RecipeCodecs.OUTPUT.forGetter(RecipeTartaricForge::getOutput),
			Codec.doubleRange(0, Double.MAX_VALUE).fieldOf(Constants.JSON.TARTARIC_MINIMUM).forGetter(RecipeTartaricForge::getMinimumSouls),
			Codec.doubleRange(0, Double.MAX_VALUE).fieldOf(Constants.JSON.TARTARIC_DRAIN).forGetter(RecipeTartaricForge::getSoulDrain)).apply(i, RecipeTartaricForge::new));

	@Nonnull
	private final List<Ingredient> input;
	@Nonnull
	private final ItemStack output;
	@Nonnegative
	private final double minimumSouls;
	@Nonnegative
	private final double soulDrain;

	public RecipeTartaricForge(@Nonnull List<Ingredient> input, @Nonnull ItemStack output, @Nonnegative double minimumSouls, @Nonnegative double soulDrain)
	{
		Preconditions.checkNotNull(input, "input cannot be null.");
		Preconditions.checkNotNull(output, "output cannot be null.");
		Preconditions.checkArgument(minimumSouls >= 0, "minimumSouls cannot be negative.");
		Preconditions.checkArgument(soulDrain >= 0, "soulDrain cannot be negative.");

		this.input = input;
		this.output = output;
		this.minimumSouls = minimumSouls;
		this.soulDrain = soulDrain;
	}

	@Nonnull
	public final List<Ingredient> getInput()
	{
		return input;
	}

	@Nonnull
	public final ItemStack getOutput()
	{
		return output;
	}

	@Nonnegative
	public final double getMinimumSouls()
	{
		return minimumSouls;
	}

	@Nonnegative
	public final double getSoulDrain()
	{
		return soulDrain;
	}

	@Override
	public RecipeSerializer<RecipeTartaricForge> getSerializer()
	{
		return BloodMagicRecipeSerializers.TARTARIC.getRecipeSerializer();
	}

	@Override
	public RecipeType<RecipeTartaricForge> getType()
	{
		return BloodMagicRecipeType.TARTARICFORGE.get();
	}
}