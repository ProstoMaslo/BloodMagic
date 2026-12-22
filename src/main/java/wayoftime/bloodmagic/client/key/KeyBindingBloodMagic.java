package wayoftime.bloodmagic.client.key;


import net.minecraft.client.KeyMapping;
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;
import wayoftime.bloodmagic.BloodMagic;

public class KeyBindingBloodMagic
{
	public static void registerKeys(RegisterKeyMappingsEvent event) {
		event.register(KeyBindings.OPEN_HOLDING.getKey());
		event.register(KeyBindings.CYCLE_HOLDING_POS.getKey());
		event.register(KeyBindings.CYCLE_HOLDING_NEG.getKey());
		// registering
	}
}
