package wayoftime.bloodmagic.common.registries;

import net.minecraft.core.registries.BuiltInRegistries;

import net.minecraft.world.item.crafting.SimpleCraftingRecipeSerializer;
import wayoftime.bloodmagic.BloodMagic;
import wayoftime.bloodmagic.common.recipe.serializer.ARCPotionRecipeSerializer;
import wayoftime.bloodmagic.common.recipe.serializer.ARCRecipeSerializer;
import wayoftime.bloodmagic.common.recipe.serializer.AlchemyArrayRecipeSerializer;
import wayoftime.bloodmagic.common.recipe.serializer.AlchemyTableRecipeSerializer;
import wayoftime.bloodmagic.common.recipe.serializer.BloodAltarRecipeSerializer;
import wayoftime.bloodmagic.common.recipe.serializer.FilterMergeAlchemyTableRecipeSerializer;
import wayoftime.bloodmagic.common.recipe.serializer.LivingDowngradeRecipeSerializer;
import wayoftime.bloodmagic.common.recipe.serializer.MeteorRecipeSerializer;
import wayoftime.bloodmagic.common.recipe.serializer.PotionCycleRecipeSerializer;
import wayoftime.bloodmagic.common.recipe.serializer.PotionEffectRecipeSerializer;
import wayoftime.bloodmagic.common.recipe.serializer.PotionFillRecipeSerializer;
import wayoftime.bloodmagic.common.recipe.serializer.PotionFlaskTransformRecipeSerializer;
import wayoftime.bloodmagic.common.recipe.serializer.PotionIncreaseLengthRecipeSerializer;
import wayoftime.bloodmagic.common.recipe.serializer.PotionIncreasePotencyRecipeSerializer;
import wayoftime.bloodmagic.common.recipe.serializer.PotionTransformRecipeSerializer;
import wayoftime.bloodmagic.common.recipe.serializer.TartaricForgeRecipeSerializer;
import wayoftime.bloodmagic.common.registration.impl.IRecipeSerializerDeferredRegister;
import wayoftime.bloodmagic.common.registration.impl.IRecipeSerializerRegistryObject;
import wayoftime.bloodmagic.recipe.*;
import wayoftime.bloodmagic.recipe.flask.RecipePotionCycle;
import wayoftime.bloodmagic.recipe.flask.RecipePotionEffect;
import wayoftime.bloodmagic.recipe.flask.RecipePotionFill;
import wayoftime.bloodmagic.recipe.flask.RecipePotionFlaskTransform;
import wayoftime.bloodmagic.recipe.flask.RecipePotionIncreaseLength;
import wayoftime.bloodmagic.recipe.flask.RecipePotionIncreasePotency;
import wayoftime.bloodmagic.recipe.flask.RecipePotionTransform;

public class BloodMagicRecipeSerializers
{
	private BloodMagicRecipeSerializers()
	{

	}

	public static final IRecipeSerializerDeferredRegister RECIPE_SERIALIZERS = new IRecipeSerializerDeferredRegister(BloodMagic.MODID);

	public static final IRecipeSerializerDeferredHolder<?, RecipeBloodAltar> ALTAR = RECIPE_SERIALIZERS.register("altar", () -> new BloodAltarRecipeSerializer<>(RecipeBloodAltar::new));
	public static final IRecipeSerializerDeferredHolder<?, RecipeAlchemyArray> ARRAY = RECIPE_SERIALIZERS.register("array", () -> new AlchemyArrayRecipeSerializer<>(RecipeAlchemyArray::new));
	public static final IRecipeSerializerDeferredHolder<?, RecipeTartaricForge> TARTARIC = RECIPE_SERIALIZERS.register("soulforge", () -> new TartaricForgeRecipeSerializer<>(RecipeTartaricForge::new));
	public static final IRecipeSerializerDeferredHolder<?, RecipeARC> ARC = RECIPE_SERIALIZERS.register("arc", () -> new ARCRecipeSerializer<>(RecipeARC::new));
	public static final IRecipeSerializerDeferredHolder<?, RecipeARCPotion> ARC_POTION = RECIPE_SERIALIZERS.register("arc_potion", () -> new ARCPotionRecipeSerializer<>(RecipeARCPotion::new));
	public static final IRecipeSerializerDeferredHolder<?, RecipeAlchemyTable> ALCHEMYTABLE = RECIPE_SERIALIZERS.register("alchemytable", () -> new AlchemyTableRecipeSerializer<>(RecipeAlchemyTable::new));
	public static final IRecipeSerializerDeferredHolder<?, RecipeFilterMergeAlchemyTable> FILTERALCHEMYTABLE = RECIPE_SERIALIZERS.register("filteralchemytable", () -> new FilterMergeAlchemyTableRecipeSerializer<>(RecipeFilterMergeAlchemyTable::new));
	public static final IRecipeSerializerDeferredHolder<?, RecipeLivingDowngrade> LIVINGDOWNGRADE = RECIPE_SERIALIZERS.register("livingdowngrade", () -> new LivingDowngradeRecipeSerializer<>(RecipeLivingDowngrade::new));

