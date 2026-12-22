package wayoftime.bloodmagic.recipe;

import net.minecraft.core.HolderLookup;


import net.minecraft.util.GsonHelper;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.*;
import net.minecraft.world.level.Level;
import wayoftime.bloodmagic.BloodMagic;
import wayoftime.bloodmagic.anointment.AnointmentData;
import wayoftime.bloodmagic.anointment.AnointmentHolder;
import wayoftime.bloodmagic.common.item.ItemAnointmentProvider;
import wayoftime.bloodmagic.common.item.ItemBowAnointmentProvider;
import wayoftime.bloodmagic.common.registries.BloodMagicRecipeSerializers;
import wayoftime.bloodmagic.core.AnointmentRegistrar;

public class RecipeAnointmentApply implements SmithingRecipe {
    @Override
    public boolean isTemplateIngredient(ItemStack stack) {
        return stack.getItem() instanceof ItemAnointmentProvider;
    }

    @Override
    public boolean isBaseIngredient(ItemStack stack) {
        return ItemAnointmentProvider.isItemSword(stack)
                || ItemAnointmentProvider.isItemTool(stack)
                || ItemBowAnointmentProvider.isItemBow(stack)
                || ItemBowAnointmentProvider.isItemCrossbow(stack);
    }

    @Override
    public boolean isAdditionIngredient(ItemStack stack) {
        return false;
    }

    @Override
    public boolean matches(SmithingRecipeInput container, Level level) {
        // 0 Template, 1 Base, 2 Extra
        ItemStack anointmentStack = container.getItem(0);
        ItemStack toolStack = container.getItem(1);
        if (anointmentStack.getItem() instanceof ItemAnointmentProvider toolProvider) {
            return toolProvider.isItemValidForApplication(toolStack);
        }

        return false;
    }

    @Override
    public ItemStack assemble(SmithingRecipeInput container, HolderLookup.Provider registries) {
        // 0 Template, 1 Base, 2 Extra
        ItemAnointmentProvider anointmentStack = (ItemAnointmentProvider) container.getItem(0).getItem();
        ItemStack weaponStack = container.getItem(1).copy();

        AnointmentHolder holder = AnointmentHolder.fromItemStack(weaponStack);
        if (holder == null)
        {
            holder = new AnointmentHolder();
        }

        if (holder.applyAnointment(weaponStack, AnointmentRegistrar.ANOINTMENT_MAP.get(anointmentStack.anointRL), new AnointmentData(anointmentStack.level, 0, anointmentStack.maxDamage)))
        {
            holder.toItemStack(weaponStack);
            return weaponStack;
        }

        return ItemStack.EMPTY;
    }

    @Override
    public ItemStack getResultItem(HolderLookup.Provider registries) {
        return ItemStack.EMPTY;
    }

    @Override
    public RecipeSerializer<?> getSerializer() {
        return BloodMagicRecipeSerializers.ANOINTMENT_APPLY.getRecipeSerializer();
    }
}
