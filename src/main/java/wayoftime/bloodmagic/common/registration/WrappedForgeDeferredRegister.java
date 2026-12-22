package wayoftime.bloodmagic.common.registration;

import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;
import net.neoforged.bus.api.IEventBus;

/**
 * A deferred register for a registry this mod owns, which it therefore also creates.
 */
public class WrappedForgeDeferredRegister<T> extends WrappedDeferredRegister<T>
{
	protected WrappedForgeDeferredRegister(String modid, ResourceKey<? extends Registry<T>> registryName)
	{
		super(modid, registryName);
	}

	public void createAndRegister(IEventBus bus)
	{
		internal.makeRegistry(builder -> {});
		register(bus);
	}
}
