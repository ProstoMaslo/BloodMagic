package wayoftime.bloodmagic;

import java.util.Map;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.PackType;
import net.minecraft.server.packs.repository.Pack;
import net.minecraft.server.packs.repository.PackSource;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.DispenserBlock;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.ModList;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;
import net.neoforged.fml.event.lifecycle.FMLLoadCompleteEvent;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.AddPackFindersEvent;
import net.neoforged.neoforge.fluids.DispenseFluidContainer;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import wayoftime.bloodmagic.util.helper.NetworkHelper;
import wayoftime.bloodmagic.common.registries.BloodMagicArmorMaterials;
import wayoftime.bloodmagic.command.CommandBloodMagic;
import wayoftime.bloodmagic.common.BloodMagicAttachments;
import wayoftime.bloodmagic.common.BloodMagicCapabilities;
import wayoftime.bloodmagic.common.block.BloodMagicBlocks;
import wayoftime.bloodmagic.common.fluid.BloodMagicFluids;
import wayoftime.bloodmagic.common.item.BloodMagicItems;
import wayoftime.bloodmagic.common.loot.BloodMagicLootFunctionManager;
import wayoftime.bloodmagic.common.recipe.BloodMagicRecipeType;
import wayoftime.bloodmagic.common.registries.BloodMagicCreativeTabs;
import wayoftime.bloodmagic.common.registries.BloodMagicEntityTypes;
import wayoftime.bloodmagic.common.registries.BloodMagicIngredientTypes;
import wayoftime.bloodmagic.common.registries.BloodMagicRecipeSerializers;
import wayoftime.bloodmagic.common.registries.SoundRegistry;
import wayoftime.bloodmagic.common.tile.BloodMagicTileEntities;
import wayoftime.bloodmagic.compat.CuriosCompat;
import wayoftime.bloodmagic.compat.patchouli.RegisterPatchouliMultiblocks;
import wayoftime.bloodmagic.core.AnointmentRegistrar;
import wayoftime.bloodmagic.core.LivingArmorRegistrar;
import wayoftime.bloodmagic.core.registry.AlchemyArrayRegistry;
import wayoftime.bloodmagic.core.registry.OrbRegistry;
import wayoftime.bloodmagic.demonaura.WorldDemonWillHandler;
import wayoftime.bloodmagic.impl.BloodMagicAPI;
import wayoftime.bloodmagic.impl.BloodMagicCorePlugin;
import wayoftime.bloodmagic.loot.GlobalLootModifier;
import wayoftime.bloodmagic.network.BloodMagicPacketHandler;
import wayoftime.bloodmagic.potion.BloodMagicPotions;
import wayoftime.bloodmagic.ritual.ModRituals;
import wayoftime.bloodmagic.ritual.RitualManager;
import wayoftime.bloodmagic.structures.ModDungeons;
import wayoftime.bloodmagic.structures.ModRoomPools;
import wayoftime.bloodmagic.util.handler.event.GenericHandler;
import wayoftime.bloodmagic.util.handler.event.WillHandler;

/**
 * The part of the mod both sides run. What only a client does is started by
 * {@code client.BloodMagicClient}, which this class must not refer to: the server
 * jar is built without it.
 */
@Mod(BloodMagic.MODID)
public class BloodMagic {
    public static final String MODID = "bloodmagic";
    public static final Logger LOGGER = LogManager.getLogger();
    public static final BloodMagicPacketHandler packetHandler = new BloodMagicPacketHandler();
    public static final RitualManager RITUAL_MANAGER = new RitualManager();
    public static final String NAME = "Blood Magic: Alchemical Wizardry";
    public static boolean curiosLoaded;

    /**
     * Endings of block names as they were before they were written out, so that old
     * worlds still find their blocks.
     */
    private static final Map<String, String> SHORT_NAMES = Map.of("_corrosive", "_c", "_destructive", "_d", "_steadfast", "_s", "_vengeful", "_v");

