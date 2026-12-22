package wayoftime.bloodmagic.common.registries;

import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.ArmorMaterial;
import net.minecraft.world.item.ArmorMaterials;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import wayoftime.bloodmagic.BloodMagic;

import java.util.List;

public class BloodMagicArmorMaterials
{
	public static final DeferredRegister<ArmorMaterial> ARMOR_MATERIALS = DeferredRegister.create(Registries.ARMOR_MATERIAL, BloodMagic.MODID);

	/** Protects like iron; how long it lasts is set on the items. */
	public static final DeferredHolder<ArmorMaterial, ArmorMaterial> LIVING = ARMOR_MATERIALS.register("livingarmour", () -> {
		ArmorMaterial iron = ArmorMaterials.IRON.value();
		return new ArmorMaterial(iron.defense(), iron.enchantmentValue(), iron.equipSound(), iron.repairIngredient(), List.of(new ArmorMaterial.Layer(BloodMagic.rl("livingarmour"))), iron.toughness(), iron.knockbackResistance());
	});
}
