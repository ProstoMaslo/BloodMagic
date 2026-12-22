package wayoftime.bloodmagic.will;

import net.minecraft.nbt.CompoundTag;
import org.junit.jupiter.api.Test;
import wayoftime.bloodmagic.api.compat.EnumDemonWillType;

import static org.junit.jupiter.api.Assertions.assertEquals;

class DemonWillHolderTest
{
	private final DemonWillHolder holder = new DemonWillHolder();

	@Test
	void whatIsDrainedWasThere()
	{
		holder.addWill(EnumDemonWillType.DEFAULT, 10);
		assertEquals(7, holder.drainWill(EnumDemonWillType.DEFAULT, 7), 1e-9);
		assertEquals(3, holder.drainWill(EnumDemonWillType.DEFAULT, 7), 1e-9);
		assertEquals(0, holder.drainWill(EnumDemonWillType.DEFAULT, 7), 1e-9);
	}

	@Test
	void addsOnlyWhatFits()
	{
		assertEquals(5, holder.addWill(EnumDemonWillType.STEADFAST, 5, 8), 1e-9);
		assertEquals(3, holder.addWill(EnumDemonWillType.STEADFAST, 5, 8), 1e-9);
		assertEquals(8, holder.getWill(EnumDemonWillType.STEADFAST), 1e-9);
	}

	@Test
	void survivesSaving()
	{
		holder.addWill(EnumDemonWillType.CORROSIVE, 12.5);
		CompoundTag tag = new CompoundTag();
		holder.writeToNBT(tag, "will");
		DemonWillHolder loaded = new DemonWillHolder();
		loaded.readFromNBT(tag, "will");
		assertEquals(12.5, loaded.getWill(EnumDemonWillType.CORROSIVE), 1e-9);
		assertEquals(0, loaded.getWill(EnumDemonWillType.DEFAULT), 1e-9);
	}
}
