package wayoftime.bloodmagic.potion;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Abilities;
import net.minecraft.world.entity.player.Player;

/** Being allowed to fly comes from the creative flight attribute, so it adds up with other mods. The speed is set here. */
public class PotionFlight extends PotionBloodMagic
{
	private static final float DEFAULT_SPEED = 0.05F;

	public PotionFlight(MobEffectCategory typeIn, int liquidColorIn)
	{
		super(typeIn, liquidColorIn);
	}

	@Override
	public boolean applyEffectTick(LivingEntity entity, int amplifier)
	{
		if (entity instanceof Player player)
		{
			player.fallDistance = 0;
			if (player instanceof ServerPlayer)
				setSpeed(player, DEFAULT_SPEED * (amplifier + 1));
		}
		return true;
	}

	@Override
	public boolean shouldApplyEffectTickThisTick(int duration, int amplifier)
	{
		return true;
	}

	public static void stopFlying(ServerPlayer player)
	{
		Abilities abilities = player.getAbilities();
		if (!abilities.mayfly)
			abilities.flying = false;
		abilities.setFlyingSpeed(DEFAULT_SPEED);
		player.onUpdateAbilities();
	}

	private static void setSpeed(Player player, float speed)
	{
		if (player.getAbilities().getFlyingSpeed() == speed)
			return;
		player.getAbilities().setFlyingSpeed(speed);
		player.onUpdateAbilities();
	}
}
