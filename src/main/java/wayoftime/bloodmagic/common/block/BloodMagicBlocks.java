package wayoftime.bloodmagic.common.block;

import net.minecraft.world.item.Item;

import net.minecraft.core.BlockPos;
import net.minecraft.world.flag.FeatureFlags;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.WoodType;
import net.neoforged.neoforge.common.extensions.IMenuTypeExtension;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.minecraft.core.registries.BuiltInRegistries;
import net.neoforged.neoforge.registries.DeferredHolder;
import wayoftime.bloodmagic.BloodMagic;
import wayoftime.bloodmagic.api.compat.EnumDemonWillType;
import wayoftime.bloodmagic.block.enums.BloodRuneType;
import wayoftime.bloodmagic.common.block.base.BlockPillarCap;
import wayoftime.bloodmagic.common.container.item.ContainerFilter;
import wayoftime.bloodmagic.common.container.item.ContainerHolding;
import wayoftime.bloodmagic.common.container.item.ContainerTrainingBracelet;
import wayoftime.bloodmagic.common.container.tile.*;
import wayoftime.bloodmagic.ritual.EnumRuneType;

public class BloodMagicBlocks
{

	public static final DeferredRegister<Block> BLOCKS = DeferredRegister.create(BuiltInRegistries.BLOCK, BloodMagic.MODID);
	public static final DeferredRegister<Block> BASICBLOCKS = DeferredRegister.create(BuiltInRegistries.BLOCK, BloodMagic.MODID);
	public static final DeferredRegister<Block> DUNGEONBLOCKS = DeferredRegister.create(BuiltInRegistries.BLOCK, BloodMagic.MODID);
    public static final DeferredRegister<Block> DECORATIVE_STAIR = DeferredRegister.create(BuiltInRegistries.BLOCK, BloodMagic.MODID);
    public static final DeferredRegister<Block> DECORATIVE_GATE = DeferredRegister.create(BuiltInRegistries.BLOCK, BloodMagic.MODID);
    public static final DeferredRegister<Block> DECORATIVE_WALL = DeferredRegister.create(BuiltInRegistries.BLOCK, BloodMagic.MODID);
    public static final DeferredRegister<Block> DECORATIVE_SLAB = DeferredRegister.create(BuiltInRegistries.BLOCK, BloodMagic.MODID);
	public static final DeferredRegister<MenuType<?>> CONTAINERS = DeferredRegister.create(BuiltInRegistries.MENU, BloodMagic.MODID);

//	public static final DeferredHolder<Block, Block> BLOODSTONE = BASICBLOCKS.register("ruby_block", BloodstoneBlock::new);
	public static final DeferredHolder<Block, Block> SOUL_FORGE = BLOCKS.register("soulforge", BlockSoulForge::new);
	public static final DeferredHolder<Block, Block> INCENSE_ALTAR = BLOCKS.register("incensealtar", BlockIncenseAltar::new);
	public static final DeferredHolder<Block, Block> ALCHEMY_ARRAY = BLOCKS.register("alchemyarray", BlockAlchemyArray::new);
	public static final DeferredHolder<Block, Block> BLANK_RUNE = BASICBLOCKS.register("blankrune", () -> new BlockBloodRune(BloodRuneType.BLANK));
	public static final DeferredHolder<Block, Block> SPEED_RUNE = BASICBLOCKS.register("speedrune", () -> new BlockBloodRune(BloodRuneType.SPEED));
	public static final DeferredHolder<Block, Block> SACRIFICE_RUNE = BASICBLOCKS.register("sacrificerune", () -> new BlockBloodRune(BloodRuneType.SACRIFICE));
	public static final DeferredHolder<Block, Block> SELF_SACRIFICE_RUNE = BASICBLOCKS.register("selfsacrificerune", () -> new BlockBloodRune(BloodRuneType.SELF_SACRIFICE));
	public static final DeferredHolder<Block, Block> DISPLACEMENT_RUNE = BASICBLOCKS.register("dislocationrune", () -> new BlockBloodRune(BloodRuneType.DISPLACEMENT));
	public static final DeferredHolder<Block, Block> CAPACITY_RUNE = BASICBLOCKS.register("altarcapacityrune", () -> new BlockBloodRune(BloodRuneType.CAPACITY));
	public static final DeferredHolder<Block, Block> AUGMENTED_CAPACITY_RUNE = BASICBLOCKS.register("bettercapacityrune", () -> new BlockBloodRune(BloodRuneType.AUGMENTED_CAPACITY));
	public static final DeferredHolder<Block, Block> ORB_RUNE = BASICBLOCKS.register("orbcapacityrune", () -> new BlockBloodRune(BloodRuneType.ORB));
	public static final DeferredHolder<Block, Block> ACCELERATION_RUNE = BASICBLOCKS.register("accelerationrune", () -> new BlockBloodRune(BloodRuneType.ACCELERATION));
	public static final DeferredHolder<Block, Block> CHARGING_RUNE = BASICBLOCKS.register("chargingrune", () -> new BlockBloodRune(BloodRuneType.CHARGING));

	public static final DeferredHolder<Block, Block> SELF_SACRIFICE_RUNE_2 = BASICBLOCKS.register("selfsacrificerune2", () -> new BlockBloodRune(BloodRuneType.SELF_SACRIFICE, 2));
	public static final DeferredHolder<Block, Block> SPEED_RUNE_2 = BASICBLOCKS.register("speedrune2", () -> new BlockBloodRune(BloodRuneType.SPEED, 2));
	public static final DeferredHolder<Block, Block> SACRIFICE_RUNE_2 = BASICBLOCKS.register("sacrificerune2", () -> new BlockBloodRune(BloodRuneType.SACRIFICE, 2));
	public static final DeferredHolder<Block, Block> DISPLACEMENT_RUNE_2 = BASICBLOCKS.register("dislocationrune2", () -> new BlockBloodRune(BloodRuneType.DISPLACEMENT, 2));
	public static final DeferredHolder<Block, Block> CAPACITY_RUNE_2 = BASICBLOCKS.register("altarcapacityrune2", () -> new BlockBloodRune(BloodRuneType.CAPACITY, 2));
	public static final DeferredHolder<Block, Block> AUGMENTED_CAPACITY_RUNE_2 = BASICBLOCKS.register("bettercapacityrune2", () -> new BlockBloodRune(BloodRuneType.AUGMENTED_CAPACITY, 2));
	public static final DeferredHolder<Block, Block> ORB_RUNE_2 = BASICBLOCKS.register("orbcapacityrune2", () -> new BlockBloodRune(BloodRuneType.ORB, 2));
	public static final DeferredHolder<Block, Block> ACCELERATION_RUNE_2 = BASICBLOCKS.register("accelerationrune2", () -> new BlockBloodRune(BloodRuneType.ACCELERATION, 2));
	public static final DeferredHolder<Block, Block> CHARGING_RUNE_2 = BASICBLOCKS.register("chargingrune2", () -> new BlockBloodRune(BloodRuneType.CHARGING, 2));

	public static final DeferredHolder<Block, Block> BLOOD_ALTAR = BLOCKS.register("altar", () -> new BlockAltar());
	public static final DeferredHolder<Block, Block> BLOOD_LIGHT = BLOCKS.register("bloodlight", () -> new BlockBloodLight());

	public static final DeferredHolder<Block, Block> BLANK_RITUAL_STONE = BLOCKS.register("ritualstone", () -> new BlockRitualStone(EnumRuneType.BLANK));
	public static final DeferredHolder<Block, Block> AIR_RITUAL_STONE = BLOCKS.register("airritualstone", () -> new BlockRitualStone(EnumRuneType.AIR));
	public static final DeferredHolder<Block, Block> WATER_RITUAL_STONE = BLOCKS.register("waterritualstone", () -> new BlockRitualStone(EnumRuneType.WATER));
	public static final DeferredHolder<Block, Block> FIRE_RITUAL_STONE = BLOCKS.register("fireritualstone", () -> new BlockRitualStone(EnumRuneType.FIRE));
	public static final DeferredHolder<Block, Block> EARTH_RITUAL_STONE = BLOCKS.register("earthritualstone", () -> new BlockRitualStone(EnumRuneType.EARTH));
	public static final DeferredHolder<Block, Block> DUSK_RITUAL_STONE = BLOCKS.register("duskritualstone", () -> new BlockRitualStone(EnumRuneType.DUSK));
	public static final DeferredHolder<Block, Block> DAWN_RITUAL_STONE = BLOCKS.register("lightritualstone", () -> new BlockRitualStone(EnumRuneType.DAWN));

