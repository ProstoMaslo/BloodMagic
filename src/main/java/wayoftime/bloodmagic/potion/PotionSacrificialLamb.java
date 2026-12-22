package wayoftime.bloodmagic.potion;

import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.ai.goal.target.TargetGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.level.Explosion.BlockInteraction;
import net.minecraft.world.level.Level;
import wayoftime.bloodmagic.entity.goal.SacrificialLambMeleeAttackGoal;

public class PotionSacrificialLamb extends PotionBloodMagic
{
	public PotionSacrificialLamb()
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

		// Once per mob: the goals check for the effect themselves, and a pair per tick would pile up without end.
		if (animal.goalSelector.getAvailableGoals().stream().noneMatch(goal -> goal.getGoal() instanceof SacrificialLambMeleeAttackGoal))
		{
			animal.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(animal, Monster.class, false)
			{
				@Override
				public boolean canUse()
				{
					return animal.hasEffect(BloodMagicPotions.SACRIFICIAL_LAMB) && super.canUse();
				}
			});
			animal.goalSelector.addGoal(2, new SacrificialLambMeleeAttackGoal(animal, 2.0D, false));
		}

		if (animal.getTarget() != null && animal.distanceToSqr(animal.getTarget()) < 4)
		{
			animal.getCommandSenderWorld().explode(null, animal.getX(), animal.getY() + (double) (animal.getBbHeight() / 16.0F), animal.getZ(), 2 + animal.getEffect(BloodMagicPotions.SACRIFICIAL_LAMB).getAmplifier() * 1.5f, false, Level.ExplosionInteraction.NONE);
		}
		return true;
	}

	@Override
	public boolean shouldApplyEffectTickThisTick(int duration, int amplifier)
	{
		return true;
	}
}