package wayoftime.bloodmagic.common.registries;

import net.minecraft.sounds.SoundEvent;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.minecraft.core.registries.BuiltInRegistries;
import net.neoforged.neoforge.registries.DeferredHolder;
import wayoftime.bloodmagic.BloodMagic;

public class SoundRegistry
{

	public static final DeferredRegister<SoundEvent> SOUNDS = DeferredRegister.create(BuiltInRegistries.SOUND_EVENT, BloodMagic.MODID);
	public static final DeferredHolder<SoundEvent, SoundEvent> BLEEDING_EDGE_MUSIC = SOUNDS.register("bleedingedge" , ()-> addSoundsToRegistry("bleedingedge"));

	private static SoundEvent addSoundsToRegistry(String soundId)
	{
		return SoundEvent.createVariableRangeEvent(BloodMagic.rl(soundId));
	}
}