	public static final DeferredHolder<Block, Block> BLOODSTONE = BASICBLOCKS.register("largebloodstonebrick", () -> new BloodstoneBlock());
	public static final DeferredHolder<Block, Block> BLOODSTONE_BRICK = BASICBLOCKS.register("bloodstonebrick", () -> new BloodstoneBlock());

	public static final DeferredHolder<Block, Block> MASTER_RITUAL_STONE = BASICBLOCKS.register("masterritualstone", () -> new BlockMasterRitualStone(false));

	public static final DeferredHolder<Block, Block> ALCHEMICAL_REACTION_CHAMBER = BLOCKS.register("alchemicalreactionchamber", () -> new BlockAlchemicalReactionChamber());
	public static final DeferredHolder<Block, Block> ALCHEMY_TABLE = BLOCKS.register("alchemytable", () -> new BlockAlchemyTable());

	public static final DeferredHolder<Block, Block> DEMON_CRUCIBLE = BLOCKS.register("demoncrucible", () -> new BlockDemonCrucible());
	public static final DeferredHolder<Block, Block> DEMON_CRYSTALLIZER = BLOCKS.register("demoncrystallizer", () -> new BlockDemonCrystallizer());
	public static final DeferredHolder<Block, Block> DEMON_PYLON = BLOCKS.register("demonpylon", () -> new BlockDemonPylon());

	public static final DeferredHolder<Block, Block> RAW_CRYSTAL_BLOCK = BLOCKS.register("rawdemoncrystal", () -> new BlockDemonCrystal(EnumDemonWillType.DEFAULT));
	public static final DeferredHolder<Block, Block> CORROSIVE_CRYSTAL_BLOCK = BLOCKS.register("corrosivedemoncrystal", () -> new BlockDemonCrystal(EnumDemonWillType.CORROSIVE));
	public static final DeferredHolder<Block, Block> DESTRUCTIVE_CRYSTAL_BLOCK = BLOCKS.register("destructivedemoncrystal", () -> new BlockDemonCrystal(EnumDemonWillType.DESTRUCTIVE));
	public static final DeferredHolder<Block, Block> VENGEFUL_CRYSTAL_BLOCK = BLOCKS.register("vengefuldemoncrystal", () -> new BlockDemonCrystal(EnumDemonWillType.VENGEFUL));
	public static final DeferredHolder<Block, Block> STEADFAST_CRYSTAL_BLOCK = BLOCKS.register("steadfastdemoncrystal", () -> new BlockDemonCrystal(EnumDemonWillType.STEADFAST));

	public static final DeferredHolder<Block, Block> ROUTING_NODE_BLOCK = BLOCKS.register("itemroutingnode", () -> new BlockItemRoutingNode());
	public static final DeferredHolder<Block, Block> INPUT_ROUTING_NODE_BLOCK = BLOCKS.register("inputroutingnode", () -> new BlockInputRoutingNode());
	public static final DeferredHolder<Block, Block> OUTPUT_ROUTING_NODE_BLOCK = BLOCKS.register("outputroutingnode", () -> new BlockOutputRoutingNode());
	public static final DeferredHolder<Block, Block> MASTER_ROUTING_NODE_BLOCK = BLOCKS.register("masterroutingnode", () -> new BlockMasterRoutingNode());

	public static final DeferredHolder<Block, Block> TELEPOSER = BLOCKS.register("teleposer", () -> new BlockTeleposer());

	public static final DeferredHolder<Block, Block> WOOD_PATH = BASICBLOCKS.register("woodbrickpath", () -> new BlockPath(2, BlockBehaviour.Properties.of().strength(2.0F, 5.0F).requiresCorrectToolForDrops()));
	public static final DeferredHolder<Block, Block> WOOD_TILE_PATH = BASICBLOCKS.register("woodtilepath", () -> new BlockPath(2, BlockBehaviour.Properties.of().strength(2.0F, 5.0F).requiresCorrectToolForDrops()));
	public static final DeferredHolder<Block, Block> STONE_PATH = BASICBLOCKS.register("stonebrickpath", () -> new BlockPath(4, BlockBehaviour.Properties.of().strength(2.0F, 5.0F).requiresCorrectToolForDrops()));
	public static final DeferredHolder<Block, Block> STONE_TILE_PATH = BASICBLOCKS.register("stonetilepath", () -> new BlockPath(4, BlockBehaviour.Properties.of().strength(2.0F, 5.0F).requiresCorrectToolForDrops()));
	public static final DeferredHolder<Block, Block> WORN_STONE_PATH = BASICBLOCKS.register("wornstonebrickpath", () -> new BlockPath(6, BlockBehaviour.Properties.of().strength(2.0F, 5.0F).requiresCorrectToolForDrops()));
	public static final DeferredHolder<Block, Block> WORN_STONE_TILE_PATH = BASICBLOCKS.register("wornstonetilepath", () -> new BlockPath(6, BlockBehaviour.Properties.of().strength(2.0F, 5.0F).requiresCorrectToolForDrops()));
	public static final DeferredHolder<Block, Block> OBSIDIAN_PATH = BASICBLOCKS.register("obsidianbrickpath", () -> new BlockPath(8, BlockBehaviour.Properties.of().strength(2.0F, 5.0F).requiresCorrectToolForDrops()));
	public static final DeferredHolder<Block, Block> OBSIDIAN_TILE_PATH = BASICBLOCKS.register("obsidiantilepath", () -> new BlockPath(8, BlockBehaviour.Properties.of().strength(2.0F, 5.0F).requiresCorrectToolForDrops()));

	public static final DeferredHolder<Block, Block> MIMIC = BLOCKS.register("mimic", () -> new BlockMimic(Properties.of().requiresCorrectToolForDrops().sound(SoundType.METAL).strength(2.0f).isRedstoneConductor(BloodMagicBlocks::isntSolid).isSuffocating(BloodMagicBlocks::isntSolid).isViewBlocking(BloodMagicBlocks::isntSolid).noOcclusion()));
	public static final DeferredHolder<Block, Block> ETHEREAL_MIMIC = BLOCKS.register("ethereal_mimic", () -> new BlockMimic(Properties.of().requiresCorrectToolForDrops().sound(SoundType.METAL).strength(2.0f).isRedstoneConductor(BloodMagicBlocks::isntSolid).isSuffocating(BloodMagicBlocks::isntSolid).isViewBlocking(BloodMagicBlocks::isntSolid).noOcclusion().noCollission()));

	public static final DeferredHolder<Block, Block> SPECTRAL = BLOCKS.register("spectral", () -> new BlockSpectral(Properties.of().sound(SoundType.METAL).strength(100.0f).isRedstoneConductor(BloodMagicBlocks::isntSolid).isSuffocating(BloodMagicBlocks::isntSolid).isViewBlocking(BloodMagicBlocks::isntSolid).noOcclusion().noCollission().forceSolidOn()));

	// TODO: Move these to a dedicated class?
	public static final DeferredHolder<MenuType<?>, MenuType<ContainerSoulForge>> SOUL_FORGE_CONTAINER = CONTAINERS.register("soul_forge_container", () -> IMenuTypeExtension.create(ContainerSoulForge::new));
	public static final DeferredHolder<MenuType<?>, MenuType<ContainerAlchemicalReactionChamber>> ARC_CONTAINER = CONTAINERS.register("arc_container", () -> IMenuTypeExtension.create(ContainerAlchemicalReactionChamber::new));
	public static final DeferredHolder<MenuType<?>, MenuType<ContainerAlchemyTable>> ALCHEMY_TABLE_CONTAINER = CONTAINERS.register("alchemy_table_container", () -> IMenuTypeExtension.create(ContainerAlchemyTable::new));
	public static final DeferredHolder<MenuType<?>, MenuType<ContainerHolding>> HOLDING_CONTAINER = CONTAINERS.register("holding_container", () -> IMenuTypeExtension.create(ContainerHolding::new));
	public static final DeferredHolder<MenuType<?>, MenuType<ContainerTeleposer>> TELEPOSER_CONTAINER = CONTAINERS.register("teleposer_container", () -> IMenuTypeExtension.create(ContainerTeleposer::new));
	public static final DeferredHolder<MenuType<?>, MenuType<ContainerFilter>> FILTER_CONTAINER = CONTAINERS.register("filter_container", () -> IMenuTypeExtension.create(ContainerFilter::new));
	public static final DeferredHolder<MenuType<?>, MenuType<ContainerItemRoutingNode>> ROUTING_NODE_CONTAINER = CONTAINERS.register("routing_node_container", () -> IMenuTypeExtension.create(ContainerItemRoutingNode::new));
	public static final DeferredHolder<MenuType<?>, MenuType<ContainerTrainingBracelet>> TRAINING_BRACELET_CONTAINER = CONTAINERS.register("training_bracelet_container", () -> IMenuTypeExtension.create(ContainerTrainingBracelet::new));
	public static final DeferredHolder<MenuType<?>, MenuType<ContainerMasterRoutingNode>> MASTER_ROUTING_NODE_CONTAINER = CONTAINERS.register("master_routing_node_container", () -> IMenuTypeExtension.create(ContainerMasterRoutingNode::new));

