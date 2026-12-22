package wayoftime.bloodmagic.client;

import wayoftime.bloodmagic.util.ClientAccess;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.common.NeoForge;
import wayoftime.bloodmagic.BloodMagic;
import wayoftime.bloodmagic.client.hud.ElementRegistry;
import wayoftime.bloodmagic.client.hud.Elements;
import wayoftime.bloodmagic.client.key.BloodMagicKeyHandler;
import wayoftime.bloodmagic.client.key.KeyBindingBloodMagic;
import wayoftime.bloodmagic.network.BloodMagicPacketHandler;
import wayoftime.bloodmagic.util.helper.RegistryHelper;

/**
 * Everything only a client does starts here. No common class refers to the client
 * package, so the server jar can leave the package out.
 */
@Mod(value = BloodMagic.MODID, dist = Dist.CLIENT)
public class BloodMagicClient
{
	public BloodMagicClient(IEventBus modBus)
	{
		BloodMagicPacketHandler.setClientHandler(new ClientPayloads());
		ClientAccess.set(new ClientAccessImpl());
		RegistryHelper.setClientLookup(() -> {
			ClientLevel level = Minecraft.getInstance().level;
			return level == null ? null : level.registryAccess();
		});

		modBus.addListener(this::setup);
		modBus.addListener(KeyBindingBloodMagic::registerKeys);
		modBus.addListener(ClientEvents::registerLayerDefinition);
		modBus.addListener(ClientEvents::registerModels);
		modBus.addListener(ClientEvents::registerContainerScreens);
		modBus.addListener(ClientEvents::colorHandlerEvent);
		modBus.addListener(ClientEvents::blockColorHandlerEvent);
		modBus.addListener(ClientEvents::initRenderLayer);
		modBus.addListener(ClientEvents::loadModels);
		modBus.addListener(ClientEvents::registerExtensions);
		modBus.addListener(ElementRegistry::registerLayer);
		modBus.addListener(ElementRegistry::onConfigLoad);

		NeoForge.EVENT_BUS.addListener(ClientEvents::onMouseEvent);
		NeoForge.EVENT_BUS.addListener(ClientEvents::appendTooltip);
		NeoForge.EVENT_BUS.addListener(ClientEvents::onLeftClickAir);
		NeoForge.EVENT_BUS.addListener(ClientEvents::onLeftClickBlock);
		NeoForge.EVENT_BUS.addListener(ClientHandler::render);
	}

	private void setup(FMLClientSetupEvent event)
	{
		ClientEvents.initClientEvents(event);
		Elements.registerElements();
		ElementRegistry.readConfig();
		new BloodMagicKeyHandler();
	}
}
