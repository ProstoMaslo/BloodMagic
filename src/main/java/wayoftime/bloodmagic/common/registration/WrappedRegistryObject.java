package wayoftime.bloodmagic.common.registration;

import java.util.function.Supplier;

import javax.annotation.Nonnull;
import javax.annotation.ParametersAreNonnullByDefault;

import net.neoforged.neoforge.registries.DeferredHolder;

//Copied from Mekanism
@ParametersAreNonnullByDefault
public class WrappedRegistryObject<T> implements Supplier<T>, INamedEntry
{
	protected DeferredHolder<? super T, T> registryObject;

	protected WrappedRegistryObject(DeferredHolder<? super T, T> registryObject)
	{
		this.registryObject = registryObject;
	}

	@Nonnull
	@Override
	public T get()
	{
		return registryObject.get();
	}

	@Override
	public String getInternalRegistryName()
	{
		return registryObject.getId().getPath();
	}
}