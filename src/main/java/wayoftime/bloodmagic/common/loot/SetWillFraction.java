package wayoftime.bloodmagic.common.loot;

import net.minecraft.world.level.storage.loot.providers.number.UniformGenerator;
import net.minecraft.world.level.storage.loot.functions.LootItemConditionalFunction;

import net.minecraft.world.level.storage.loot.functions.LootItemFunctionType;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import com.mojang.serialization.MapCodec;
import java.util.List;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;


import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import wayoftime.bloodmagic.api.compat.EnumDemonWillType;
import wayoftime.bloodmagic.api.compat.IDemonWillGem;

public class SetWillFraction extends LootItemConditionalFunction
{
	public static final MapCodec<SetWillFraction> CODEC = RecordCodecBuilder.mapCodec(inst -> commonFields(inst).and(UniformGenerator.CODEC.fieldOf("damage").forGetter(function -> function.damageRange)).apply(inst, SetWillFraction::new));

	private static final Logger LOGGER = LogManager.getLogger();
	private final UniformGenerator damageRange;

	private SetWillFraction(List<LootItemCondition> conditionsIn, UniformGenerator damageRangeIn)
	{
		super(conditionsIn);
		this.damageRange = damageRangeIn;
	}

	public LootItemFunctionType<? extends SetWillFraction> getType()
	{
		return BloodMagicLootFunctionManager.SET_WILL_FRACTION.get();
	}

	public ItemStack run(ItemStack stack, LootContext context)
	{
		if (stack.getItem() instanceof IDemonWillGem)
		{
			int maxWill = ((IDemonWillGem) stack.getItem()).getMaxWill(EnumDemonWillType.DEFAULT, stack);
			float f = 1.0F - this.damageRange.getFloat(context);
			((IDemonWillGem) stack.getItem()).setWill(EnumDemonWillType.DEFAULT, stack, maxWill * f);
		} else
		{
			LOGGER.warn("Couldn't set will of loot item {}", (Object) stack);
		}

		return stack;
	}

	public static LootItemConditionalFunction.Builder<?> withRange(UniformGenerator p_215931_0_)
	{
		return simpleBuilder((p_215930_1_) -> {
			return new SetWillFraction(p_215930_1_, p_215931_0_);
		});
	}
}
