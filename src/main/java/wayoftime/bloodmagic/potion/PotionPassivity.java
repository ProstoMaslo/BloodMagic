package wayoftime.bloodmagic.potion;

import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.goal.target.TargetGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.effect.MobEffectCategory;
import wayoftime.bloodmagic.entity.goal.NearestAttackableDummyGoal;

public class PotionPassivity extends PotionBloodMagic
{
	public PotionPassivity()
	{
		super(MobEffectCategory.HARMFUL, 0xFFFFFF);
	}

	@Override
	public boolean applyEffectTick(LivingEntity entity, int amplifier)
	{
		if (!(entity instanceof PathfinderMob) || entity.level().isClientSide)
		{
			return true;
		}

		PathfinderMob animal = (PathfinderMob) entity;

		if (animal.targetSelector.getAvailableGoals().stream().noneMatch(goal -> goal.getGoal() instanceof NearestAttackableDummyGoal))
			animal.targetSelector.addGoal(0, new NearestAttackableDummyGoal<>(animal, Monster.class, false));
		return true;
	}

	@Override
	public boolean shouldApplyEffectTickThisTick(int duration, int amplifier)
	{
		return true;
	}
}