package wayoftime.bloodmagic.ritual.types;

import wayoftime.bloodmagic.BloodMagic;
import wayoftime.bloodmagic.ritual.EnumRuneType;
import wayoftime.bloodmagic.ritual.Ritual;
import wayoftime.bloodmagic.ritual.RitualComponent;
import wayoftime.bloodmagic.ritual.RitualRegister;

import java.util.function.Consumer;

@RitualRegister("simple_dungeon")
public class RitualSimpleDungeon extends RitualDungeon
{
	public RitualSimpleDungeon()
	{
		super("ritualSimpleDungeon", 80000, "ritual." + BloodMagic.MODID + ".simpleDungeonRitual", "room_pools/entrances/mini_dungeon_entrances", 2);
	}

	@Override
	public void gatherComponents(Consumer<RitualComponent> components)
	{
		addParallelRunes(components, 1, 4, EnumRuneType.AIR);
		addParallelRunes(components, 2, 4, EnumRuneType.EARTH);
		addCornerRunes(components, 1, 0, EnumRuneType.EARTH);
		addParallelRunes(components, 2, 0, EnumRuneType.EARTH);
		addCornerRunes(components, 2, 0, EnumRuneType.FIRE);
		for (int i = -1; i <= 1; i++)
		{
			addRune(components, i, 0, 3, EnumRuneType.WATER);
			addRune(components, i, 0, -3, EnumRuneType.WATER);
			addRune(components, 3, 0, i, EnumRuneType.FIRE);
			addRune(components, -3, 0, i, EnumRuneType.FIRE);
		}

		for (int j = 1; j <= 4; j++)
		{
			addRune(components, 0, j, 0, EnumRuneType.EARTH);
		}
	}

	@Override
	public Ritual getNewCopy()
	{
		return new RitualSimpleDungeon();
	}
}