    // Dungeon Blocks
	public static final DeferredHolder<Block, Block> DUNGEON_ORE = BLOCKS.register("dungeon_ore", () -> new Block(Properties.of().strength(3.0F, 3.0F).sound(SoundType.STONE).requiresCorrectToolForDrops()));
    public static final DeferredHolder<Block, Block> DUNGEON_EMITTER = DUNGEONBLOCKS.register("dungeon_emitter", () -> new PoweredBlock(Properties.of().strength(2.0F, 5.0F).sound(SoundType.STONE).requiresCorrectToolForDrops().lightLevel((state) -> {
        return 8;
    })));
    public static final DeferredHolder<Block, Block> DUNGEON_ALTERNATOR = DUNGEONBLOCKS.register("dungeon_alternator", () -> new BlockAlternator(Properties.of().strength(2.0F, 5.0F).sound(SoundType.STONE).requiresCorrectToolForDrops()));
    // this one is what the dungeons are built out of for the most part. it essentially picks a random of the 3 raw numbered dungeon bricks
    public static final DeferredHolder<Block, Block> DUNGEON_BRICK_ASSORTED = BLOCKS.register("dungeon_brick_assorted", () -> new Block(Properties.of().strength(20.0F, 50.0F).sound(SoundType.STONE).requiresCorrectToolForDrops()));
    public static final DeferredHolder<Block, Block> RAW_HELLFORGED_BLOCK = BASICBLOCKS.register("rawdemoniteblock", () -> new Block(Properties.of().strength(5.0F, 6.0F).sound(SoundType.METAL).requiresCorrectToolForDrops()));

    // Decorative Start

    // Raw
    public static final DeferredHolder<Block, Block> DUNGEON_BRICK_1 = DUNGEONBLOCKS.register("dungeon_brick1", () -> new Block(Properties.of().strength(2.0F, 5.0F).sound(SoundType.STONE).requiresCorrectToolForDrops()));
    public static final DeferredHolder<Block, Block> DUNGEON_BRICK_2 = DUNGEONBLOCKS.register("dungeon_brick2", () -> new Block(Properties.of().strength(2.0F, 5.0F).sound(SoundType.STONE).requiresCorrectToolForDrops()));
    public static final DeferredHolder<Block, Block> DUNGEON_BRICK_3 = DUNGEONBLOCKS.register("dungeon_brick3", () -> new Block(Properties.of().strength(2.0F, 5.0F).sound(SoundType.STONE).requiresCorrectToolForDrops()));

	public static final DeferredHolder<Block, Block> DUNGEON_STONE = BLOCKS.register("dungeon_stone", () -> new Block(Properties.of().strength(2.0F, 5.0F).sound(SoundType.STONE).requiresCorrectToolForDrops()));
	public static final DeferredHolder<Block, Block> DUNGEON_EYE = DUNGEONBLOCKS.register("dungeon_eye", () -> new Block(Properties.of().strength(2.0F, 5.0F).sound(SoundType.STONE).requiresCorrectToolForDrops().lightLevel((state) -> {
		return 15;
	})));
	public static final DeferredHolder<Block, Block> DUNGEON_POLISHED_STONE = DUNGEONBLOCKS.register("dungeon_polished", () -> new Block(Properties.of().strength(2.0F, 5.0F).sound(SoundType.STONE).requiresCorrectToolForDrops()));
	public static final DeferredHolder<Block, Block> DUNGEON_TILE = DUNGEONBLOCKS.register("dungeon_tile", () -> new Block(Properties.of().strength(2.0F, 5.0F).sound(SoundType.STONE).requiresCorrectToolForDrops()));
	public static final DeferredHolder<Block, Block> DUNGEON_SMALL_BRICK = DUNGEONBLOCKS.register("dungeon_smallbrick", () -> new Block(Properties.of().strength(2.0F, 5.0F).sound(SoundType.STONE).requiresCorrectToolForDrops()));
	public static final DeferredHolder<Block, Block> DUNGEON_TILE_SPECIAL = DUNGEONBLOCKS.register("dungeon_tilespecial", () -> new Block(Properties.of().strength(2.0F, 5.0F).sound(SoundType.STONE).requiresCorrectToolForDrops()));

    public static final DeferredHolder<Block, Block> HELLFORGED_BLOCK = DUNGEONBLOCKS.register("dungeon_metal", () -> new Block(Properties.of().strength(5.0F, 6.0F).sound(SoundType.METAL).requiresCorrectToolForDrops()));

    public static final DeferredHolder<Block, Block> DUNGEON_PILLAR_CENTER = BLOCKS.register("dungeon_pillar_center", () -> new RotatedPillarBlock(Properties.of().strength(2.0F, 5.0F).sound(SoundType.STONE).requiresCorrectToolForDrops()));
    public static final DeferredHolder<Block, Block> DUNGEON_PILLAR_SPECIAL = BLOCKS.register("dungeon_pillar_special", () -> new RotatedPillarBlock(Properties.of().strength(2.0F, 5.0F).sound(SoundType.STONE).requiresCorrectToolForDrops()));
    public static final DeferredHolder<Block, Block> DUNGEON_PILLAR_CAP = BLOCKS.register("dungeon_pillar_cap", () -> new BlockPillarCap(Properties.of().strength(2.0F, 5.0F).sound(SoundType.STONE).requiresCorrectToolForDrops()));

    public static final DeferredHolder<Block, Block> DUNGEON_BRICK_STAIRS = BLOCKS.register("dungeon_brick_stairs", () -> new StairBlock(() -> DUNGEON_BRICK_1.get().defaultBlockState(), Properties.of().strength(2.0F, 5.0F).sound(SoundType.STONE).requiresCorrectToolForDrops()));
	public static final DeferredHolder<Block, Block> DUNGEON_POLISHED_STAIRS = DECORATIVE_STAIR.register("dungeon_polished_stairs", () -> new StairBlock(() -> DUNGEON_POLISHED_STONE.get().defaultBlockState(), Properties.of().strength(2.0F, 5.0F).sound(SoundType.STONE).requiresCorrectToolForDrops()));
	public static final DeferredHolder<Block, Block> DUNGEON_STONE_STAIRS = DECORATIVE_STAIR.register("dungeon_stone_stairs", () -> new StairBlock(() -> DUNGEON_STONE.get().defaultBlockState(), Properties.of().strength(2.0F, 5.0F).sound(SoundType.STONE).requiresCorrectToolForDrops()));

	public static final DeferredHolder<Block, Block> DUNGEON_BRICK_WALL = DECORATIVE_WALL.register("dungeon_brick1_wall", () -> new WallBlock(Properties.of().strength(2.0F, 5.0F).sound(SoundType.STONE).requiresCorrectToolForDrops()));
	public static final DeferredHolder<Block, Block> DUNGEON_TILE_WALL = DECORATIVE_WALL.register("dungeon_tile_wall", () -> new WallBlock(Properties.of().strength(2.0F, 5.0F).sound(SoundType.STONE).requiresCorrectToolForDrops()));
	public static final DeferredHolder<Block, Block> DUNGEON_POLISHED_WALL = DECORATIVE_WALL.register("dungeon_polished_wall", () -> new WallBlock(Properties.of().strength(2.0F, 5.0F).sound(SoundType.STONE).requiresCorrectToolForDrops()));
	public static final DeferredHolder<Block, Block> DUNGEON_STONE_WALL = DECORATIVE_WALL.register("dungeon_stone_wall", () -> new WallBlock(Properties.of().strength(2.0F, 5.0F).sound(SoundType.STONE).requiresCorrectToolForDrops()));

	public static final DeferredHolder<Block, Block> DUNGEON_BRICK_GATE = DECORATIVE_GATE.register("dungeon_brick1_gate", () -> new FenceGateBlock(Properties.of().strength(2.0F, 5.0F).sound(SoundType.STONE).requiresCorrectToolForDrops() , WoodType.OAK ));
	public static final DeferredHolder<Block, Block> DUNGEON_POLISHED_GATE = DECORATIVE_GATE.register("dungeon_polished_gate", () -> new FenceGateBlock(Properties.of().strength(2.0F, 5.0F).sound(SoundType.STONE).requiresCorrectToolForDrops(), WoodType.OAK));

