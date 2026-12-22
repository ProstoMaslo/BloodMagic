package wayoftime.bloodmagic.recipe.flask;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.Holder;
import wayoftime.bloodmagic.util.Constants;
import net.minecraft.util.ExtraCodecs;
import com.mojang.serialization.Codec;
import wayoftime.bloodmagic.recipe.RecipeCodecs;
import java.util.ArrayList;
import java.util.List;
import org.apache.commons.lang3.tuple.Pair;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import wayoftime.bloodmagic.common.item.potion.ItemAlchemyFlask;
import wayoftime.bloodmagic.common.recipe.BloodMagicRecipeType;
import wayoftime.bloodmagic.common.registries.BloodMagicRecipeSerializers;
import wayoftime.bloodmagic.recipe.EffectHolder;

public class RecipePotionTransform extends RecipePotionFlaskBase
{
	private static final Codec<Pair<Holder<MobEffect>, Integer>> OUTPUT_EFFECT = RecordCodecBuilder.create(i -> i.group(
			BuiltInRegistries.MOB_EFFECT.holderByNameCodec().fieldOf(Constants.JSON.EFFECT).forGetter(Pair::getLeft),
			ExtraCodecs.NON_NEGATIVE_INT.fieldOf(Constants.JSON.DURATION).forGetter(Pair::getRight)).apply(i, Pair::of));
	public static final MapCodec<RecipePotionTransform> CODEC = RecordCodecBuilder.mapCodec(i -> i.group(
			RecipeCodecs.inputs(MAX_INPUTS).forGetter(RecipePotionFlaskBase::getInput),
			OUTPUT_EFFECT.listOf().fieldOf(Constants.JSON.OUTPUT_EFFECT).forGetter(r -> r.outputEffectList),
			BuiltInRegistries.MOB_EFFECT.holderByNameCodec().listOf().fieldOf(Constants.JSON.INPUT_EFFECT).forGetter(r -> r.inputEffectList),
			RecipeCodecs.SYPHON.forGetter(RecipePotionFlaskBase::getSyphon),
			RecipeCodecs.TICKS.forGetter(RecipePotionFlaskBase::getTicks),
			RecipeCodecs.TIER.forGetter(RecipePotionFlaskBase::getMinimumTier)).apply(i, RecipePotionTransform::new));

	public List<Pair<Holder<MobEffect>, Integer>> outputEffectList;
	public List<Holder<MobEffect>> inputEffectList;

	public RecipePotionTransform(List<Ingredient> input, List<Pair<Holder<MobEffect>, Integer>> outputEffectList, List<Holder<MobEffect>> inputEffectList, int syphon, int ticks, int minimumTier)
	{
		super(input, syphon, ticks, minimumTier);
		this.outputEffectList = outputEffectList;
		this.inputEffectList = inputEffectList;
	}

	@Override
	public RecipeSerializer<? extends RecipePotionTransform> getSerializer()
	{
		return BloodMagicRecipeSerializers.POTIONTRANSFORM.getRecipeSerializer();
	}

	@Override
	public RecipeType<RecipePotionFlaskBase> getType()
	{
		return BloodMagicRecipeType.POTIONFLASK.get();
	}

	@Override
	public boolean canModifyFlask(ItemStack flaskStack, List<EffectHolder> flaskEffectList)
	{
//		System.out.println("Passed ingredient check");
		if (flaskEffectList.size() < inputEffectList.size())
			return false;

//		System.out.println("Checking if the effects are valid. Recipe inputs: " + inputEffectList.size() + ", recipe outputs: " + outputEffectList.size());

		int duplicateCount = getDuplicateEffects(flaskEffectList);
		if (duplicateCount >= outputEffectList.size())
		{
			return false;
		}

		List<Holder<MobEffect>> recipeInput = new ArrayList<>(inputEffectList);

		for (int i = 0; i < flaskEffectList.size(); i++)
		{
			Holder<MobEffect> flaskEffect = flaskEffectList.get(i).getPotion();

			boolean matched = false;
			for (int j = 0; j < recipeInput.size(); j++)
			{
				Holder<MobEffect> ingredient = recipeInput.get(j);
				if (ingredient.equals(flaskEffect))
				{
					recipeInput.remove(j);
					matched = true;
					break;
				}
			}

			if (!matched)
				continue;
		}

		return recipeInput.isEmpty();
	}

