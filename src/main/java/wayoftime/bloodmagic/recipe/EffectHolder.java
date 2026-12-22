package wayoftime.bloodmagic.recipe;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;

import net.minecraft.nbt.Tag;
import net.minecraft.core.Holder;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;

public class EffectHolder
{
	private final Holder<MobEffect> potion;
	private int baseDuration;
	private int amplifier;
	private double ampDurationMod;
	private double lengthDurationMod;

	public EffectHolder(Holder<MobEffect> potion, int baseDuration, int amplifier, double ampDurationMod, double lengthDurationMod)
	{
		this.potion = potion;
		this.baseDuration = baseDuration;
		this.amplifier = amplifier;
		this.ampDurationMod = ampDurationMod;
		this.lengthDurationMod = lengthDurationMod;
	}

	public MobEffectInstance getEffectInstance(boolean ambientIn, boolean showParticlesIn)
	{
		return getEffectInstance(1, ambientIn, showParticlesIn);
	}

	public MobEffectInstance getEffectInstance(double durationModifier, boolean ambientIn, boolean showParticlesIn)
	{
		return new MobEffectInstance(potion, (int) (baseDuration * ampDurationMod * lengthDurationMod * durationModifier), amplifier, ambientIn, showParticlesIn);
	}

	public Holder<MobEffect> getPotion()
	{
		return potion;
	}

	public int getAmplifier()
	{
		return amplifier;
	}

	public int getBaseDuration()
	{
		return baseDuration;
	}

	public double getAmpDurationMod()
	{
		return ampDurationMod;
	}

	public double getLengthDurationMod()
	{
		return lengthDurationMod;
	}

	public void setBaseDuration(int baseDuration)
	{
		this.baseDuration = baseDuration;
	}

	public void setAmplifier(int amplifier)
	{
		this.amplifier = amplifier;
	}

	public void setAmpDurationMod(double ampDurationMod)
	{
		this.ampDurationMod = ampDurationMod;
	}

	public void setLengthDurationMod(double lengthDurationMod)
	{
		this.lengthDurationMod = lengthDurationMod;
	}

	public CompoundTag write(CompoundTag nbt)
	{
		nbt.putString("Id", this.getPotion().getRegisteredName());
		this.writeInternal(nbt);
		return nbt;
	}

	private void writeInternal(CompoundTag nbt)
	{
		nbt.putByte("Amplifier", (byte) getAmplifier());
		nbt.putInt("Duration", getBaseDuration());
		nbt.putDouble("AmpDurationMod", getAmpDurationMod());
		nbt.putDouble("LengthDurationMod", getLengthDurationMod());
	}

	public static EffectHolder read(CompoundTag nbt)
	{
		Holder<MobEffect> effect = readEffect(nbt);
		return effect == null ? null : readInternal(effect, nbt);
	}

	private static EffectHolder readInternal(Holder<MobEffect> effect, CompoundTag nbt)
	{
		int amplifier = nbt.getByte("Amplifier");
		int baseDuration = nbt.getInt("Duration");
		double ampDurationMod = nbt.getDouble("AmpDurationMod");
		double lengthDurationMod = nbt.getDouble("LengthDurationMod");

		return new EffectHolder(effect, baseDuration, amplifier, ampDurationMod, lengthDurationMod);
	}

//	public final void write(PacketBuffer buffer)
//	{
//		buffer.writeInt(Effect.getId(getPotion()));
//		buffer.writeInt(getBaseDuration());
//		buffer.writeInt(getAmplifier());
//		buffer.writeDouble(getAmpDurationMod());
//		buffer.writeDouble(getLengthDurationMod());
//	}

	/** Older worlds saved the numeric id. It is only reliable for the vanilla effects, which came first and counted from one. */
	private static Holder<MobEffect> readEffect(CompoundTag nbt)
	{
		if (nbt.contains("Id", Tag.TAG_STRING))
		{
			ResourceLocation id = ResourceLocation.tryParse(nbt.getString("Id"));
			return id == null ? null : BuiltInRegistries.MOB_EFFECT.getHolder(id).orElse(null);
		}
		int id = nbt.getInt("Id");
		return id < 1 || id > 33 ? null : BuiltInRegistries.MOB_EFFECT.getHolder(id - 1).orElse(null);
	}
}
