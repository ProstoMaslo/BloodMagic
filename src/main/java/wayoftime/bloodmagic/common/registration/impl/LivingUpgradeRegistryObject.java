package wayoftime.bloodmagic.common.registration.impl;

import net.neoforged.neoforge.registries.DeferredHolder;
import wayoftime.bloodmagic.common.registration.WrappedRegistryObject;
import wayoftime.bloodmagic.core.living.LivingUpgrade;

public class LivingUpgradeRegistryObject<UP extends LivingUpgrade> extends WrappedRegistryObject<UP>
{
	public LivingUpgradeRegistryObject(DeferredHolder<? super UP, UP> registryObject)
	{
		super(registryObject);
	}
}