    public BloodMagic(IEventBus modBus, ModContainer container) {
        curiosLoaded = ModList.get().isLoaded("curios");

        BloodMagicItems.BLOOD_ORBS.createAndRegister(modBus);
        LivingArmorRegistrar.UPGRADES.createAndRegister(modBus);
        AnointmentRegistrar.ANOINTMENTS.createAndRegister(modBus);
        for (DeferredRegister<?> register : new DeferredRegister<?>[] {
                // Stairs copy the state of a full block, so the full blocks go first.
                BloodMagicBlocks.BASICBLOCKS, BloodMagicBlocks.DUNGEONBLOCKS, BloodMagicBlocks.BLOCKS,
                BloodMagicBlocks.DECORATIVE_STAIR, BloodMagicBlocks.DECORATIVE_SLAB, BloodMagicBlocks.DECORATIVE_GATE, BloodMagicBlocks.DECORATIVE_WALL,
                BloodMagicItems.ITEMS, BloodMagicItems.BASICITEMS, BloodMagicItems.DECORATIVE_DUNGEON }) {
            keepShortNames(register);
            register.register(modBus);
        }
        BloodMagicFluids.FLUID_TYPES.register(modBus);
        BloodMagicFluids.FLUIDS.register(modBus);
        BloodMagicBlocks.CONTAINERS.register(modBus);
        BloodMagicEntityTypes.ENTITY_TYPES.register(modBus);
        BloodMagicTileEntities.TILE_ENTITIES.register(modBus);
        GlobalLootModifier.GLM.register(modBus);
        BloodMagicLootFunctionManager.LOOT_FUNCTIONS.register(modBus);
        BloodMagicRecipeSerializers.RECIPE_SERIALIZERS.register(modBus);
        BloodMagicRecipeType.RECIPE_TYPES.register(modBus);
        BloodMagicIngredientTypes.INGREDIENT_TYPES.register(modBus);
        BloodMagicArmorMaterials.ARMOR_MATERIALS.register(modBus);
        BloodMagicAttachments.ATTACHMENT_TYPES.register(modBus);
        BloodMagicPotions.MOB_EFFECTS.register(modBus);
        BloodMagicCreativeTabs.CREATIVE_TABS.register(modBus);
        SoundRegistry.SOUNDS.register(modBus);

        modBus.addListener(this::setup);
        modBus.addListener(this::onLoadComplete);
        modBus.addListener(this::addPackfinders);
        modBus.addListener(BloodMagicCapabilities::register);
        modBus.addListener(packetHandler::register);
        modBus.addListener(ConfigManager::onConfigLoad);
        modBus.addListener(ConfigManager::onConfigReload);

        NeoForge.EVENT_BUS.register(new GenericHandler());
        NeoForge.EVENT_BUS.register(new WillHandler());
        NeoForge.EVENT_BUS.addListener(NetworkHelper::resetDatahandler);
        NeoForge.EVENT_BUS.addListener(WorldDemonWillHandler::loadOldData);
        if (ServerPart.present())
            NeoForge.EVENT_BUS.addListener(CommandBloodMagic::register);
        NeoForge.EVENT_BUS.addListener(BloodMagicPotions::onEffectRemoved);
        NeoForge.EVENT_BUS.addListener(BloodMagicPotions::onEffectExpired);

        container.registerConfig(ModConfig.Type.CLIENT, ConfigManager.CLIENT_SPEC);
        container.registerConfig(ModConfig.Type.COMMON, ConfigManager.COMMON_SPEC);

        ModDungeons.init();
        ModRoomPools.init();
    }

    public static ResourceLocation rl(String name) {
        return ResourceLocation.fromNamespaceAndPath(MODID, name);
    }

    private static void keepShortNames(DeferredRegister<?> register) {
        for (DeferredHolder<?, ?> entry : register.getEntries()) {
            ResourceLocation id = entry.getId();
            SHORT_NAMES.forEach((ending, old) -> {
                if (id.getPath().endsWith(ending))
                    register.addAlias(rl(id.getPath().substring(0, id.getPath().length() - ending.length()) + old), id);
            });
        }
    }

    public static void handleConfigValues(BloodMagicAPI api) {
        for (String value : ConfigManager.COMMON.sacrificialValues.get()) {
            String[] split = value.split(";");
            if (split.length != 2) // Not valid format
                continue;

            api.getValueManager().setSacrificialValue(ResourceLocation.parse(split[0]), Integer.parseInt(split[1]));
        }

        for (String value : ConfigManager.COMMON.wellOfSuffering.get()) {
            api.getBlacklist().addWellOfSuffering(ResourceLocation.parse(value));
        }
    }

    public void onLoadComplete(FMLLoadCompleteEvent event) {
        OrbRegistry.tierMap.put(BloodMagicItems.ORB_WEAK.get().getTier(), new ItemStack(BloodMagicItems.WEAK_BLOOD_ORB.get()));
        OrbRegistry.tierMap.put(BloodMagicItems.ORB_APPRENTICE.get().getTier(), new ItemStack(BloodMagicItems.APPRENTICE_BLOOD_ORB.get()));
        OrbRegistry.tierMap.put(BloodMagicItems.ORB_MAGICIAN.get().getTier(), new ItemStack(BloodMagicItems.MAGICIAN_BLOOD_ORB.get()));
        OrbRegistry.tierMap.put(BloodMagicItems.ORB_MASTER.get().getTier(), new ItemStack(BloodMagicItems.MASTER_BLOOD_ORB.get()));
        OrbRegistry.tierMap.put(BloodMagicItems.ORB_ARCHMAGE.get().getTier(), new ItemStack(BloodMagicItems.ARCHMAGE_BLOOD_ORB.get()));
        BloodMagicCorePlugin.INSTANCE.register(BloodMagicAPI.INSTANCE);
        RITUAL_MANAGER.discover();
        ModRituals.initHarvestHandlers();
        LivingArmorRegistrar.register();
        AnointmentRegistrar.register();
        AlchemyArrayRegistry.registerBaseArrays();
        handleConfigValues(BloodMagicAPI.INSTANCE);

        ModRoomPools.registerSpecialRooms();

        if (curiosLoaded) {
            new CuriosCompat().registerInventory();
        }
        if (ModList.get().isLoaded("patchouli")) {
            new RegisterPatchouliMultiblocks();
        }
    }

    public void addPackfinders(AddPackFindersEvent event) {
        event.addPackFinders(rl("packs/translations"), PackType.CLIENT_RESOURCES, Component.translatable("pack.bloodmagic.fan_translations"), PackSource.BUILT_IN, false, Pack.Position.TOP);
    }

    private void setup(final FMLCommonSetupEvent event) {
        event.enqueueWork(() -> {
            DispenserBlock.registerBehavior(BloodMagicItems.LIFE_ESSENCE_BUCKET.get(), DispenseFluidContainer.getInstance());
            DispenserBlock.registerBehavior(BloodMagicItems.DOUBT_BUCKET.get(), DispenseFluidContainer.getInstance());
            DispenserBlock.registerProjectileBehavior(BloodMagicItems.SOUL_SNARE.get());
        });
    }
}
