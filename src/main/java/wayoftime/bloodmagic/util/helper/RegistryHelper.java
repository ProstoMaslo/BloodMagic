package wayoftime.bloodmagic.util.helper;

import net.minecraft.core.HolderLookup;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.MinecraftServer;
import net.neoforged.neoforge.server.ServerLifecycleHooks;

import java.util.function.Supplier;

/**
 * The registries to read and write items with, for the places that are handed only
 * an item stack.
 */
public final class RegistryHelper
{
	private static final RegistryAccess BUILT_IN = RegistryAccess.fromRegistryOfRegistries(BuiltInRegistries.REGISTRY);

	private static Supplier<HolderLookup.Provider> clientLookup = () -> null;

	private RegistryHelper()
	{
	}

	public static void setClientLookup(Supplier<HolderLookup.Provider> lookup)
	{
		clientLookup = lookup;
	}

	public static HolderLookup.Provider lookup()
	{
		MinecraftServer server = ServerLifecycleHooks.getCurrentServer();
		if (server != null)
			return server.registryAccess();

		HolderLookup.Provider client = clientLookup.get();
		return client != null ? client : BUILT_IN;
	}
}
