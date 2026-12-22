package wayoftime.bloodmagic.ritual;

import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import org.junit.jupiter.api.Test;

import java.util.HashSet;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class AreaDescriptorTest
{
	@Test
	void visitsEachPositionOnceAndEnds()
	{
		AreaDescriptor.Rectangle area = new AreaDescriptor.Rectangle(new BlockPos(-1, 0, -1), 3, 2, 3);
		Set<BlockPos> seen = new HashSet<>();
		int steps = 0;
		while (area.hasNext() && steps++ < 1000)
			assertTrue(seen.add(area.next()));
		assertEquals(18, seen.size());
		assertEquals(new HashSet<>(area.getContainedPositions(BlockPos.ZERO)), seen);
	}

	@Test
	void aCopyDoesNotShareItsBounds()
	{
		AreaDescriptor original = new AreaDescriptor.Rectangle(BlockPos.ZERO, 3);
		AreaDescriptor copy = original.copy();
		copy.modifyAreaByBlockPositions(BlockPos.ZERO, new BlockPos(9, 9, 9));
		assertEquals(27, original.getVolume());
		assertEquals(1000, copy.getVolume());
	}

	@Test
	void survivesSaving()
	{
		AreaDescriptor original = new AreaDescriptor.Rectangle(new BlockPos(-4, 1, 2), 5, 6, 7);
		CompoundTag tag = new CompoundTag();
		original.writeToNBT(tag);
		AreaDescriptor loaded = new AreaDescriptor.Rectangle(BlockPos.ZERO, 1);
		loaded.readFromNBT(tag);
		assertEquals(original.getAABB(BlockPos.ZERO), loaded.getAABB(BlockPos.ZERO));
	}
}