	public static final DeferredHolder<Block, Block> DUNGEON_BRICK_SLAB = DECORATIVE_SLAB.register("dungeon_brick1_slab", () -> new SlabBlock(Properties.of().strength(2.0F, 5.0F).sound(SoundType.STONE).requiresCorrectToolForDrops()));
	public static final DeferredHolder<Block, Block> DUNGEON_TILE_SLAB = DECORATIVE_SLAB.register("dungeon_tile_slab", () -> new SlabBlock(Properties.of().strength(2.0F, 5.0F).sound(SoundType.STONE).requiresCorrectToolForDrops()));
	public static final DeferredHolder<Block, Block> DUNGEON_STONE_SLAB = DECORATIVE_SLAB.register("dungeon_stone_slab", () -> new SlabBlock(Properties.of().strength(2.0F, 5.0F).sound(SoundType.STONE).requiresCorrectToolForDrops()));
	public static final DeferredHolder<Block, Block> DUNGEON_POLISHED_SLAB = DECORATIVE_SLAB.register("dungeon_polished_slab", () -> new SlabBlock(Properties.of().strength(2.0F, 5.0F).sound(SoundType.STONE).requiresCorrectToolForDrops()));

    // Corrosive
    public static final DeferredHolder<Block, Block> CORROSIVE_DUNGEON_BRICK_1 = DUNGEONBLOCKS.register("dungeon_brick1_corrosive", () -> new Block(Properties.of().strength(2.0F, 5.0F).sound(SoundType.STONE).requiresCorrectToolForDrops()));
    public static final DeferredHolder<Block, Block> CORROSIVE_DUNGEON_BRICK_2 = DUNGEONBLOCKS.register("dungeon_brick2_corrosive", () -> new Block(Properties.of().strength(2.0F, 5.0F).sound(SoundType.STONE).requiresCorrectToolForDrops()));
    public static final DeferredHolder<Block, Block> CORROSIVE_DUNGEON_BRICK_3 = DUNGEONBLOCKS.register("dungeon_brick3_corrosive", () -> new Block(Properties.of().strength(2.0F, 5.0F).sound(SoundType.STONE).requiresCorrectToolForDrops()));

    public static final DeferredHolder<Block, Block> CORROSIVE_DUNGEON_STONE = BLOCKS.register("dungeon_stone_corrosive", () -> new Block(Properties.of().strength(2.0F, 5.0F).sound(SoundType.STONE).requiresCorrectToolForDrops()));
    public static final DeferredHolder<Block, Block> CORROSIVE_DUNGEON_EYE = DUNGEONBLOCKS.register("dungeon_eye_corrosive", () -> new Block(Properties.of().strength(2.0F, 5.0F).sound(SoundType.STONE).requiresCorrectToolForDrops().lightLevel((state) -> {
        return 15;
    })));
    public static final DeferredHolder<Block, Block> CORROSIVE_DUNGEON_POLISHED_STONE = DUNGEONBLOCKS.register("dungeon_polished_corrosive", () -> new Block(Properties.of().strength(2.0F, 5.0F).sound(SoundType.STONE).requiresCorrectToolForDrops()));
    public static final DeferredHolder<Block, Block> CORROSIVE_DUNGEON_TILE = DUNGEONBLOCKS.register("dungeon_tile_corrosive", () -> new Block(Properties.of().strength(2.0F, 5.0F).sound(SoundType.STONE).requiresCorrectToolForDrops()));
    public static final DeferredHolder<Block, Block> CORROSIVE_DUNGEON_SMALL_BRICK = DUNGEONBLOCKS.register("dungeon_smallbrick_corrosive", () -> new Block(Properties.of().strength(2.0F, 5.0F).sound(SoundType.STONE).requiresCorrectToolForDrops()));
    public static final DeferredHolder<Block, Block> CORROSIVE_DUNGEON_TILE_SPECIAL = DUNGEONBLOCKS.register("dungeon_tilespecial_corrosive", () -> new Block(Properties.of().strength(2.0F, 5.0F).sound(SoundType.STONE).requiresCorrectToolForDrops()));

    public static final DeferredHolder<Block, Block> CORROSIVE_HELLFORGED_BLOCK = DUNGEONBLOCKS.register("dungeon_metal_corrosive", () -> new Block(Properties.of().strength(5.0F, 6.0F).sound(SoundType.METAL).requiresCorrectToolForDrops()));

    public static final DeferredHolder<Block, Block> CORROSIVE_DUNGEON_PILLAR_CENTER = BLOCKS.register("dungeon_pillar_center_corrosive", () -> new RotatedPillarBlock(Properties.of().strength(2.0F, 5.0F).sound(SoundType.STONE).requiresCorrectToolForDrops()));
    public static final DeferredHolder<Block, Block> CORROSIVE_DUNGEON_PILLAR_SPECIAL = BLOCKS.register("dungeon_pillar_special_corrosive", () -> new RotatedPillarBlock(Properties.of().strength(2.0F, 5.0F).sound(SoundType.STONE).requiresCorrectToolForDrops()));
    public static final DeferredHolder<Block, Block> CORROSIVE_DUNGEON_PILLAR_CAP = BLOCKS.register("dungeon_pillar_cap_corrosive", () -> new BlockPillarCap(Properties.of().strength(2.0F, 5.0F).sound(SoundType.STONE).requiresCorrectToolForDrops()));

    public static final DeferredHolder<Block, Block> CORROSIVE_DUNGEON_BRICK_STAIRS = DECORATIVE_STAIR.register("dungeon_brick1_stairs_corrosive", () -> new StairBlock(() -> CORROSIVE_DUNGEON_BRICK_1.get().defaultBlockState(), Properties.of().strength(2.0F, 5.0F).sound(SoundType.STONE).requiresCorrectToolForDrops()));
    public static final DeferredHolder<Block, Block> CORROSIVE_DUNGEON_POLISHED_STAIRS = DECORATIVE_STAIR.register("dungeon_polished_stairs_corrosive", () -> new StairBlock(() -> CORROSIVE_DUNGEON_POLISHED_STONE.get().defaultBlockState(), Properties.of().strength(2.0F, 5.0F).sound(SoundType.STONE).requiresCorrectToolForDrops()));
    public static final DeferredHolder<Block, Block> CORROSIVE_DUNGEON_STONE_STAIRS = DECORATIVE_STAIR.register("dungeon_stone_stairs_corrosive", () -> new StairBlock(() -> CORROSIVE_DUNGEON_STONE.get().defaultBlockState(), Properties.of().strength(2.0F, 5.0F).sound(SoundType.STONE).requiresCorrectToolForDrops()));

    public static final DeferredHolder<Block, Block> CORROSIVE_DUNGEON_BRICK_WALL = DECORATIVE_WALL.register("dungeon_brick1_wall_corrosive", () -> new WallBlock(Properties.of().strength(2.0F, 5.0F).sound(SoundType.STONE).requiresCorrectToolForDrops()));
    public static final DeferredHolder<Block, Block> CORROSIVE_DUNGEON_TILE_WALL = DECORATIVE_WALL.register("dungeon_tile_wall_corrosive", () -> new WallBlock(Properties.of().strength(2.0F, 5.0F).sound(SoundType.STONE).requiresCorrectToolForDrops()));
    public static final DeferredHolder<Block, Block> CORROSIVE_DUNGEON_POLISHED_WALL = DECORATIVE_WALL.register("dungeon_polished_wall_corrosive", () -> new WallBlock(Properties.of().strength(2.0F, 5.0F).sound(SoundType.STONE).requiresCorrectToolForDrops()));
    public static final DeferredHolder<Block, Block> CORROSIVE_DUNGEON_STONE_WALL = DECORATIVE_WALL.register("dungeon_stone_wall_corrosive", () -> new WallBlock(Properties.of().strength(2.0F, 5.0F).sound(SoundType.STONE).requiresCorrectToolForDrops()));

    public static final DeferredHolder<Block, Block> CORROSIVE_DUNGEON_BRICK_GATE = DECORATIVE_GATE.register("dungeon_brick1_gate_corrosive", () -> new FenceGateBlock(Properties.of().strength(2.0F, 5.0F).sound(SoundType.STONE).requiresCorrectToolForDrops() , WoodType.OAK ));
    public static final DeferredHolder<Block, Block> CORROSIVE_DUNGEON_POLISHED_GATE = DECORATIVE_GATE.register("dungeon_polished_gate_corrosive", () -> new FenceGateBlock(Properties.of().strength(2.0F, 5.0F).sound(SoundType.STONE).requiresCorrectToolForDrops(), WoodType.OAK));

