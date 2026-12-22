package wayoftime.bloodmagic.recipe.flask;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.Holder;
import wayoftime.bloodmagic.util.Constants;
import net.minecraft.util.ExtraCodecs;
import com.mojang.serialization.Codec;
import wayoftime.bloodmagic.recipe.RecipeCodecs;
import java.util.ArrayList;
import java.util.List;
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

public class RecipePotionIncreasePotency extends RecipePotionFlaskBase
{
	public static final MapCodec<RecipePotionIncreasePotency> CODEC = RecordCodecBuilder.mapCodec(i -> i.group(
			RecipeCodecs.inputs(MAX_INPUTS).forGetter(RecipePotionFlaskBase::getInput),
			RecipeCodecs.EFFECT.forGetter(r -> r.outputEffect),
			ExtraCodecs.NON_NEGATIVE_INT.fieldOf(Constants.JSON.AMPLIFIER).forGetter(r -> r.amplifier),
			Codec.DOUBLE.fieldOf(Constants.JSON.AMP_DUR_MOD).forGetter(r -> r.ampDurationMod),
			RecipeCodecs.SYPHON.forGetter(RecipePotionFlaskBase::getSyphon),
			RecipeCodecs.TICKS.forGetter(RecipePotionFlaskBase::getTicks),
			RecipeCodecs.TIER.forGetter(RecipePotionFlaskBase::getMinimumTier)).apply(i, RecipePotionIncreasePotency::new));

	public Holder<MobEffect> outputEffect;
	public int amplifier;
	public double ampDurationMod;

	public RecipePotionIncreasePotency(List<Ingredient> input, Holder<MobEffect> outputEffect, int amplifier, double ampDurationMod, int syphon, int ticks, int minimumTier)
	{
		super(input, syphon, ticks, minimumTier);
		this.outputEffect = outputEffect;
		this.amplifier = amplifier;
		this.ampDurationMod = ampDurationMod;
	}

	@Override
	public RecipeSerializer<? extends RecipePotionIncreasePotency> getSerializer()
	{
		return BloodMagicRecipeSerializers.POTIONPOTENCY.getRecipeSerializer();
	}

	@Override
	public RecipeType<RecipePotionFlaskBase> getType()
	{
		return BloodMagicRecipeType.POTIONFLASK.get();
	}

	@Override
	public boolean canModifyFlask(ItemStack flaskStack, List<EffectHolder> flaskEffectList)
	{
		for (EffectHolder holder : flaskEffectList)
		{
			if (holder.getPotion().equals(outputEffect))
			{
				return holder.getAmplifier() < amplifier || (holder.getAmplifier() == amplifier && holder.getAmpDurationMod() < ampDurationMod);
			}
		}

		return false;
	}

	@Override
	public ItemStack getOutput(ItemStack flaskStack, List<EffectHolder> flaskEffectList)
	{
		ItemStack copyStack = flaskStack.copy();

		for (EffectHolder holder : flaskEffectList)
		{
			if (holder.getPotion().equals(outputEffect))
			{
				holder.setAmplifier(amplifier);
				holder.setAmpDurationMod(ampDurationMod);
			}
		}

		((ItemAlchemyFlask) copyStack.getItem()).setEffectHoldersOfFlask(copyStack, flaskEffectList);

		return copyStack;
	}

	@Override
	public int getPriority(List<EffectHolder> flaskEffectList)
	{
		for (int i = 0; i < flaskEffectList.size(); i++)
		{
			EffectHolder holder = flaskEffectList.get(i);
			if (holder.getPotion().equals(outputEffect))
			{
				return i + 1;
			}
		}

		return 0;
	}

	@Override
	public List<EffectHolder> getExampleEffectList()
	{
		List<EffectHolder> holderList = new ArrayList<>();
		holderList.add(new EffectHolder(outputEffect, 3600, 0, 1, 1));
		return holderList;
	}
}