package wayoftime.bloodmagic.common.registration.impl;

import net.neoforged.neoforge.registries.DeferredHolder;
import wayoftime.bloodmagic.common.item.BloodOrb;
import wayoftime.bloodmagic.common.registration.WrappedRegistryObject;

public class BloodOrbRegistryObject<ORB extends BloodOrb> extends WrappedRegistryObject<ORB>
{
	public BloodOrbRegistryObject(DeferredHolder<? super ORB, ORB> registryObject)
	{
		super(registryObject);
	}
}