    public static final DeferredHolder<Block, Block> CORROSIVE_DUNGEON_BRICK_SLAB = DECORATIVE_SLAB.register("dungeon_brick1_slab_corrosive", () -> new SlabBlock(Properties.of().strength(2.0F, 5.0F).sound(SoundType.STONE).requiresCorrectToolForDrops()));
    public static final DeferredHolder<Block, Block> CORROSIVE_DUNGEON_TILE_SLAB = DECORATIVE_SLAB.register("dungeon_tile_slab_corrosive", () -> new SlabBlock(Properties.of().strength(2.0F, 5.0F).sound(SoundType.STONE).requiresCorrectToolForDrops()));
    public static final DeferredHolder<Block, Block> CORROSIVE_DUNGEON_STONE_SLAB = DECORATIVE_SLAB.register("dungeon_stone_slab_corrosive", () -> new SlabBlock(Properties.of().strength(2.0F, 5.0F).sound(SoundType.STONE).requiresCorrectToolForDrops()));
    public static final DeferredHolder<Block, Block> CORROSIVE_DUNGEON_POLISHED_SLAB = DECORATIVE_SLAB.register("dungeon_polished_slab_corrosive", () -> new SlabBlock(Properties.of().strength(2.0F, 5.0F).sound(SoundType.STONE).requiresCorrectToolForDrops()));

    // Destructive
    public static final DeferredHolder<Block, Block> DESTRUCTIVE_DUNGEON_BRICK_1 = DUNGEONBLOCKS.register("dungeon_brick1_destructive", () -> new Block(Properties.of().strength(2.0F, 5.0F).sound(SoundType.STONE).requiresCorrectToolForDrops()));
    public static final DeferredHolder<Block, Block> DESTRUCTIVE_DUNGEON_BRICK_2 = DUNGEONBLOCKS.register("dungeon_brick2_destructive", () -> new Block(Properties.of().strength(2.0F, 5.0F).sound(SoundType.STONE).requiresCorrectToolForDrops()));
    public static final DeferredHolder<Block, Block> DESTRUCTIVE_DUNGEON_BRICK_3 = DUNGEONBLOCKS.register("dungeon_brick3_destructive", () -> new Block(Properties.of().strength(2.0F, 5.0F).sound(SoundType.STONE).requiresCorrectToolForDrops()));

    public static final DeferredHolder<Block, Block> DESTRUCTIVE_DUNGEON_STONE = BLOCKS.register("dungeon_stone_destructive", () -> new Block(Properties.of().strength(2.0F, 5.0F).sound(SoundType.STONE).requiresCorrectToolForDrops()));
    public static final DeferredHolder<Block, Block> DESTRUCTIVE_DUNGEON_EYE = DUNGEONBLOCKS.register("dungeon_eye_destructive", () -> new Block(Properties.of().strength(2.0F, 5.0F).sound(SoundType.STONE).requiresCorrectToolForDrops().lightLevel((state) -> {
        return 15;
    })));
    public static final DeferredHolder<Block, Block> DESTRUCTIVE_DUNGEON_POLISHED_STONE = DUNGEONBLOCKS.register("dungeon_polished_destructive", () -> new Block(Properties.of().strength(2.0F, 5.0F).sound(SoundType.STONE).requiresCorrectToolForDrops()));
    public static final DeferredHolder<Block, Block> DESTRUCTIVE_DUNGEON_TILE = DUNGEONBLOCKS.register("dungeon_tile_destructive", () -> new Block(Properties.of().strength(2.0F, 5.0F).sound(SoundType.STONE).requiresCorrectToolForDrops()));
    public static final DeferredHolder<Block, Block> DESTRUCTIVE_DUNGEON_SMALL_BRICK = DUNGEONBLOCKS.register("dungeon_smallbrick_destructive", () -> new Block(Properties.of().strength(2.0F, 5.0F).sound(SoundType.STONE).requiresCorrectToolForDrops()));
    public static final DeferredHolder<Block, Block> DESTRUCTIVE_DUNGEON_TILE_SPECIAL = DUNGEONBLOCKS.register("dungeon_tilespecial_destructive", () -> new Block(Properties.of().strength(2.0F, 5.0F).sound(SoundType.STONE).requiresCorrectToolForDrops()));

    public static final DeferredHolder<Block, Block> DESTRUCTIVE_HELLFORGED_BLOCK = DUNGEONBLOCKS.register("dungeon_metal_destructive", () -> new Block(Properties.of().strength(5.0F, 6.0F).sound(SoundType.METAL).requiresCorrectToolForDrops()));

    public static final DeferredHolder<Block, Block> DESTRUCTIVE_DUNGEON_PILLAR_CENTER = BLOCKS.register("dungeon_pillar_center_destructive", () -> new RotatedPillarBlock(Properties.of().strength(2.0F, 5.0F).sound(SoundType.STONE).requiresCorrectToolForDrops()));
    public static final DeferredHolder<Block, Block> DESTRUCTIVE_DUNGEON_PILLAR_SPECIAL = BLOCKS.register("dungeon_pillar_special_destructive", () -> new RotatedPillarBlock(Properties.of().strength(2.0F, 5.0F).sound(SoundType.STONE).requiresCorrectToolForDrops()));
    public static final DeferredHolder<Block, Block> DESTRUCTIVE_DUNGEON_PILLAR_CAP = BLOCKS.register("dungeon_pillar_cap_destructive", () -> new BlockPillarCap(Properties.of().strength(2.0F, 5.0F).sound(SoundType.STONE).requiresCorrectToolForDrops()));

    public static final DeferredHolder<Block, Block> DESTRUCTIVE_DUNGEON_BRICK_STAIRS = DECORATIVE_STAIR.register("dungeon_brick1_stairs_destructive", () -> new StairBlock(() -> DESTRUCTIVE_DUNGEON_BRICK_1.get().defaultBlockState(), Properties.of().strength(2.0F, 5.0F).sound(SoundType.STONE).requiresCorrectToolForDrops()));
    public static final DeferredHolder<Block, Block> DESTRUCTIVE_DUNGEON_POLISHED_STAIRS = DECORATIVE_STAIR.register("dungeon_polished_stairs_destructive", () -> new StairBlock(() -> DESTRUCTIVE_DUNGEON_POLISHED_STONE.get().defaultBlockState(), Properties.of().strength(2.0F, 5.0F).sound(SoundType.STONE).requiresCorrectToolForDrops()));
    public static final DeferredHolder<Block, Block> DESTRUCTIVE_DUNGEON_STONE_STAIRS = DECORATIVE_STAIR.register("dungeon_stone_stairs_destructive", () -> new StairBlock(() -> DESTRUCTIVE_DUNGEON_STONE.get().defaultBlockState(), Properties.of().strength(2.0F, 5.0F).sound(SoundType.STONE).requiresCorrectToolForDrops()));

    public static final DeferredHolder<Block, Block> DESTRUCTIVE_DUNGEON_BRICK_WALL = DECORATIVE_WALL.register("dungeon_brick1_wall_destructive", () -> new WallBlock(Properties.of().strength(2.0F, 5.0F).sound(SoundType.STONE).requiresCorrectToolForDrops()));
    public static final DeferredHolder<Block, Block> DESTRUCTIVE_DUNGEON_TILE_WALL = DECORATIVE_WALL.register("dungeon_tile_wall_destructive", () -> new WallBlock(Properties.of().strength(2.0F, 5.0F).sound(SoundType.STONE).requiresCorrectToolForDrops()));
    public static final DeferredHolder<Block, Block> DESTRUCTIVE_DUNGEON_POLISHED_WALL = DECORATIVE_WALL.register("dungeon_polished_wall_destructive", () -> new WallBlock(Properties.of().strength(2.0F, 5.0F).sound(SoundType.STONE).requiresCorrectToolForDrops()));
    public static final DeferredHolder<Block, Block> DESTRUCTIVE_DUNGEON_STONE_WALL = DECORATIVE_WALL.register("dungeon_stone_wall_destructive", () -> new WallBlock(Properties.of().strength(2.0F, 5.0F).sound(SoundType.STONE).requiresCorrectToolForDrops()));

    public static final DeferredHolder<Block, Block> DESTRUCTIVE_DUNGEON_BRICK_GATE = DECORATIVE_GATE.register("dungeon_brick1_gate_destructive", () -> new FenceGateBlock(Properties.of().strength(2.0F, 5.0F).sound(SoundType.STONE).requiresCorrectToolForDrops() , WoodType.OAK ));
    public static final DeferredHolder<Block, Block> DESTRUCTIVE_DUNGEON_POLISHED_GATE = DECORATIVE_GATE.register("dungeon_polished_gate_destructive", () -> new FenceGateBlock(Properties.of().strength(2.0F, 5.0F).sound(SoundType.STONE).requiresCorrectToolForDrops(), WoodType.OAK));

