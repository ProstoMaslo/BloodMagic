package wayoftime.bloodmagic.compat;

import wayoftime.bloodmagic.BloodMagic;
import net.minecraft.resources.ResourceLocation;

import net.minecraft.core.NonNullList;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.items.IItemHandlerModifiable;
import top.theillusivec4.curios.api.CuriosApi;
import top.theillusivec4.curios.api.type.capability.ICuriosItemHandler;
import top.theillusivec4.curios.api.type.inventory.ICurioStacksHandler;
import wayoftime.bloodmagic.core.LivingArmorRegistrar;
import wayoftime.bloodmagic.core.living.LivingStats;
import wayoftime.bloodmagic.core.living.LivingUtil;
import wayoftime.bloodmagic.impl.BloodMagicAPI;
import java.util.Map;
import java.util.Optional;

public class CuriosCompat
{
	private static final ResourceLocation SLOT_MODIFIER = BloodMagic.rl("living_armour_sockets");

	public void registerInventory()
	{
		BloodMagicAPI.INSTANCE.registerInventoryProvider("curiosInventory", player -> getCuriosInventory(player));
		BloodMagicAPI.INSTANCE.registerActiveInventoryProvider("curiosInventory");
	}

	public NonNullList<ItemStack> getCuriosInventory(Player player)
	{
		Optional<ICuriosItemHandler> curioInv = CuriosApi.getCuriosInventory(player);
		if (curioInv.isEmpty()) {
			return NonNullList.create();
		}
		IItemHandlerModifiable itemHandler = curioInv.get().getEquippedCurios();
		NonNullList<ItemStack> inventory = NonNullList.create();
		for (int i = 0; i < itemHandler.getSlots(); i++)
		{
			inventory.add(itemHandler.getStackInSlot(i));
		}
		return inventory;
	}

	public int recalculateCuriosSlots(Player player)
	{
		Optional<ICuriosItemHandler> curioInv = CuriosApi.getCuriosInventory(player);
		if (curioInv.isEmpty()) {
			return 0;
		}
		ICurioStacksHandler livingArmourSockets = curioInv.get().getCurios().get("living_armour_socket");
		if (livingArmourSockets == null) {
			return 0;
		}
		if (LivingUtil.hasFullSet(player))
		{
			LivingStats stats = LivingStats.fromPlayer(player);
			int curiosLevel = (stats != null) ? stats.getLevel(LivingArmorRegistrar.UPGRADE_CURIOS_SOCKET.get().getKey()) : 0;
			livingArmourSockets.removeModifier(SLOT_MODIFIER);
			if (curiosLevel != 0)
			{
				livingArmourSockets.addTransientModifier(new AttributeModifier(SLOT_MODIFIER, Double.valueOf(LivingArmorRegistrar.UPGRADE_CURIOS_SOCKET.get().getBonusValue("slots", curiosLevel).intValue()), AttributeModifier.Operation.ADD_VALUE));
			}
			return curiosLevel;
		} else
		{
			livingArmourSockets.removeModifier(SLOT_MODIFIER);
			return 0;
		}
	}
}
