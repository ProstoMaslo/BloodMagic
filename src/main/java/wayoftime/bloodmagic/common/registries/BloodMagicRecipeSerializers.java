package wayoftime.bloodmagic.common.registries;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.registries.BuiltInRegistries;

import net.minecraft.world.item.crafting.SimpleCraftingRecipeSerializer;
import wayoftime.bloodmagic.BloodMagic;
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

	public static final IRecipeSerializerRegistryObject<RecipeBloodAltar> ALTAR = RECIPE_SERIALIZERS.register("altar", () -> new CodecRecipeSerializer<>(RecipeBloodAltar.CODEC));
	public static final IRecipeSerializerRegistryObject<RecipeAlchemyArray> ARRAY = RECIPE_SERIALIZERS.register("array", () -> new CodecRecipeSerializer<>(RecipeAlchemyArray.CODEC));
	public static final IRecipeSerializerRegistryObject<RecipeTartaricForge> TARTARIC = RECIPE_SERIALIZERS.register("soulforge", () -> new CodecRecipeSerializer<>(RecipeTartaricForge.CODEC));
	public static final IRecipeSerializerRegistryObject<RecipeARC> ARC = RECIPE_SERIALIZERS.register("arc", () -> new CodecRecipeSerializer<>(RecipeARC.CODEC));
	public static final IRecipeSerializerRegistryObject<RecipeARCPotion> ARC_POTION = RECIPE_SERIALIZERS.register("arc_potion", () -> new CodecRecipeSerializer<>(RecipeARCPotion.POTION_CODEC));
	public static final IRecipeSerializerRegistryObject<RecipeAlchemyTable> ALCHEMYTABLE = RECIPE_SERIALIZERS.register("alchemytable", () -> new CodecRecipeSerializer<>(RecipeAlchemyTable.CODEC));
	public static final IRecipeSerializerRegistryObject<RecipeFilterMergeAlchemyTable> FILTERALCHEMYTABLE = RECIPE_SERIALIZERS.register("filteralchemytable", () -> new CodecRecipeSerializer<>(RecipeFilterMergeAlchemyTable.FILTER_CODEC));
	public static final IRecipeSerializerRegistryObject<RecipeLivingDowngrade> LIVINGDOWNGRADE = RECIPE_SERIALIZERS.register("livingdowngrade", () -> new CodecRecipeSerializer<>(RecipeLivingDowngrade.CODEC));

	public static final IRecipeSerializerRegistryObject<RecipePotionEffect> POTIONEFFECT = RECIPE_SERIALIZERS.register("flask_potioneffect", () -> new CodecRecipeSerializer<>(RecipePotionEffect.CODEC));
	public static final IRecipeSerializerRegistryObject<RecipePotionIncreasePotency> POTIONPOTENCY = RECIPE_SERIALIZERS.register("flask_potionpotency", () -> new CodecRecipeSerializer<>(RecipePotionIncreasePotency.CODEC));
	public static final IRecipeSerializerRegistryObject<RecipePotionIncreaseLength> POTIONLENGTH = RECIPE_SERIALIZERS.register("flask_potionlength", () -> new CodecRecipeSerializer<>(RecipePotionIncreaseLength.CODEC));
	public static final IRecipeSerializerRegistryObject<RecipePotionTransform> POTIONTRANSFORM = RECIPE_SERIALIZERS.register("flask_potiontransform", () -> new CodecRecipeSerializer<>(RecipePotionTransform.CODEC));
	public static final IRecipeSerializerRegistryObject<RecipePotionFill> POTIONFILL = RECIPE_SERIALIZERS.register("flask_potionfill", () -> new CodecRecipeSerializer<>(RecipePotionFill.CODEC));
	public static final IRecipeSerializerRegistryObject<RecipePotionFlaskTransform> POTIONFLASKTRANSFORM = RECIPE_SERIALIZERS.register("flask_potionflasktransform", () -> new CodecRecipeSerializer<>(RecipePotionFlaskTransform.CODEC));
	public static final IRecipeSerializerRegistryObject<RecipePotionCycle> POTIONCYCLE = RECIPE_SERIALIZERS.register("flask_potioncycle", () -> new CodecRecipeSerializer<>(RecipePotionCycle.CODEC));

	public static final IRecipeSerializerRegistryObject<RecipeMeteor> METEOR = RECIPE_SERIALIZERS.register("meteor", () -> new CodecRecipeSerializer<>(RecipeMeteor.CODEC));

	public static final IRecipeSerializerRegistryObject<RecipeFilterCopy> FILTER_COPY = RECIPE_SERIALIZERS.register("filter_copy", () -> new SimpleCraftingRecipeSerializer<>(RecipeFilterCopy::new));

    public static final IRecipeSerializerRegistryObject<RecipeAnointmentApply> ANOINTMENT_APPLY = RECIPE_SERIALIZERS.register("anointment_apply", () -> new CodecRecipeSerializer<>(MapCodec.unit(RecipeAnointmentApply::new)));

    public static final IRecipeSerializerRegistryObject<RecipeTomeCombine> TOME_COMBINE = RECIPE_SERIALIZERS.register("tome_combine", () -> new SimpleCraftingRecipeSerializer<>(RecipeTomeCombine::new));

//	public static final DeferredRegister<IRecipeSerializer<?>> RECIPE_SERIALIZERS = DeferredRegister.create(BuiltInRegistries.RECIPE_SERIALIZERS, BloodMagic.MODID);

//	public static final DeferredObject<RecipeBloodAltar> REC = RECIPE_SERIALIZERS.register("test", () -> new BloodAltarRecipeSerializer<>(IRecipeBloodAltar::new));
//	public static final IRecipeSerializerDeferredRegister RECIPE_SERIALIZERS = new IRecipeSerializerDeferredRegister(BloodMagic.MODID);
}
