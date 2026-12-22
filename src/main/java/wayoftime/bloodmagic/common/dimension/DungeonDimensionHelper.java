package wayoftime.bloodmagic.common.dimension;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.Level;
import net.minecraft.server.level.ServerLevel;
import wayoftime.bloodmagic.BloodMagic;

public class DungeonDimensionHelper
{
	public static ServerLevel getDungeonWorld(Level world)
	{
		ResourceKey<Level> key = ResourceKey.create(Registries.DIMENSION, BloodMagic.rl("dungeon"));
		return world.getServer().getLevel(key);
	}
}