    public static final DeferredHolder<Block, Block> DESTRUCTIVE_DUNGEON_BRICK_SLAB = DECORATIVE_SLAB.register("dungeon_brick1_slab_destructive", () -> new SlabBlock(Properties.of().strength(2.0F, 5.0F).sound(SoundType.STONE).requiresCorrectToolForDrops()));
    public static final DeferredHolder<Block, Block> DESTRUCTIVE_DUNGEON_TILE_SLAB = DECORATIVE_SLAB.register("dungeon_tile_slab_destructive", () -> new SlabBlock(Properties.of().strength(2.0F, 5.0F).sound(SoundType.STONE).requiresCorrectToolForDrops()));
    public static final DeferredHolder<Block, Block> DESTRUCTIVE_DUNGEON_STONE_SLAB = DECORATIVE_SLAB.register("dungeon_stone_slab_destructive", () -> new SlabBlock(Properties.of().strength(2.0F, 5.0F).sound(SoundType.STONE).requiresCorrectToolForDrops()));
    public static final DeferredHolder<Block, Block> DESTRUCTIVE_DUNGEON_POLISHED_SLAB = DECORATIVE_SLAB.register("dungeon_polished_slab_destructive", () -> new SlabBlock(Properties.of().strength(2.0F, 5.0F).sound(SoundType.STONE).requiresCorrectToolForDrops()));

    // Steadfast
    public static final DeferredHolder<Block, Block> STEADFAST_DUNGEON_BRICK_1 = DUNGEONBLOCKS.register("dungeon_brick1_steadfast", () -> new Block(Properties.of().strength(2.0F, 5.0F).sound(SoundType.STONE).requiresCorrectToolForDrops()));
    public static final DeferredHolder<Block, Block> STEADFAST_DUNGEON_BRICK_2 = DUNGEONBLOCKS.register("dungeon_brick2_steadfast", () -> new Block(Properties.of().strength(2.0F, 5.0F).sound(SoundType.STONE).requiresCorrectToolForDrops()));
    public static final DeferredHolder<Block, Block> STEADFAST_DUNGEON_BRICK_3 = DUNGEONBLOCKS.register("dungeon_brick3_steadfast", () -> new Block(Properties.of().strength(2.0F, 5.0F).sound(SoundType.STONE).requiresCorrectToolForDrops()));

    public static final DeferredHolder<Block, Block> STEADFAST_DUNGEON_STONE = BLOCKS.register("dungeon_stone_steadfast", () -> new Block(Properties.of().strength(2.0F, 5.0F).sound(SoundType.STONE).requiresCorrectToolForDrops()));
    public static final DeferredHolder<Block, Block> STEADFAST_DUNGEON_EYE = DUNGEONBLOCKS.register("dungeon_eye_steadfast", () -> new Block(Properties.of().strength(2.0F, 5.0F).sound(SoundType.STONE).requiresCorrectToolForDrops().lightLevel((state) -> {
        return 15;
    })));
    public static final DeferredHolder<Block, Block> STEADFAST_DUNGEON_POLISHED_STONE = DUNGEONBLOCKS.register("dungeon_polished_steadfast", () -> new Block(Properties.of().strength(2.0F, 5.0F).sound(SoundType.STONE).requiresCorrectToolForDrops()));
    public static final DeferredHolder<Block, Block> STEADFAST_DUNGEON_TILE = DUNGEONBLOCKS.register("dungeon_tile_steadfast", () -> new Block(Properties.of().strength(2.0F, 5.0F).sound(SoundType.STONE).requiresCorrectToolForDrops()));
    public static final DeferredHolder<Block, Block> STEADFAST_DUNGEON_SMALL_BRICK = DUNGEONBLOCKS.register("dungeon_smallbrick_steadfast", () -> new Block(Properties.of().strength(2.0F, 5.0F).sound(SoundType.STONE).requiresCorrectToolForDrops()));
    public static final DeferredHolder<Block, Block> STEADFAST_DUNGEON_TILE_SPECIAL = DUNGEONBLOCKS.register("dungeon_tilespecial_steadfast", () -> new Block(Properties.of().strength(2.0F, 5.0F).sound(SoundType.STONE).requiresCorrectToolForDrops()));

    public static final DeferredHolder<Block, Block> STEADFAST_HELLFORGED_BLOCK = DUNGEONBLOCKS.register("dungeon_metal_steadfast", () -> new Block(Properties.of().strength(5.0F, 6.0F).sound(SoundType.METAL).requiresCorrectToolForDrops()));

    public static final DeferredHolder<Block, Block> STEADFAST_DUNGEON_PILLAR_CENTER = BLOCKS.register("dungeon_pillar_center_steadfast", () -> new RotatedPillarBlock(Properties.of().strength(2.0F, 5.0F).sound(SoundType.STONE).requiresCorrectToolForDrops()));
    public static final DeferredHolder<Block, Block> STEADFAST_DUNGEON_PILLAR_SPECIAL = BLOCKS.register("dungeon_pillar_special_steadfast", () -> new RotatedPillarBlock(Properties.of().strength(2.0F, 5.0F).sound(SoundType.STONE).requiresCorrectToolForDrops()));
    public static final DeferredHolder<Block, Block> STEADFAST_DUNGEON_PILLAR_CAP = BLOCKS.register("dungeon_pillar_cap_steadfast", () -> new BlockPillarCap(Properties.of().strength(2.0F, 5.0F).sound(SoundType.STONE).requiresCorrectToolForDrops()));

    public static final DeferredHolder<Block, Block> STEADFAST_DUNGEON_BRICK_STAIRS = DECORATIVE_STAIR.register("dungeon_brick1_stairs_steadfast", () -> new StairBlock(() -> STEADFAST_DUNGEON_BRICK_1.get().defaultBlockState(), Properties.of().strength(2.0F, 5.0F).sound(SoundType.STONE).requiresCorrectToolForDrops()));
    public static final DeferredHolder<Block, Block> STEADFAST_DUNGEON_POLISHED_STAIRS = DECORATIVE_STAIR.register("dungeon_polished_stairs_steadfast", () -> new StairBlock(() -> STEADFAST_DUNGEON_POLISHED_STONE.get().defaultBlockState(), Properties.of().strength(2.0F, 5.0F).sound(SoundType.STONE).requiresCorrectToolForDrops()));
    public static final DeferredHolder<Block, Block> STEADFAST_DUNGEON_STONE_STAIRS = DECORATIVE_STAIR.register("dungeon_stone_stairs_steadfast", () -> new StairBlock(() -> STEADFAST_DUNGEON_STONE.get().defaultBlockState(), Properties.of().strength(2.0F, 5.0F).sound(SoundType.STONE).requiresCorrectToolForDrops()));

    public static final DeferredHolder<Block, Block> STEADFAST_DUNGEON_BRICK_WALL = DECORATIVE_WALL.register("dungeon_brick1_wall_steadfast", () -> new WallBlock(Properties.of().strength(2.0F, 5.0F).sound(SoundType.STONE).requiresCorrectToolForDrops()));
    public static final DeferredHolder<Block, Block> STEADFAST_DUNGEON_TILE_WALL = DECORATIVE_WALL.register("dungeon_tile_wall_steadfast", () -> new WallBlock(Properties.of().strength(2.0F, 5.0F).sound(SoundType.STONE).requiresCorrectToolForDrops()));
    public static final DeferredHolder<Block, Block> STEADFAST_DUNGEON_POLISHED_WALL = DECORATIVE_WALL.register("dungeon_polished_wall_steadfast", () -> new WallBlock(Properties.of().strength(2.0F, 5.0F).sound(SoundType.STONE).requiresCorrectToolForDrops()));
    public static final DeferredHolder<Block, Block> STEADFAST_DUNGEON_STONE_WALL = DECORATIVE_WALL.register("dungeon_stone_wall_steadfast", () -> new WallBlock(Properties.of().strength(2.0F, 5.0F).sound(SoundType.STONE).requiresCorrectToolForDrops()));

    public static final DeferredHolder<Block, Block> STEADFAST_DUNGEON_BRICK_GATE = DECORATIVE_GATE.register("dungeon_brick1_gate_steadfast", () -> new FenceGateBlock(Properties.of().strength(2.0F, 5.0F).sound(SoundType.STONE).requiresCorrectToolForDrops() , WoodType.OAK ));
    public static final DeferredHolder<Block, Block> STEADFAST_DUNGEON_POLISHED_GATE = DECORATIVE_GATE.register("dungeon_polished_gate_steadfast", () -> new FenceGateBlock(Properties.of().strength(2.0F, 5.0F).sound(SoundType.STONE).requiresCorrectToolForDrops(), WoodType.OAK));

