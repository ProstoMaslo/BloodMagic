package wayoftime.bloodmagic.common.registries;

import net.neoforged.neoforge.common.crafting.IngredientType;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;
import wayoftime.bloodmagic.BloodMagic;
import wayoftime.bloodmagic.core.recipe.IngredientBloodOrb;

public class BloodMagicIngredientTypes
{
	public static final DeferredRegister<IngredientType<?>> INGREDIENT_TYPES = DeferredRegister.create(NeoForgeRegistries.Keys.INGREDIENT_TYPES, BloodMagic.MODID);

	public static final DeferredHolder<IngredientType<?>, IngredientType<IngredientBloodOrb>> BLOOD_ORB = INGREDIENT_TYPES.register("bloodorb", () -> new IngredientType<>(IngredientBloodOrb.CODEC, IngredientBloodOrb.STREAM_CODEC));
}
