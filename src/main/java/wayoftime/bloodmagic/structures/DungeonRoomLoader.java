package wayoftime.bloodmagic.structures;

import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.Reader;
import java.lang.reflect.Type;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

import org.apache.commons.lang3.tuple.Pair;

import com.google.common.reflect.TypeToken;

import net.minecraft.resources.ResourceLocation;
import wayoftime.bloodmagic.gson.Serializers;
import wayoftime.bloodmagic.util.BMLog;

/**
 * Reads the dungeon rooms and room pools from the mod's own jar. The server needs them, so they live under data/.
 */
public class DungeonRoomLoader
{
	private static final Type POOL = new TypeToken<List<String>>()
	{
	}.getType();

	public static void loadRoomPools()
	{
		for (ResourceLocation id : DungeonRoomRegistry.unloadedDungeonRoomPools)
		{
			List<String> entries = read(id, POOL);
			if (entries == null)
				continue;

			List<Pair<ResourceLocation, Integer>> pool = new ArrayList<>();
			for (String entry : entries)
			{
				Pair<ResourceLocation, Integer> room = parseRoomEntryString(entry);
				if (room != null)
					pool.add(room);
				else
					BMLog.DEFAULT.error("Bad entry \"{}\" in room pool {}", entry, id);
			}
			DungeonRoomRegistry.registerDungeomRoomPool(id, pool);
		}
	}

	public static void loadDungeons()
	{
		for (ResourceLocation id : DungeonRoomRegistry.unloadedDungeonRooms)
		{
			DungeonRoom room = read(id, DungeonRoom.class);
			if (room != null)
				DungeonRoomRegistry.registerDungeonRoom(id, room, Math.max(1, room.dungeonWeight));
		}
	}

	/** "weight;room id", or null when it is anything else. */
	public static Pair<ResourceLocation, Integer> parseRoomEntryString(String entry)
	{
		String[] parts = entry.split(";");
		if (parts.length != 2)
			return null;
		ResourceLocation room = ResourceLocation.tryParse(parts[1]);
		try
		{
			int weight = Integer.parseInt(parts[0]);
			return room == null || weight <= 0 ? null : Pair.of(room, weight);
		} catch (NumberFormatException e)
		{
			return null;
		}
	}

	/** One broken file costs that room only, not every room after it. */
	private static <T> T read(ResourceLocation id, Type type)
	{
		String path = "/data/" + id.getNamespace() + "/schematics/" + id.getPath() + ".json";
		try (InputStream in = DungeonRoomLoader.class.getResourceAsStream(path))
		{
			if (in == null)
				throw new IOException("no such file");
			try (Reader reader = new InputStreamReader(in, StandardCharsets.UTF_8))
			{
				return Serializers.GSON.fromJson(reader, type);
			}
		} catch (IOException | RuntimeException e)
		{
			BMLog.DEFAULT.error("Could not read dungeon file {}: {}", path, e.toString());
			return null;
		}
	}
}
