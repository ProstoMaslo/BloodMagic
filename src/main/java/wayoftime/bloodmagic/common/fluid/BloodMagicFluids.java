package wayoftime.bloodmagic.common.fluid;

import net.minecraft.world.level.block.Block;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

import net.minecraft.core.registries.Registries;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LiquidBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.FlowingFluid;
import net.minecraft.world.level.material.Fluid;
import net.neoforged.neoforge.common.SoundActions;
import net.neoforged.neoforge.fluids.FluidType;
import net.neoforged.neoforge.fluids.BaseFlowingFluid;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.minecraft.core.registries.BuiltInRegistries;
import net.neoforged.neoforge.registries.DeferredHolder;
import wayoftime.bloodmagic.BloodMagic;
import wayoftime.bloodmagic.common.block.BloodMagicBlocks;
import wayoftime.bloodmagic.common.item.BloodMagicItems;


public class BloodMagicFluids {

    public static final DeferredRegister<Fluid> FLUIDS = DeferredRegister.create(BuiltInRegistries.FLUID, BloodMagic.MODID);
    public static final DeferredRegister<FluidType> FLUID_TYPES = DeferredRegister.create(NeoForgeRegistries.Keys.FLUID_TYPES, BloodMagic.MODID);
    public static final DeferredHolder<FluidType, FluidType> LIFE_ESSENCE_FLUID_TYPE = FLUID_TYPES.register("life_essence_fluid_type", () -> new FluidType(FluidType.Properties.create().descriptionId("fluid.bloodmagic.life_essence_fluid").fallDistanceModifier(0F).canExtinguish(false).canConvertToSource(false).supportsBoating(false).sound(SoundActions.BUCKET_FILL, SoundEvents.BUCKET_FILL).sound(SoundActions.BUCKET_EMPTY, SoundEvents.BUCKET_EMPTY).sound(SoundActions.FLUID_VAPORIZE, SoundEvents.FIRE_EXTINGUISH).canHydrate(false).viscosity(1000)));
    public static final DeferredHolder<FluidType, FluidType> DOUBT_FLUID_TYPE = FLUID_TYPES.register("doubt_fluid_type", () -> new FluidType(FluidType.Properties.create().descriptionId("fluid.bloodmagic.doubt_fluid").fallDistanceModifier(0F).canExtinguish(false).canConvertToSource(false).supportsBoating(false).sound(SoundActions.BUCKET_FILL, SoundEvents.BUCKET_FILL).sound(SoundActions.BUCKET_EMPTY, SoundEvents.BUCKET_EMPTY).sound(SoundActions.FLUID_VAPORIZE, SoundEvents.FIRE_EXTINGUISH).canHydrate(false).viscosity(1000)));

    private static BaseFlowingFluid.Properties makeLifeEssenceProperties() {
        return new BaseFlowingFluid.Properties(LIFE_ESSENCE_FLUID_TYPE, LIFE_ESSENCE_FLUID, LIFE_ESSENCE_FLUID_FLOWING).block(LIFE_ESSENCE_BLOCK).bucket(BloodMagicItems.LIFE_ESSENCE_BUCKET);
    }

    private static BaseFlowingFluid.Properties makeDoubtProperties() {
        return new BaseFlowingFluid.Properties(DOUBT_FLUID_TYPE, DOUBT_FLUID, DOUBT_FLUID_FLOWING).block(DOUBT_BLOCK).bucket(BloodMagicItems.DOUBT_BUCKET);
    }
    public static final DeferredHolder<Fluid, FlowingFluid> LIFE_ESSENCE_FLUID = FLUIDS.register("life_essence_fluid", () -> new BaseFlowingFluid.Source(makeLifeEssenceProperties()));
    public static final DeferredHolder<Fluid, Fluid> LIFE_ESSENCE_FLUID_FLOWING = FLUIDS.register("life_essence_fluid_flowing", () -> new BaseFlowingFluid.Flowing(makeLifeEssenceProperties()));

    public static final DeferredHolder<Fluid, FlowingFluid> DOUBT_FLUID = FLUIDS.register("doubt_fluid", () -> new BaseFlowingFluid.Source(makeDoubtProperties()));
    public static final DeferredHolder<Fluid, Fluid> DOUBT_FLUID_FLOWING = FLUIDS.register("doubt_fluid_flowing", () -> new BaseFlowingFluid.Flowing(makeDoubtProperties()));

    public static final DeferredHolder<Block, LiquidBlock> LIFE_ESSENCE_BLOCK = BloodMagicBlocks.BLOCKS.register("life_essence_block", () -> new LiquidBlock(LIFE_ESSENCE_FLUID.get(), BlockBehaviour.Properties.ofFullCopy(Blocks.WATER)));
    public static final DeferredHolder<Block, LiquidBlock> DOUBT_BLOCK = BloodMagicBlocks.BLOCKS.register("doubt_block", () -> new LiquidBlock(DOUBT_FLUID.get(), BlockBehaviour.Properties.ofFullCopy(Blocks.WATER)));
}
