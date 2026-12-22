package wayoftime.bloodmagic.core.data;

import net.minecraft.nbt.CompoundTag;
import org.junit.jupiter.api.Test;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class SoulNetworkTest
{
	private final SoulNetwork network = SoulNetwork.newEmpty(new UUID(3, 4)).setParent(new BMWorldSavedData());

	@Test
	void neverFillsAboveTheMaximum()
	{
		assertEquals(800, network.add(new SoulTicket(800), 1000));
		assertEquals(200, network.add(new SoulTicket(800), 1000));
		assertEquals(0, network.add(new SoulTicket(800), 1000));
		assertEquals(1000, network.getCurrentEssence());
	}

	@Test
	void paysInFullOrNotAtAll()
	{
		network.setCurrentEssence(100);
		assertEquals(0, network.syphon(new SoulTicket(101)));
		assertEquals(100, network.getCurrentEssence());
		assertEquals(100, network.syphon(new SoulTicket(100)));
		assertEquals(0, network.getCurrentEssence());
	}

	@Test
	void survivesSaving()
	{
		network.setCurrentEssence(12345).setOrbTier(3);
		CompoundTag saved = network.serializeNBT();
		SoulNetwork loaded = SoulNetwork.fromNBT(saved);
		assertEquals(12345, loaded.getCurrentEssence());
		assertEquals(3, loaded.getOrbTier());
		assertEquals(network.getPlayerId(), loaded.getPlayerId());
	}
}