    public static final DeferredHolder<Block, Block> STEADFAST_DUNGEON_BRICK_SLAB = DECORATIVE_SLAB.register("dungeon_brick1_slab_steadfast", () -> new SlabBlock(Properties.of().strength(2.0F, 5.0F).sound(SoundType.STONE).requiresCorrectToolForDrops()));
    public static final DeferredHolder<Block, Block> STEADFAST_DUNGEON_TILE_SLAB = DECORATIVE_SLAB.register("dungeon_tile_slab_steadfast", () -> new SlabBlock(Properties.of().strength(2.0F, 5.0F).sound(SoundType.STONE).requiresCorrectToolForDrops()));
    public static final DeferredHolder<Block, Block> STEADFAST_DUNGEON_STONE_SLAB = DECORATIVE_SLAB.register("dungeon_stone_slab_steadfast", () -> new SlabBlock(Properties.of().strength(2.0F, 5.0F).sound(SoundType.STONE).requiresCorrectToolForDrops()));
    public static final DeferredHolder<Block, Block> STEADFAST_DUNGEON_POLISHED_SLAB = DECORATIVE_SLAB.register("dungeon_polished_slab_steadfast", () -> new SlabBlock(Properties.of().strength(2.0F, 5.0F).sound(SoundType.STONE).requiresCorrectToolForDrops()));

    // Vengeful
    public static final DeferredHolder<Block, Block> VENGEFUL_DUNGEON_BRICK_1 = DUNGEONBLOCKS.register("dungeon_brick1_vengeful", () -> new Block(Properties.of().strength(2.0F, 5.0F).sound(SoundType.STONE).requiresCorrectToolForDrops()));
    public static final DeferredHolder<Block, Block> VENGEFUL_DUNGEON_BRICK_2 = DUNGEONBLOCKS.register("dungeon_brick2_vengeful", () -> new Block(Properties.of().strength(2.0F, 5.0F).sound(SoundType.STONE).requiresCorrectToolForDrops()));
    public static final DeferredHolder<Block, Block> VENGEFUL_DUNGEON_BRICK_3 = DUNGEONBLOCKS.register("dungeon_brick3_vengeful", () -> new Block(Properties.of().strength(2.0F, 5.0F).sound(SoundType.STONE).requiresCorrectToolForDrops()));

    public static final DeferredHolder<Block, Block> VENGEFUL_DUNGEON_STONE = BLOCKS.register("dungeon_stone_vengeful", () -> new Block(Properties.of().strength(2.0F, 5.0F).sound(SoundType.STONE).requiresCorrectToolForDrops()));
    public static final DeferredHolder<Block, Block> VENGEFUL_DUNGEON_EYE = DUNGEONBLOCKS.register("dungeon_eye_vengeful", () -> new Block(Properties.of().strength(2.0F, 5.0F).sound(SoundType.STONE).requiresCorrectToolForDrops().lightLevel((state) -> {
        return 15;
    })));
    public static final DeferredHolder<Block, Block> VENGEFUL_DUNGEON_POLISHED_STONE = DUNGEONBLOCKS.register("dungeon_polished_vengeful", () -> new Block(Properties.of().strength(2.0F, 5.0F).sound(SoundType.STONE).requiresCorrectToolForDrops()));
    public static final DeferredHolder<Block, Block> VENGEFUL_DUNGEON_TILE = DUNGEONBLOCKS.register("dungeon_tile_vengeful", () -> new Block(Properties.of().strength(2.0F, 5.0F).sound(SoundType.STONE).requiresCorrectToolForDrops()));
    public static final DeferredHolder<Block, Block> VENGEFUL_DUNGEON_SMALL_BRICK = DUNGEONBLOCKS.register("dungeon_smallbrick_vengeful", () -> new Block(Properties.of().strength(2.0F, 5.0F).sound(SoundType.STONE).requiresCorrectToolForDrops()));
    public static final DeferredHolder<Block, Block> VENGEFUL_DUNGEON_TILE_SPECIAL = DUNGEONBLOCKS.register("dungeon_tilespecial_vengeful", () -> new Block(Properties.of().strength(2.0F, 5.0F).sound(SoundType.STONE).requiresCorrectToolForDrops()));

    public static final DeferredHolder<Block, Block> VENGEFUL_HELLFORGED_BLOCK = DUNGEONBLOCKS.register("dungeon_metal_vengeful", () -> new Block(Properties.of().strength(5.0F, 6.0F).sound(SoundType.METAL).requiresCorrectToolForDrops()));

    public static final DeferredHolder<Block, Block> VENGEFUL_DUNGEON_PILLAR_CENTER = BLOCKS.register("dungeon_pillar_center_vengeful", () -> new RotatedPillarBlock(Properties.of().strength(2.0F, 5.0F).sound(SoundType.STONE).requiresCorrectToolForDrops()));
    public static final DeferredHolder<Block, Block> VENGEFUL_DUNGEON_PILLAR_SPECIAL = BLOCKS.register("dungeon_pillar_special_vengeful", () -> new RotatedPillarBlock(Properties.of().strength(2.0F, 5.0F).sound(SoundType.STONE).requiresCorrectToolForDrops()));
    public static final DeferredHolder<Block, Block> VENGEFUL_DUNGEON_PILLAR_CAP = BLOCKS.register("dungeon_pillar_cap_vengeful", () -> new BlockPillarCap(Properties.of().strength(2.0F, 5.0F).sound(SoundType.STONE).requiresCorrectToolForDrops()));

    public static final DeferredHolder<Block, Block> VENGEFUL_DUNGEON_BRICK_STAIRS = DECORATIVE_STAIR.register("dungeon_brick1_stairs_vengeful", () -> new StairBlock(() -> VENGEFUL_DUNGEON_BRICK_1.get().defaultBlockState(), Properties.of().strength(2.0F, 5.0F).sound(SoundType.STONE).requiresCorrectToolForDrops()));
    public static final DeferredHolder<Block, Block> VENGEFUL_DUNGEON_POLISHED_STAIRS = DECORATIVE_STAIR.register("dungeon_polished_stairs_vengeful", () -> new StairBlock(() -> VENGEFUL_DUNGEON_POLISHED_STONE.get().defaultBlockState(), Properties.of().strength(2.0F, 5.0F).sound(SoundType.STONE).requiresCorrectToolForDrops()));
    public static final DeferredHolder<Block, Block> VENGEFUL_DUNGEON_STONE_STAIRS = DECORATIVE_STAIR.register("dungeon_stone_stairs_vengeful", () -> new StairBlock(() -> VENGEFUL_DUNGEON_STONE.get().defaultBlockState(), Properties.of().strength(2.0F, 5.0F).sound(SoundType.STONE).requiresCorrectToolForDrops()));

    public static final DeferredHolder<Block, Block> VENGEFUL_DUNGEON_BRICK_WALL = DECORATIVE_WALL.register("dungeon_brick1_wall_vengeful", () -> new WallBlock(Properties.of().strength(2.0F, 5.0F).sound(SoundType.STONE).requiresCorrectToolForDrops()));
    public static final DeferredHolder<Block, Block> VENGEFUL_DUNGEON_TILE_WALL = DECORATIVE_WALL.register("dungeon_tile_wall_vengeful", () -> new WallBlock(Properties.of().strength(2.0F, 5.0F).sound(SoundType.STONE).requiresCorrectToolForDrops()));
    public static final DeferredHolder<Block, Block> VENGEFUL_DUNGEON_POLISHED_WALL = DECORATIVE_WALL.register("dungeon_polished_wall_vengeful", () -> new WallBlock(Properties.of().strength(2.0F, 5.0F).sound(SoundType.STONE).requiresCorrectToolForDrops()));
    public static final DeferredHolder<Block, Block> VENGEFUL_DUNGEON_STONE_WALL = DECORATIVE_WALL.register("dungeon_stone_wall_vengeful", () -> new WallBlock(Properties.of().strength(2.0F, 5.0F).sound(SoundType.STONE).requiresCorrectToolForDrops()));

    public static final DeferredHolder<Block, Block> VENGEFUL_DUNGEON_BRICK_GATE = DECORATIVE_GATE.register("dungeon_brick1_gate_vengeful", () -> new FenceGateBlock(Properties.of().strength(2.0F, 5.0F).sound(SoundType.STONE).requiresCorrectToolForDrops() , WoodType.OAK ));
    public static final DeferredHolder<Block, Block> VENGEFUL_DUNGEON_POLISHED_GATE = DECORATIVE_GATE.register("dungeon_polished_gate_vengeful", () -> new FenceGateBlock(Properties.of().strength(2.0F, 5.0F).sound(SoundType.STONE).requiresCorrectToolForDrops(), WoodType.OAK));