	public static final IRecipeSerializerDeferredHolder<?, RecipePotionEffect> POTIONEFFECT = RECIPE_SERIALIZERS.register("flask_potioneffect", () -> new PotionEffectRecipeSerializer<>(RecipePotionEffect::new));
	public static final IRecipeSerializerDeferredHolder<?, RecipePotionIncreasePotency> POTIONPOTENCY = RECIPE_SERIALIZERS.register("flask_potionpotency", () -> new PotionIncreasePotencyRecipeSerializer<>(RecipePotionIncreasePotency::new));
	public static final IRecipeSerializerDeferredHolder<?, RecipePotionIncreaseLength> POTIONLENGTH = RECIPE_SERIALIZERS.register("flask_potionlength", () -> new PotionIncreaseLengthRecipeSerializer<>(RecipePotionIncreaseLength::new));
	public static final IRecipeSerializerDeferredHolder<?, RecipePotionTransform> POTIONTRANSFORM = RECIPE_SERIALIZERS.register("flask_potiontransform", () -> new PotionTransformRecipeSerializer<>(RecipePotionTransform::new));
	public static final IRecipeSerializerDeferredHolder<?, RecipePotionFill> POTIONFILL = RECIPE_SERIALIZERS.register("flask_potionfill", () -> new PotionFillRecipeSerializer<>(RecipePotionFill::new));
	public static final IRecipeSerializerDeferredHolder<?, RecipePotionFlaskTransform> POTIONFLASKTRANSFORM = RECIPE_SERIALIZERS.register("flask_potionflasktransform", () -> new PotionFlaskTransformRecipeSerializer<>(RecipePotionFlaskTransform::new));
	public static final IRecipeSerializerDeferredHolder<?, RecipePotionCycle> POTIONCYCLE = RECIPE_SERIALIZERS.register("flask_potioncycle", () -> new PotionCycleRecipeSerializer<>(RecipePotionCycle::new));

	public static final IRecipeSerializerDeferredHolder<?, RecipeMeteor> METEOR = RECIPE_SERIALIZERS.register("meteor", () -> new MeteorRecipeSerializer<>(RecipeMeteor::new));

	public static final IRecipeSerializerDeferredHolder<?, RecipeFilterCopy> FILTER_COPY = RECIPE_SERIALIZERS.register("filter_copy", () -> new SimpleCraftingRecipeSerializer<>(RecipeFilterCopy::new));

    public static final IRecipeSerializerDeferredHolder<?, RecipeAnointmentApply> ANOINTMENT_APPLY = RECIPE_SERIALIZERS.register("anointment_apply", RecipeAnointmentApply.Serializer::new);

    public static final IRecipeSerializerDeferredHolder<?, RecipeTomeCombine> TOME_COMBINE = RECIPE_SERIALIZERS.register("tome_combine", () -> new SimpleCraftingRecipeSerializer<>(RecipeTomeCombine::new));

//	public static final DeferredRegister<IRecipeSerializer<?>> RECIPE_SERIALIZERS = DeferredRegister.create(BuiltInRegistries.RECIPE_SERIALIZERS, BloodMagic.MODID);

//	public static final DeferredObject<RecipeBloodAltar> REC = RECIPE_SERIALIZERS.register("test", () -> new BloodAltarRecipeSerializer<>(IRecipeBloodAltar::new));
//	public static final IRecipeSerializerDeferredRegister RECIPE_SERIALIZERS = new IRecipeSerializerDeferredRegister(BloodMagic.MODID);
}
