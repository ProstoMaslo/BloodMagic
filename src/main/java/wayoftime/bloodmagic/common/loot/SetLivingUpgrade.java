package wayoftime.bloodmagic.common.loot;

import net.minecraft.world.level.storage.loot.providers.number.UniformGenerator;
import net.minecraft.world.level.storage.loot.functions.LootItemConditionalFunction;

import net.minecraft.world.level.storage.loot.functions.LootItemFunctionType;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import com.mojang.serialization.MapCodec;
import java.util.ArrayList;
import java.util.List;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;


import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import wayoftime.bloodmagic.core.living.ILivingContainer;
import wayoftime.bloodmagic.core.living.LivingStats;

public class SetLivingUpgrade extends LootItemConditionalFunction
{
	public static final MapCodec<SetLivingUpgrade> CODEC = RecordCodecBuilder.mapCodec(inst -> commonFields(inst).and(ResourceLocation.CODEC.listOf().fieldOf("upgrades").forGetter(function -> function.livingUpgrades)).and(UniformGenerator.CODEC.fieldOf("points").forGetter(function -> function.pointsRange)).apply(inst, SetLivingUpgrade::new));

	private static final Logger LOGGER = LogManager.getLogger();
	private final UniformGenerator pointsRange;
	private final List<ResourceLocation> livingUpgrades;

	private SetLivingUpgrade(List<LootItemCondition> conditionsIn, List<ResourceLocation> livingUpgrades, UniformGenerator damageRangeIn)
	{
		super(conditionsIn);
		this.pointsRange = damageRangeIn;
		this.livingUpgrades = livingUpgrades;
	}

	public LootItemFunctionType<? extends SetLivingUpgrade> getType()
	{
		return BloodMagicLootFunctionManager.SET_LIVING_UPGRADE.get();
	}

	public ItemStack run(ItemStack stack, LootContext context)
	{
		if (stack.getItem() instanceof ILivingContainer)
		{
			ResourceLocation upgrade = livingUpgrades.get(context.getRandom().nextInt(livingUpgrades.size()));
			float points = pointsRange.getFloat(context);
			LivingStats stats = new LivingStats();
			stats.addExperience(upgrade, points);
			((ILivingContainer) stack.getItem()).updateLivingStats(stack, stats);
		} else
		{
			LOGGER.warn("Couldn't set will of loot item {}", (Object) stack);
		}

		return stack;
	}

	public static LootItemConditionalFunction.Builder<?> withRange(UniformGenerator p_215931_0_, ResourceLocation... livingUpgrades)
	{
		return simpleBuilder((p_215930_1_) -> {
			List<ResourceLocation> list = new ArrayList<>();
			for (ResourceLocation resource : livingUpgrades)
			{
				list.add(resource);
			}
			return new SetLivingUpgrade(p_215930_1_, list, p_215931_0_);
		});
	}
}
