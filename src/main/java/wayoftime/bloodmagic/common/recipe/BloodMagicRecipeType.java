package wayoftime.bloodmagic.common.recipe;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.crafting.RecipeType;
import wayoftime.bloodmagic.BloodMagic;
import wayoftime.bloodmagic.common.registration.impl.RecipeTypeDeferredRegister;
import wayoftime.bloodmagic.common.registration.impl.RecipeTypeRegistryObject;
import wayoftime.bloodmagic.recipe.BloodMagicRecipe;
import wayoftime.bloodmagic.recipe.RecipeARC;
import wayoftime.bloodmagic.recipe.RecipeAlchemyArray;
import wayoftime.bloodmagic.recipe.RecipeAlchemyTable;
import wayoftime.bloodmagic.recipe.RecipeBloodAltar;
import wayoftime.bloodmagic.recipe.RecipeLivingDowngrade;
import wayoftime.bloodmagic.recipe.RecipeMeteor;
import wayoftime.bloodmagic.recipe.RecipeTartaricForge;
import wayoftime.bloodmagic.recipe.flask.RecipePotionFlaskBase;

public class BloodMagicRecipeType<RECIPE extends BloodMagicRecipe> implements RecipeType<RECIPE>
{
	public static final RecipeTypeDeferredRegister RECIPE_TYPES = new RecipeTypeDeferredRegister(BloodMagic.MODID);

	public static final RecipeTypeDeferredHolder<?, RecipeBloodAltar> ALTAR = register("altar");
	public static final RecipeTypeDeferredHolder<?, RecipeAlchemyArray> ARRAY = register("array");
	public static final RecipeTypeDeferredHolder<?, RecipeTartaricForge> TARTARICFORGE = register("soulforge");
	public static final RecipeTypeDeferredHolder<?, RecipeARC> ARC = register("arc");
	public static final RecipeTypeDeferredHolder<?, RecipeAlchemyTable> ALCHEMYTABLE = register("alchemytable");
	public static final RecipeTypeDeferredHolder<?, RecipeLivingDowngrade> LIVINGDOWNGRADE = register("livingdowngrade");
	public static final RecipeTypeDeferredHolder<?, RecipePotionFlaskBase> POTIONFLASK = register("potionflask");
	public static final RecipeTypeDeferredHolder<?, RecipeMeteor> METEOR = register("meteor");

//	public static final RecipeType<RecipeBloodAltar> ALTAR = RecipeType.register(BloodMagic.MODID + ":altar");
//	public static final RecipeType<RecipeAlchemyArray> ARRAY = RecipeType.register(BloodMagic.MODID + ":array");
//	public static final RecipeType<RecipeTartaricForge> TARTARICFORGE = RecipeType.register(BloodMagic.MODID + ":soulforge");
//	public static final RecipeType<RecipeARC> ARC = RecipeType.register(BloodMagic.MODID + ":arc");
//	public static final RecipeType<RecipeAlchemyTable> ALCHEMYTABLE = RecipeType.register(BloodMagic.MODID + ":alchemytable");
//	public static final RecipeType<RecipeLivingDowngrade> LIVINGDOWNGRADE = RecipeType.register(BloodMagic.MODID + ":livingdowngrade");
//	public static final RecipeType<RecipePotionFlaskBase> POTIONFLASK = RecipeType.register(BloodMagic.MODID + ":potionflask");
//	public static final RecipeType<RecipeMeteor> METEOR = RecipeType.register(BloodMagic.MODID + ":meteor");

	private static <RECIPE extends BloodMagicRecipe> RecipeTypeDeferredHolder<?, RECIPE> register(String name)
	{
		return RECIPE_TYPES.register(name, () -> new BloodMagicRecipeType<RECIPE>(name));
	}

	private final ResourceLocation registryName;

	private BloodMagicRecipeType(String name)
	{
		this.registryName = BloodMagic.rl(name);
	}
}
