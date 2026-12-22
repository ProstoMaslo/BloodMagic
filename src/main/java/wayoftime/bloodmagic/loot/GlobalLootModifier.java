package wayoftime.bloodmagic.loot;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.crafting.SingleRecipeInput;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import net.neoforged.neoforge.common.loot.IGlobalLootModifier;
import net.neoforged.neoforge.common.loot.LootModifier;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;
import wayoftime.bloodmagic.BloodMagic;
import wayoftime.bloodmagic.anointment.Anointment;
import wayoftime.bloodmagic.anointment.AnointmentHolder;
import wayoftime.bloodmagic.common.tags.BloodMagicTags;
import wayoftime.bloodmagic.core.AnointmentRegistrar;
import wayoftime.bloodmagic.util.helper.NBTHelper;

import java.util.function.Supplier;

/**
 * What anointments on a tool do to the drops of a block broken with it.
 */
public class GlobalLootModifier
{
	public static final DeferredRegister<MapCodec<? extends IGlobalLootModifier>> GLM = DeferredRegister.create(NeoForgeRegistries.Keys.GLOBAL_LOOT_MODIFIER_SERIALIZERS, BloodMagic.MODID);

	public static final DeferredHolder<MapCodec<? extends IGlobalLootModifier>, MapCodec<SilkTouchModifier>> SILKTOUCH = GLM.register("silk_touch_bamboo", () -> SilkTouchModifier.CODEC);
	public static final DeferredHolder<MapCodec<? extends IGlobalLootModifier>, MapCodec<FortuneModifier>> FORTUNE = GLM.register("fortune", () -> FortuneModifier.CODEC);
	public static final DeferredHolder<MapCodec<? extends IGlobalLootModifier>, MapCodec<SmeltingModifier>> SMELT = GLM.register("smelt", () -> SmeltingModifier.CODEC);
	public static final DeferredHolder<MapCodec<? extends IGlobalLootModifier>, MapCodec<VoidingModifier>> VOID = GLM.register("voiding", () -> VoidingModifier.CODEC);

	/** Marks the copy of a tool used to roll a table again, so that it isn't rolled a third time. */
	private static final String CHECKED_FORTUNE = "bloodmagic:checked_fortune";

	private abstract static class AnointmentModifier extends LootModifier
	{
		private final Supplier<? extends Anointment> anointment;

		private AnointmentModifier(LootItemCondition[] conditions, Supplier<? extends Anointment> anointment)
		{
			super(conditions);
			this.anointment = anointment;
		}

		@Override
		protected final ObjectArrayList<ItemStack> doApply(ObjectArrayList<ItemStack> generatedLoot, LootContext context)
		{
			ItemStack tool = context.getParamOrNull(LootContextParams.TOOL);
			// Charges apply their anointments themselves.
			if (tool == null || !NBTHelper.hasTag(tool) || tool.is(BloodMagicTags.CHARGES))
				return generatedLoot;

			int level = AnointmentHolder.fromItemStack(tool).getAnointmentLevel(anointment.get());
			return level > 0 ? apply(generatedLoot, context, tool, level) : generatedLoot;
		}

		protected abstract ObjectArrayList<ItemStack> apply(ObjectArrayList<ItemStack> generatedLoot, LootContext context, ItemStack tool, int level);

		protected static Holder<Enchantment> enchantment(LootContext context, ResourceKey<Enchantment> key)
		{
			return context.getLevel().registryAccess().lookupOrThrow(Registries.ENCHANTMENT).getOrThrow(key);
		}

		/**
		 * @return whether the block may be rolled again with another tool. One with a block
		 *         entity may not, because what it holds would drop twice.
		 */
		protected static boolean canRollAgain(LootContext context, ItemStack tool)
		{
			return context.hasParam(LootContextParams.BLOCK_STATE) && !context.hasParam(LootContextParams.BLOCK_ENTITY) && tool.getEnchantmentLevel(enchantment(context, Enchantments.SILK_TOUCH)) <= 0;
		}

		protected static ObjectArrayList<ItemStack> rollWith(LootContext context, ItemStack tool)
		{
			LootTable table = context.getLevel().getServer().reloadableRegistries().getLootTable(ResourceKey.create(Registries.LOOT_TABLE, context.getQueriedLootTableId()));
			LootParams params = new LootParams.Builder(context.getLevel()).withParameter(LootContextParams.ORIGIN, context.getParam(LootContextParams.ORIGIN)).withParameter(LootContextParams.BLOCK_STATE, context.getParam(LootContextParams.BLOCK_STATE)).withParameter(LootContextParams.TOOL, tool).withOptionalParameter(LootContextParams.THIS_ENTITY, context.getParamOrNull(LootContextParams.THIS_ENTITY)).withLuck(context.getLuck()).create(LootContextParamSets.BLOCK);
			return table.getRandomItems(params);
		}
	}