	// Checks the contained effects of the flask. If they are a match, also compares
	// base duration.
	protected int getDuplicateEffects(List<EffectHolder> flaskEffectList)
	{
		int duplicateCount = 0;
		List<Pair<Holder<MobEffect>, Integer>> recipeOutput = new ArrayList<>(outputEffectList);

		for (int i = 0; i < flaskEffectList.size(); i++)
		{
			Holder<MobEffect> flaskEffect = flaskEffectList.get(i).getPotion();
			int flaskBaseDuration = flaskEffectList.get(i).getBaseDuration();

			for (int j = 0; j < recipeOutput.size(); j++)
			{
				Pair<Holder<MobEffect>, Integer> output = recipeOutput.get(j);
				if (output.getKey().equals(flaskEffect) && output.getValue() <= flaskBaseDuration)
				{
					recipeOutput.remove(j);
					duplicateCount++;
					break;
				}
			}
		}

		return duplicateCount;
	}

	@Override
	public ItemStack getOutput(ItemStack flaskStack, List<EffectHolder> flaskEffectList)
	{
		ItemStack copyStack = flaskStack.copy();

		boolean savePotencies = outputEffectList.size() == 1 && inputEffectList.size() == 1;
		int amplifier = 0;
		double ampDurMod = 1;
		double lengthDurMod = 1;

		// Remove inputs
		List<EffectHolder> flaskEffectCopyList = new ArrayList<>(flaskEffectList);
		for (int i = 0; i < inputEffectList.size(); i++)
		{
			Holder<MobEffect> inputEffect = inputEffectList.get(i);
//			int outputBaseDuration = outputEffectList.get(i).getValue();

			for (int j = 0; j < flaskEffectCopyList.size(); j++)
			{
				EffectHolder flaskEffect = flaskEffectCopyList.get(j);
				if (flaskEffect.getPotion().equals(inputEffect))
				{
					if (savePotencies)
					{
						amplifier = flaskEffect.getAmplifier();
						ampDurMod = flaskEffect.getAmpDurationMod();
						lengthDurMod = flaskEffect.getLengthDurationMod();
					}

					flaskEffectCopyList.remove(j);
					break;
				}
			}
		}

		// Check if the outputs already exist in here. If it does, check/change the
		// duration
		boolean[] alreadyAddedArray = new boolean[outputEffectList.size()];

		outputLoop: for (int i = 0; i < outputEffectList.size(); i++)
		{
			Holder<MobEffect> outputEffect = outputEffectList.get(i).getKey();
			int outputBaseDuration = outputEffectList.get(i).getValue();

			for (int j = 0; j < flaskEffectCopyList.size(); j++)
			{
				EffectHolder flaskEffect = flaskEffectCopyList.get(j);
				if (flaskEffect.getPotion().equals(outputEffect))
				{
					alreadyAddedArray[i] = true;
					if (flaskEffect.getBaseDuration() < outputBaseDuration)
					{
						flaskEffect.setBaseDuration(outputBaseDuration);
					}

					continue outputLoop;
				}
			}

			alreadyAddedArray[i] = false;
		}

		for (int i = 0; i < outputEffectList.size(); i++)
		{
			flaskEffectCopyList.add(new EffectHolder(outputEffectList.get(i).getKey(), outputEffectList.get(i).getValue(), amplifier, ampDurMod, lengthDurMod));
		}

		((ItemAlchemyFlask) copyStack.getItem()).setEffectHoldersOfFlask(copyStack, flaskEffectCopyList);

		return copyStack;
	}

	@Override
	public int getPriority(List<EffectHolder> flaskEffectList)
	{
		int prio = 0;
		for (int i = 0; i < flaskEffectList.size(); i++)
		{
			EffectHolder holder = flaskEffectList.get(i);
			for (int j = 0; j < inputEffectList.size(); j++)
			{
				if (holder.getPotion().equals(inputEffectList.get(j)))
				{
					prio += i + 1;
				}
			}
		}

		return prio;
	}

	@Override
	public List<EffectHolder> getExampleEffectList()
	{
		List<EffectHolder> holderList = new ArrayList<>();
		for (Holder<MobEffect> inputEffect : inputEffectList)
		{
			holderList.add(new EffectHolder(inputEffect, 3600, 0, 1, 1));
		}

		return holderList;
	}
}
