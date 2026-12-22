package wayoftime.bloodmagic.util.helper;

import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;

import java.util.function.Consumer;

/**
 * The mod's per-stack data, kept under the same keys as before in the vanilla
 * custom data component.
 * <p>
 * Component values are shared between copies of a stack, so the tag must never
 * be changed in place: {@link #read} hands out a copy, and every change goes
 * through one of the writers here.
 */
public final class NBTHelper
{
	private NBTHelper()
	{
	}

	/**
	 * @return a copy of the stack's data, empty when it has none. Changing it
	 *         changes nothing on the stack until it is given to {@link #setTag}.
	 */
	public static CompoundTag read(ItemStack stack)
	{
		return stack.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY).copyTag();
	}

	public static boolean hasTag(ItemStack stack)
	{
		return !stack.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY).isEmpty();
	}

	public static void setTag(ItemStack stack, CompoundTag tag)
	{
		if (stack.isEmpty())
			return;
		if (tag == null || tag.isEmpty())
		{
			stack.remove(DataComponents.CUSTOM_DATA);
			return;
		}

		// A new component is sent to the client even when it says the same, and some
		// items write their values every tick.
		CustomData data = CustomData.of(tag);
		if (!data.equals(stack.get(DataComponents.CUSTOM_DATA)))
			stack.set(DataComponents.CUSTOM_DATA, data);
	}

	public static void update(ItemStack stack, Consumer<CompoundTag> change)
	{
		CompoundTag tag = read(stack);
		change.accept(tag);
		setTag(stack, tag);
	}

	public static void put(ItemStack stack, String key, Tag value)
	{
		update(stack, tag -> tag.put(key, value));
	}

	public static void remove(ItemStack stack, String key)
	{
		update(stack, tag -> tag.remove(key));
	}

	public static void putInt(ItemStack stack, String key, int value)
	{
		update(stack, tag -> tag.putInt(key, value));
	}

	public static void putLong(ItemStack stack, String key, long value)
	{
		update(stack, tag -> tag.putLong(key, value));
	}

	public static void putDouble(ItemStack stack, String key, double value)
	{
		update(stack, tag -> tag.putDouble(key, value));
	}

	public static void putFloat(ItemStack stack, String key, float value)
	{
		update(stack, tag -> tag.putFloat(key, value));
	}

	public static void putBoolean(ItemStack stack, String key, boolean value)
	{
		update(stack, tag -> tag.putBoolean(key, value));
	}

	public static void putString(ItemStack stack, String key, String value)
	{
		update(stack, tag -> tag.putString(key, value));
	}
}
