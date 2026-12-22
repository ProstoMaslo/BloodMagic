package wayoftime.bloodmagic.common.registration.impl;

import net.minecraft.core.registries.Registries;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.core.registries.BuiltInRegistries;
import wayoftime.bloodmagic.common.registration.WrappedDeferredRegister;

public class EntityTypeDeferredRegister extends WrappedDeferredRegister<EntityType<?>>
{
	public EntityTypeDeferredRegister(String modid)
	{
		super(modid, Registries.ENTITY_TYPE);
	}

	public <ENTITY extends Entity> EntityTypeRegistryObject<ENTITY> register(String name, EntityType.Builder<ENTITY> builder)
	{
		return register(name, () -> builder.build(name), EntityTypeRegistryObject::new);
	}
}