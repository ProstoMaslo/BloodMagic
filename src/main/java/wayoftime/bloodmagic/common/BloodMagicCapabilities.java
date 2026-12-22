package wayoftime.bloodmagic.common;

import net.minecraft.world.level.block.entity.BlockEntityType;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import wayoftime.bloodmagic.common.tile.BloodMagicTileEntities;
import wayoftime.bloodmagic.common.tile.TileInventory;

import java.util.List;

/**
 * Which blocks pipes and other mods may move items and fluids through.
 */
public final class BloodMagicCapabilities
{
	private BloodMagicCapabilities()
	{
	}

	public static void register(RegisterCapabilitiesEvent event)
	{
		List<BlockEntityType<? extends TileInventory>> inventories = List.of(
				BloodMagicTileEntities.ALTAR_TYPE.get(),
				BloodMagicTileEntities.ALCHEMY_ARRAY_TYPE.get(),
				BloodMagicTileEntities.SOUL_FORGE_TYPE.get(),
				BloodMagicTileEntities.ARC_TYPE.get(),
				BloodMagicTileEntities.ALCHEMY_TABLE_TYPE.get(),
				BloodMagicTileEntities.DEMON_CRUCIBLE_TYPE.get(),
				BloodMagicTileEntities.INCENSE_ALTAR_TYPE.get(),
				BloodMagicTileEntities.MIMIC_TYPE.get(),
				BloodMagicTileEntities.TELEPOSER_TYPE.get());
		for (BlockEntityType<? extends TileInventory> type : inventories)
			event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, type, TileInventory::getItemHandler);

		event.registerBlockEntity(Capabilities.FluidHandler.BLOCK, BloodMagicTileEntities.ALTAR_TYPE.get(), (tile, side) -> tile.getFluidHandler());
		event.registerBlockEntity(Capabilities.FluidHandler.BLOCK, BloodMagicTileEntities.ARC_TYPE.get(), (tile, side) -> tile);
	}
}