    public static final DeferredHolder<Block, Block> VENGEFUL_DUNGEON_BRICK_SLAB = DECORATIVE_SLAB.register("dungeon_brick1_slab_vengeful", () -> new SlabBlock(Properties.of().strength(2.0F, 5.0F).sound(SoundType.STONE).requiresCorrectToolForDrops()));
    public static final DeferredHolder<Block, Block> VENGEFUL_DUNGEON_TILE_SLAB = DECORATIVE_SLAB.register("dungeon_tile_slab_vengeful", () -> new SlabBlock(Properties.of().strength(2.0F, 5.0F).sound(SoundType.STONE).requiresCorrectToolForDrops()));
    public static final DeferredHolder<Block, Block> VENGEFUL_DUNGEON_STONE_SLAB = DECORATIVE_SLAB.register("dungeon_stone_slab_vengeful", () -> new SlabBlock(Properties.of().strength(2.0F, 5.0F).sound(SoundType.STONE).requiresCorrectToolForDrops()));
    public static final DeferredHolder<Block, Block> VENGEFUL_DUNGEON_POLISHED_SLAB = DECORATIVE_SLAB.register("dungeon_polished_slab_vengeful", () -> new SlabBlock(Properties.of().strength(2.0F, 5.0F).sound(SoundType.STONE).requiresCorrectToolForDrops()));

    // End decorative

    public static final DeferredHolder<Block, Block> DUNGEON_CRACKED_BRICK_1 = DUNGEONBLOCKS.register("dungeon_regular_cracked_brick1", () -> new Block(Properties.of().strength(2.0F, 5.0F).sound(SoundType.STONE).requiresCorrectToolForDrops()));
	public static final DeferredHolder<Block, Block> DUNGEON_GLOWING_CRACKED_BRICK_1 = DUNGEONBLOCKS.register("dungeon_cracked_brick1", () -> new Block(Properties.of().strength(2.0F, 5.0F).sound(SoundType.STONE).requiresCorrectToolForDrops()));

	public static final DeferredHolder<Block, Block> DUNGEON_CONTROLLER = BLOCKS.register("dungeon_controller", () -> new BlockDungeonController());
	public static final DeferredHolder<Block, Block> DUNGEON_SEAL = BLOCKS.register("dungeon_seal", () -> new BlockDungeonSeal());
	public static final DeferredHolder<Block, Block> SPECIAL_DUNGEON_SEAL = BLOCKS.register("special_dungeon_seal", () -> new BlockSpecialDungeonSeal());
	public static final DeferredHolder<Block, Block> SPIKES = BLOCKS.register("spikes", () -> new BlockSpikes(Properties.of().strength(2.0F, 5.0F).sound(SoundType.CHAIN).noOcclusion().noCollission().requiresCorrectToolForDrops()));
	public static final DeferredHolder<Block, Block> DUNGEON_SPIKE_TRAP = BLOCKS.register("dungeon_spike_trap", () -> new BlockSpikeTrap(Properties.of().strength(2.0F, 5.0F).sound(SoundType.STONE).requiresCorrectToolForDrops()));

	public static final DeferredHolder<Block, Block> NETHER_SOIL = BLOCKS.register("nether_soil", () -> new BlockNetherrackSoil(Properties.of().strength(0.4F, 0.4F).sound(SoundType.NETHERRACK).randomTicks()));

	public static final DeferredHolder<Block, Block> GROWING_DOUBT = BLOCKS.register("creeping_doubt", () -> new BlockGrowingDoubt(Properties.of().noCollission().randomTicks().instabreak().sound(SoundType.CROP)));
	public static final DeferredHolder<Block, Block> WEAK_TAU = BLOCKS.register("weak_tau", () -> new BlockTau(Properties.of().noCollission().randomTicks().instabreak().sound(SoundType.CROP), false));
	public static final DeferredHolder<Block, Block> STRONG_TAU = BLOCKS.register("strong_tau", () -> new BlockTau(Properties.of().noCollission().randomTicks().instabreak().sound(SoundType.CROP), true));

	public static final DeferredHolder<Block, Block> INVERSION_PILLAR = BLOCKS.register("inversion_pillar", () -> new BlockInversionPillar(Properties.of().strength(100.0F, 500000.0F).sound(SoundType.STONE).requiresCorrectToolForDrops().isViewBlocking(BloodMagicBlocks::isntSolid).noOcclusion().isRedstoneConductor(BloodMagicBlocks::isntSolid)));
	public static final DeferredHolder<Block, Block> INVERSION_PILLAR_CAP = BLOCKS.register("inversion_pillar_cap", () -> new BlockInversionPillarEnd(Properties.of().strength(2.0F, 5.0F).sound(SoundType.STONE).requiresCorrectToolForDrops()));

	private static boolean isntSolid(BlockState state, BlockGetter reader, BlockPos pos)
	{
		return false;
	}

	public static final DeferredHolder<Block, Block> SHAPED_CHARGE = BLOCKS.register("shaped_charge", () -> new BlockShapedExplosive(2, Properties.of().strength(2.0F, 6.0F).sound(SoundType.METAL).requiresCorrectToolForDrops()));
	public static final DeferredHolder<Block, Block> DEFORESTER_CHARGE = BLOCKS.register("deforester_charge", () -> new BlockDeforesterCharge(64 * 2, Properties.of().strength(2.0F, 6.0F).sound(SoundType.METAL).requiresCorrectToolForDrops()));
	public static final DeferredHolder<Block, Block> VEINMINE_CHARGE = BLOCKS.register("veinmine_charge", () -> new BlockVeinMineCharge(64 * 2, Properties.of().strength(2.0F, 6.0F).sound(SoundType.METAL).requiresCorrectToolForDrops()));
	public static final DeferredHolder<Block, Block> FUNGAL_CHARGE = BLOCKS.register("fungal_charge", () -> new BlockFungalCharge(64 * 2, Properties.of().strength(2.0F, 6.0F).sound(SoundType.METAL).requiresCorrectToolForDrops()));

	public static final DeferredHolder<Block, Block> AUG_SHAPED_CHARGE = BLOCKS.register("aug_shaped_charge", () -> new BlockShapedExplosive(3, Properties.of().strength(2.0F, 6.0F).sound(SoundType.METAL).requiresCorrectToolForDrops()));
	public static final DeferredHolder<Block, Block> DEFORESTER_CHARGE_2 = BLOCKS.register("deforester_charge_2", () -> new BlockDeforesterCharge(64 * 8, Properties.of().strength(2.0F, 6.0F).sound(SoundType.METAL).requiresCorrectToolForDrops()));
	public static final DeferredHolder<Block, Block> VEINMINE_CHARGE_2 = BLOCKS.register("veinmine_charge_2", () -> new BlockVeinMineCharge(64 * 8, Properties.of().strength(2.0F, 6.0F).sound(SoundType.METAL).requiresCorrectToolForDrops()));
	public static final DeferredHolder<Block, Block> FUNGAL_CHARGE_2 = BLOCKS.register("fungal_charge_2", () -> new BlockFungalCharge(64 * 8, Properties.of().strength(2.0F, 6.0F).sound(SoundType.METAL).requiresCorrectToolForDrops()));

	public static final DeferredHolder<Block, Block> SHAPED_CHARGE_DEEP = BLOCKS.register("shaped_charge_deep", () -> new BlockRectangularShapedExplosive(2, 20, Properties.of().strength(2.0F, 6.0F).sound(SoundType.METAL).requiresCorrectToolForDrops()));

	//
////	private static <T extends Block> DeferredHolder<?, T> register(String name, Supplier<? extends T> sup, Function<DeferredHolder<?, T>, Supplier<? extends Item>> itemCreator) 
////	{
////	    DeferredHolder<?, T> ret = registerNoItem(name, sup);
////	    ITEMS.register(name, itemCreator.apply(ret));
////	    return ret;
////	}
//	
//	private static <T extends Block> DeferredHolder<?, T> register(String name, Supplier<? extends T> sup, Function<DeferredHolder<?, T>, Supplier<? extends Item>> itemCreator)
//	{
//		DeferredHolder<?, T> ret = registerNoItem(name, sup);
//	    ITEMS.register(name, itemCreator.apply(ret));
//	    return ret;
//	}
//
//	private static <T extends Block> DeferredHolder<?, T> registerNoItem(String name, Supplier<? extends T> sup) 
//	{
//	    return BLOCKS.register(name, sup);
//	}

//	  private static Supplier<BlockItem> item(final DeferredHolder<?, ? extends Block> block, final Supplier<Callable<ItemStackTileEntityRenderer>> renderMethod) 
//	  {
//	    return () -> new BlockItem(block.get(), new Item.Properties().group(IronChests.IRONCHESTS_ITEM_GROUP).setISTER(renderMethod));
//	  }
}
