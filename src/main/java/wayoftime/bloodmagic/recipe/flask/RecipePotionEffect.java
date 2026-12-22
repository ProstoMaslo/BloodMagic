package wayoftime.bloodmagic.recipe.flask;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.Holder;
import wayoftime.bloodmagic.util.Constants;
import net.minecraft.util.ExtraCodecs;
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

public class RecipePotionEffect extends RecipePotionFlaskBase
{
	public static final MapCodec<RecipePotionEffect> CODEC = RecordCodecBuilder.mapCodec(i -> i.group(
			RecipeCodecs.inputs(MAX_INPUTS).forGetter(RecipePotionFlaskBase::getInput),
			RecipeCodecs.EFFECT.forGetter(r -> r.outputEffect),
			ExtraCodecs.NON_NEGATIVE_INT.fieldOf(Constants.JSON.DURATION).forGetter(r -> r.baseDuration),
			RecipeCodecs.SYPHON.forGetter(RecipePotionFlaskBase::getSyphon),
			RecipeCodecs.TICKS.forGetter(RecipePotionFlaskBase::getTicks),
			RecipeCodecs.TIER.forGetter(RecipePotionFlaskBase::getMinimumTier)).apply(i, RecipePotionEffect::new));

	public Holder<MobEffect> outputEffect;
	public int baseDuration;

	public RecipePotionEffect(List<Ingredient> input, Holder<MobEffect> outputEffect, int baseDuration, int syphon, int ticks, int minimumTier)
	{
		super(input, syphon, ticks, minimumTier);
		this.outputEffect = outputEffect;
		this.baseDuration = baseDuration;
	}

	@Override
	public RecipeSerializer<? extends RecipePotionEffect> getSerializer()
	{
		return BloodMagicRecipeSerializers.POTIONEFFECT.getRecipeSerializer();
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
				return false;
			}
		}

		return true;
	}

	@Override
	public ItemStack getOutput(ItemStack flaskStack, List<EffectHolder> flaskEffectList)
	{
		ItemStack copyStack = flaskStack.copy();

		flaskEffectList.add(new EffectHolder(outputEffect, baseDuration, 0, 1, 1));
		((ItemAlchemyFlask) copyStack.getItem()).setEffectHoldersOfFlask(copyStack, flaskEffectList);

		return copyStack;
	}

	@Override
	public int getPriority(List<EffectHolder> flaskEffectList)
	{
		return 1;
	}

	@Override
	public List<EffectHolder> getExampleEffectList()
	{
		List<EffectHolder> holderList = new ArrayList<>();
		return holderList;
	}
}
