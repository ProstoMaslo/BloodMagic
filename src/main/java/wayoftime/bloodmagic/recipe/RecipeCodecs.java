package wayoftime.bloodmagic.recipe;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.neoforged.neoforge.fluids.FluidStack;
import org.apache.commons.lang3.tuple.Pair;
import wayoftime.bloodmagic.recipe.helper.FluidStackIngredient;
import wayoftime.bloodmagic.util.Constants;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * The fields that the mod's recipe types share. Numbers a player pays with are never negative, so a broken data
 * pack cannot turn a cost into a gain.
 */
public final class RecipeCodecs
{
	public static final MapCodec<Ingredient> INPUT = Ingredient.CODEC_NONEMPTY.fieldOf(Constants.JSON.INPUT);
	public static final MapCodec<ItemStack> OUTPUT = ItemStack.CODEC.fieldOf(Constants.JSON.OUTPUT);
	/** Alchemy arrays that only have an effect write an empty output. */
	public static final MapCodec<ItemStack> OPTIONAL_OUTPUT = ItemStack.CODEC.optionalFieldOf(Constants.JSON.OUTPUT, ItemStack.EMPTY);
	public static final MapCodec<Integer> SYPHON = ExtraCodecs.NON_NEGATIVE_INT.fieldOf(Constants.JSON.SYPHON);
	public static final MapCodec<Integer> TICKS = ExtraCodecs.NON_NEGATIVE_INT.fieldOf(Constants.JSON.TICKS);
	public static final MapCodec<Integer> TIER = ExtraCodecs.NON_NEGATIVE_INT.fieldOf(Constants.JSON.ALTAR_TIER);
	public static final MapCodec<Holder<MobEffect>> EFFECT = BuiltInRegistries.MOB_EFFECT.holderByNameCodec().fieldOf(Constants.JSON.EFFECT);

	public static final MapCodec<Optional<FluidStackIngredient>> INPUT_FLUID = FluidStackIngredient.CODEC.optionalFieldOf(Constants.JSON.INPUT_FLUID);
	private static final Codec<FluidStack> FLUID = RecordCodecBuilder.create(i -> i.group(
			FluidStack.FLUID_NON_EMPTY_CODEC.fieldOf(Constants.JSON.FLUID).forGetter(FluidStack::getFluidHolder),
			ExtraCodecs.POSITIVE_INT.fieldOf(Constants.JSON.AMOUNT).forGetter(FluidStack::getAmount)).apply(i, FluidStack::new));
	public static final MapCodec<FluidStack> OUTPUT_FLUID = FLUID.optionalFieldOf(Constants.JSON.OUTPUT_FLUID).xmap(o -> o.orElse(FluidStack.EMPTY), f -> f.isEmpty() ? Optional.empty() : Optional.of(f));

	private static final Codec<Pair<ItemStack, Pair<Double, Double>>> ADDED_OUTPUT = RecordCodecBuilder.create(i -> i.group(
			ItemStack.CODEC.fieldOf(Constants.JSON.TYPE).forGetter(Pair::getLeft),
			Codec.DOUBLE.fieldOf(Constants.JSON.MAIN_CHANCE).forGetter(p -> p.getRight().getLeft()),
			Codec.DOUBLE.fieldOf(Constants.JSON.CHANCE).forGetter(p -> p.getRight().getRight())).apply(i, (stack, main, chance) -> Pair.of(stack, Pair.of(main, chance))));
	public static final MapCodec<List<Pair<ItemStack, Pair<Double, Double>>>> ADDED_OUTPUTS = ADDED_OUTPUT.sizeLimitedListOf(RecipeARC.MAX_RANDOM_OUTPUTS).optionalFieldOf(Constants.JSON.ADDEDOUTPUT, List.of()).xmap(ArrayList::new, l -> l);

	private RecipeCodecs()
	{
	}

	public static MapCodec<List<Ingredient>> inputs(int max)
	{
		return Ingredient.CODEC_NONEMPTY.sizeLimitedListOf(max).fieldOf(Constants.JSON.INPUT);
	}
}
