package wayoftime.bloodmagic.recipe;

import wayoftime.bloodmagic.util.helper.PotionHelper;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.Optional;
import wayoftime.bloodmagic.util.Constants;
import net.minecraft.util.ExtraCodecs;
import com.mojang.serialization.Codec;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Random;
import net.minecraft.util.RandomSource;
import org.apache.commons.lang3.tuple.Pair;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.neoforged.neoforge.fluids.FluidStack;
import wayoftime.bloodmagic.common.registries.BloodMagicRecipeSerializers;
import wayoftime.bloodmagic.recipe.helper.FluidStackIngredient;

public class RecipeARCPotion extends RecipeARC
{
	public static final MapCodec<RecipeARCPotion> POTION_CODEC = RecordCodecBuilder.mapCodec(i -> i.group(
			RecipeCodecs.INPUT.forGetter(RecipeARC::getInput),
			ExtraCodecs.POSITIVE_INT.fieldOf(Constants.JSON.INPUT_SIZE).forGetter(RecipeARC::getRequiredInputCount),
			Ingredient.CODEC_NONEMPTY.fieldOf(Constants.JSON.TOOL).forGetter(RecipeARC::getTool),
			RecipeCodecs.INPUT_FLUID.forGetter(r -> Optional.ofNullable(r.getFluidIngredient())),
			RecipeCodecs.OUTPUT.forGetter(r -> r.output),
			RecipeCodecs.ADDED_OUTPUTS.forGetter(r -> r.addedItems),
			RecipeCodecs.OUTPUT_FLUID.forGetter(RecipeARC::getFluidOutput),
			Codec.BOOL.fieldOf("consumeingredient").forGetter(RecipeARC::getConsumeIngredient)).apply(i, (input, size, tool, fluid, output, added, outFluid, consume) -> new RecipeARCPotion(input, size, tool, fluid.orElse(null), output, added, outFluid, consume)));

	public RecipeARCPotion(Ingredient input, int inputSize, Ingredient arc_tool, FluidStackIngredient inputFluid, ItemStack output, List<Pair<ItemStack, Pair<Double, Double>>> addedItems, FluidStack outputFluid, boolean consumeIngredient)
	{
		super(input, inputSize, arc_tool, inputFluid, output, addedItems, outputFluid, consumeIngredient);
	}

	public List<ItemStack> getAllListedOutputs(ItemStack inputStack, ItemStack toolStack)
	{
		if (toolStack.isEmpty())
		{
			return super.getAllListedOutputs(inputStack, toolStack);
		}

		List<ItemStack> list = new ArrayList<ItemStack>();
		Collection<MobEffectInstance> collection = PotionHelper.getMobEffects(toolStack);
		ItemStack outputCopyStack = output.copy();
		PotionHelper.setMobEffects(outputCopyStack, collection);

		list.add(outputCopyStack);
		for (Pair<ItemStack, Pair<Double, Double>> pair : addedItems)
		{
			list.add(pair.getLeft().copy());
		}

		return list;
	}

	public List<ItemStack> getAllOutputs(RandomSource rand, ItemStack inputStack, ItemStack toolStack, double secondaryBonus)
	{
		if (toolStack.isEmpty())
		{
			return super.getAllOutputs(rand, inputStack, toolStack, secondaryBonus);
		}

		List<ItemStack> list = new ArrayList<ItemStack>();
		Collection<MobEffectInstance> collection = PotionHelper.getMobEffects(toolStack);
		ItemStack outputCopyStack = output.copy();
		PotionHelper.setMobEffects(outputCopyStack, collection);

		list.add(outputCopyStack);

		for (Pair<ItemStack, Pair<Double, Double>> pair : addedItems)
		{
			Pair<Double, Double> bonus = pair.getRight();
			if (rand.nextDouble() < (bonus.getLeft() + secondaryBonus * bonus.getRight()))
				list.add(pair.getLeft().copy());
		}

		return list;
	}

	@Override
	public boolean breakTool()
	{
		return false;
	}

	@Override
	public RecipeSerializer<? extends RecipeARCPotion> getSerializer()
	{
		return BloodMagicRecipeSerializers.ARC_POTION.getRecipeSerializer();
	}
}
