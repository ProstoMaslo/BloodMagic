package wayoftime.bloodmagic.structures;

import net.minecraft.resources.ResourceLocation;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

class DungeonRoomLoaderTest
{
	@Test
	void readsWeightAndRoom()
	{
		var entry = DungeonRoomLoader.parseRoomEntryString("3;bloodmagic:mines/pit");
		assertEquals(ResourceLocation.fromNamespaceAndPath("bloodmagic", "mines/pit"), entry.getLeft());
		assertEquals(3, entry.getRight());
	}

	/** A pool with a weight of nothing would make the random pick fail in the middle of building a dungeon. */
	@ParameterizedTest
	@ValueSource(strings = { "", ";", "bloodmagic:mines/pit", "x;bloodmagic:mines/pit", "0;bloodmagic:mines/pit", "-1;bloodmagic:mines/pit", "1;Not A Room", "1;a;b" })
	void refusesAnythingElse(String entry)
	{
		assertNull(DungeonRoomLoader.parseRoomEntryString(entry));
	}
}
