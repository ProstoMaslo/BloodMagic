package wayoftime.bloodmagic.potion;

import net.neoforged.neoforge.event.entity.living.MobEffectEvent;
import net.minecraft.world.entity.LivingEntity;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.core.Holder;

import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.neoforged.neoforge.common.NeoForgeMod;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.minecraft.core.registries.BuiltInRegistries;
import net.neoforged.neoforge.registries.DeferredHolder;
import wayoftime.bloodmagic.BloodMagic;

public class BloodMagicPotions {

    public static final DeferredRegister<MobEffect> MOB_EFFECTS = DeferredRegister.create(BuiltInRegistries.MOB_EFFECT, BloodMagic.MODID);

    public static final DeferredHolder<MobEffect, MobEffect> SOUL_SNARE = MOB_EFFECTS.register("soulsnare", PotionSoulSnare::new);
    public static final DeferredHolder<MobEffect, MobEffect> FIRE_FUSE = MOB_EFFECTS.register("firefuse", PotionFireFuse::new);
    public static final DeferredHolder<MobEffect, MobEffect> SOUL_FRAY = MOB_EFFECTS.register("soulfray", () -> new PotionBloodMagic(MobEffectCategory.HARMFUL, 0xFFFFFFFF));
    public static final DeferredHolder<MobEffect, MobEffect> PLANT_LEECH = MOB_EFFECTS.register("plantleech", PotionPlantLeech::new);
    public static final DeferredHolder<MobEffect, MobEffect> SACRIFICIAL_LAMB = MOB_EFFECTS.register("sacrificallamb", PotionSacrificialLamb::new);
    public static final DeferredHolder<MobEffect, MobEffect> FLIGHT = MOB_EFFECTS.register("flight", () -> new PotionFlight(MobEffectCategory.BENEFICIAL, 0x23DDE1).addAttributeModifier(NeoForgeMod.CREATIVE_FLIGHT, BloodMagic.rl("effect.flight"), 1, AttributeModifier.Operation.ADD_VALUE));
    public static final DeferredHolder<MobEffect, MobEffect> SPECTRAL_SIGHT = MOB_EFFECTS.register("spectral_sight", () -> new PotionBloodMagic(MobEffectCategory.BENEFICIAL, 0x2FB813));
    public static final DeferredHolder<MobEffect, MobEffect> GRAVITY = MOB_EFFECTS.register("gravity", () -> new PotionBloodMagic(MobEffectCategory.HARMFUL, 0x800080).addAttributeModifier(Attributes.GRAVITY, BloodMagic.rl("effect.gravity"), 0.5, AttributeModifier.Operation.ADD_MULTIPLIED_BASE));
    public static final DeferredHolder<MobEffect, MobEffect> HEAVY_HEART = MOB_EFFECTS.register("heavy_heart", PotionHeavyHeart::new);
    public static final DeferredHolder<MobEffect, MobEffect> GROUNDED = MOB_EFFECTS.register("grounded", () -> new PotionBloodMagic(MobEffectCategory.HARMFUL, 0xBA855B));
    public static final DeferredHolder<MobEffect, MobEffect> SUSPENDED = MOB_EFFECTS.register("suspended", PotionSuspended::new);
    public static final DeferredHolder<MobEffect, MobEffect> PASSIVITY = MOB_EFFECTS.register("passivity", PotionPassivity::new);
    public static final DeferredHolder<MobEffect, MobEffect> BOUNCE = MOB_EFFECTS.register("bounce", () -> new PotionBloodMagic(MobEffectCategory.BENEFICIAL, 0x57FF2E));
    public static final DeferredHolder<MobEffect, MobEffect> OBSIDIAN_CLOAK = MOB_EFFECTS.register("obsidian_cloak", () -> new PotionBloodMagic(MobEffectCategory.BENEFICIAL, 0x3C1A8D));
    public static final DeferredHolder<MobEffect, MobEffect> HARD_CLOAK = MOB_EFFECTS.register("hard_cloak", () -> new PotionBloodMagic(MobEffectCategory.BENEFICIAL, 0x3C1A8D).addAttributeModifier(Attributes.ARMOR_TOUGHNESS, BloodMagic.rl("effect.hard_cloak"), 3, AttributeModifier.Operation.ADD_VALUE));
    public static final DeferredHolder<MobEffect, MobEffect> SOFT_FALL = MOB_EFFECTS.register("soft_fall", PotionSoftFall::new);

	public static void onEffectRemoved(MobEffectEvent.Remove event)
	{
		cleanUp(event.getEntity(), event.getEffect());
	}

	public static void onEffectExpired(MobEffectEvent.Expired event)
	{
		if (event.getEffectInstance() != null)
			cleanUp(event.getEntity(), event.getEffectInstance().getEffect());
	}

	private static void cleanUp(LivingEntity entity, Holder<MobEffect> effect)
	{
		if (entity.level().isClientSide)
			return;
		if (effect.is(SUSPENDED.getId()))
			PotionSuspended.restoreGravity(entity);
		else if (effect.is(FLIGHT.getId()) && entity instanceof ServerPlayer player)
			PotionFlight.stopFlying(player);
	}
}
