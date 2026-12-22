package wayoftime.bloodmagic.common.registration.impl;

import net.minecraft.core.registries.Registries;

import java.util.function.Supplier;

import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.core.registries.BuiltInRegistries;
import wayoftime.bloodmagic.common.registration.WrappedDeferredRegister;

public class IRecipeSerializerDeferredRegister extends WrappedDeferredRegister<RecipeSerializer<?>>
{

	public IRecipeSerializerDeferredRegister(String modid)
	{
		super(modid, Registries.RECIPE_SERIALIZER);
	}

	public <RECIPE extends Recipe<?>> IRecipeSerializerRegistryObject<RECIPE> register(String name, Supplier<RecipeSerializer<RECIPE>> sup)
	{
		return register(name, sup, IRecipeSerializerRegistryObject::new);
	}
}
