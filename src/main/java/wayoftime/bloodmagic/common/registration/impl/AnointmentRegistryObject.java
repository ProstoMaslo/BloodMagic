package wayoftime.bloodmagic.common.registration.impl;

import net.neoforged.neoforge.registries.DeferredHolder;
import wayoftime.bloodmagic.anointment.Anointment;
import wayoftime.bloodmagic.common.registration.WrappedRegistryObject;

public class AnointmentRegistryObject<AN extends Anointment> extends WrappedRegistryObject<AN>
{
	public AnointmentRegistryObject(DeferredHolder<? super AN, AN> registryObject)
	{
		super(registryObject);
	}
}
