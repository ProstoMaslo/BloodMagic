package wayoftime.bloodmagic.recipe.flask;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import wayoftime.bloodmagic.util.Constants;
import net.minecraft.util.ExtraCodecs;
import wayoftime.bloodmagic.recipe.RecipeCodecs;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import wayoftime.bloodmagic.common.item.potion.ItemAlchemyFlask;
import wayoftime.bloodmagic.common.recipe.BloodMagicRecipeType;
import wayoftime.bloodmagic.common.registries.BloodMagicRecipeSerializers;
import wayoftime.bloodmagic.recipe.EffectHolder;

public class RecipePotionCycle extends RecipePotionFlaskBase
{
	public static final MapCodec<RecipePotionCycle> CODEC = RecordCodecBuilder.mapCodec(i -> i.group(
			RecipeCodecs.inputs(MAX_INPUTS).forGetter(RecipePotionFlaskBase::getInput),
			ExtraCodecs.NON_NEGATIVE_INT.fieldOf(Constants.JSON.COUNT).forGetter(r -> r.numCycles),
			RecipeCodecs.SYPHON.forGetter(RecipePotionFlaskBase::getSyphon),
			RecipeCodecs.TICKS.forGetter(RecipePotionFlaskBase::getTicks),
			RecipeCodecs.TIER.forGetter(RecipePotionFlaskBase::getMinimumTier)).apply(i, RecipePotionCycle::new));

	public int numCycles;

	public RecipePotionCycle(List<Ingredient> input, int numCycles, int syphon, int ticks, int minimumTier)
	{
		super(input, syphon, ticks, minimumTier);
		this.numCycles = numCycles;
	}

	@Override
	public RecipeSerializer<? extends RecipePotionCycle> getSerializer()
	{
		return BloodMagicRecipeSerializers.POTIONCYCLE.getRecipeSerializer();
	}

	@Override
	public RecipeType<RecipePotionFlaskBase> getType()
	{
		return BloodMagicRecipeType.POTIONFLASK.get();
	}

	@Override
	public boolean canModifyFlask(ItemStack flaskStack, List<EffectHolder> flaskEffectList)
	{
		return flaskEffectList.size() >= 2;
	}

	@Override
	public ItemStack getOutput(ItemStack flaskStack, List<EffectHolder> flaskEffectList)
	{
		ItemStack copyStack = flaskStack.copy();

		List<EffectHolder> flaskEffectCopyList = new ArrayList<>(flaskEffectList);

		for (int i = 0; i < numCycles; i++)
		{
			EffectHolder holder = flaskEffectCopyList.remove(0);
			flaskEffectCopyList.add(holder);
		}

		((ItemAlchemyFlask) copyStack.getItem()).setEffectHoldersOfFlask(copyStack, flaskEffectCopyList);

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

		holderList.add(new EffectHolder(MobEffects.MOVEMENT_SPEED, 3600, 0, 1, 1));
		holderList.add(new EffectHolder(MobEffects.FIRE_RESISTANCE, 3600, 0, 1, 1));
		holderList.add(new EffectHolder(MobEffects.DIG_SPEED, 3600, 0, 1, 1));

		return holderList;
	}
}