	private static class SilkTouchModifier extends AnointmentModifier
	{
		private static final MapCodec<SilkTouchModifier> CODEC = RecordCodecBuilder.mapCodec(inst -> codecStart(inst).apply(inst, SilkTouchModifier::new));

		private SilkTouchModifier(LootItemCondition[] conditions)
		{
			super(conditions, AnointmentRegistrar.ANOINTMENT_SILK_TOUCH);
		}

		@Override
		protected ObjectArrayList<ItemStack> apply(ObjectArrayList<ItemStack> generatedLoot, LootContext context, ItemStack tool, int level)
		{
			if (!canRollAgain(context, tool))
				return generatedLoot;

			ItemStack silkTool = tool.copy();
			silkTool.enchant(enchantment(context, Enchantments.SILK_TOUCH), 1);
			return rollWith(context, silkTool);
		}

		@Override
		public MapCodec<? extends IGlobalLootModifier> codec()
		{
			return CODEC;
		}
	}

	private static class FortuneModifier extends AnointmentModifier
	{
		private static final MapCodec<FortuneModifier> CODEC = RecordCodecBuilder.mapCodec(inst -> codecStart(inst).apply(inst, FortuneModifier::new));

		private FortuneModifier(LootItemCondition[] conditions)
		{
			super(conditions, AnointmentRegistrar.ANOINTMENT_FORTUNE);
		}

		@Override
		protected ObjectArrayList<ItemStack> apply(ObjectArrayList<ItemStack> generatedLoot, LootContext context, ItemStack tool, int level)
		{
			if (NBTHelper.read(tool).getBoolean(CHECKED_FORTUNE) || !canRollAgain(context, tool))
				return generatedLoot;

			Holder<Enchantment> fortune = enchantment(context, Enchantments.FORTUNE);
			ItemStack fortuneTool = tool.copy();
			NBTHelper.putBoolean(fortuneTool, CHECKED_FORTUNE, true);
			fortuneTool.enchant(fortune, tool.getEnchantmentLevel(fortune) + level);
			return rollWith(context, fortuneTool);
		}

		@Override
		public MapCodec<? extends IGlobalLootModifier> codec()
		{
			return CODEC;
		}
	}

	private static class SmeltingModifier extends AnointmentModifier
	{
		private static final MapCodec<SmeltingModifier> CODEC = RecordCodecBuilder.mapCodec(inst -> codecStart(inst).apply(inst, SmeltingModifier::new));

		private SmeltingModifier(LootItemCondition[] conditions)
		{
			super(conditions, AnointmentRegistrar.ANOINTMENT_SMELTING);
		}

		@Override
		protected ObjectArrayList<ItemStack> apply(ObjectArrayList<ItemStack> generatedLoot, LootContext context, ItemStack tool, int level)
		{
			ObjectArrayList<ItemStack> ret = new ObjectArrayList<>();
			for (ItemStack stack : generatedLoot)
				ret.add(smelt(stack, context));
			return ret;
		}

		private static ItemStack smelt(ItemStack stack, LootContext context)
		{
			return context.getLevel().getRecipeManager().getRecipeFor(RecipeType.SMELTING, new SingleRecipeInput(stack), context.getLevel()).map(recipe -> recipe.value().getResultItem(context.getLevel().registryAccess())).filter(result -> !result.isEmpty()).map(result -> result.copyWithCount(stack.getCount() * result.getCount())).orElse(stack);
		}

		@Override
		public MapCodec<? extends IGlobalLootModifier> codec()
		{
			return CODEC;
		}
	}

	private static class VoidingModifier extends AnointmentModifier
	{
		private static final MapCodec<VoidingModifier> CODEC = RecordCodecBuilder.mapCodec(inst -> codecStart(inst).apply(inst, VoidingModifier::new));

		private VoidingModifier(LootItemCondition[] conditions)
		{
			super(conditions, AnointmentRegistrar.ANOINTMENT_VOIDING);
		}

		@Override
		protected ObjectArrayList<ItemStack> apply(ObjectArrayList<ItemStack> generatedLoot, LootContext context, ItemStack tool, int level)
		{
			BlockState state = context.getParamOrNull(LootContextParams.BLOCK_STATE);
			return state != null && state.is(BloodMagicTags.Blocks.MUNDANE_BLOCK) ? new ObjectArrayList<>() : generatedLoot;
		}

		@Override
		public MapCodec<? extends IGlobalLootModifier> codec()
		{
			return CODEC;
		}
	}
}
