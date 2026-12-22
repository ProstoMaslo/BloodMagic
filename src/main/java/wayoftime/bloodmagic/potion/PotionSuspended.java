package wayoftime.bloodmagic.potion;


import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.effect.MobEffectCategory;

public class PotionSuspended extends PotionBloodMagic
{
	private static final String MARK = "bloodmagic:suspended";

	public PotionSuspended()
	{
		super(MobEffectCategory.NEUTRAL, 0x23DDE1);
	}

	@Override
	public boolean applyEffectTick(LivingEntity entity, int amplifier)
	{
		if (!entity.level().isClientSide && !entity.isNoGravity())
		{
			entity.setNoGravity(true);
			entity.getPersistentData().putBoolean(MARK, true);
		}
		return true;
	}

	/** Gives back the gravity this effect took, however the effect ended. Entities that never had any keep it that way. */
	public static void restoreGravity(LivingEntity entity)
	{
		if (entity.getPersistentData().getBoolean(MARK))
		{
			entity.getPersistentData().remove(MARK);
			entity.setNoGravity(false);
		}
	}

	@Override
	public boolean shouldApplyEffectTickThisTick(int duration, int amplifier)
	{
		return true;
	}
}