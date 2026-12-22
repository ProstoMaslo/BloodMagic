package wayoftime.bloodmagic.util;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import org.junit.jupiter.api.Test;
import wayoftime.bloodmagic.core.data.Binding;
import wayoftime.bloodmagic.util.helper.BindableHelper;
import wayoftime.bloodmagic.util.helper.NBTHelper;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

class BindingTest
{
	private final ItemStack stack = new ItemStack(Items.STICK);

	@Test
	void remembersTheOwner()
	{
		UUID owner = UUID.randomUUID();
		BindableHelper.applyBinding(stack, new Binding(owner, "Steve"));
		assertEquals(owner, Binding.fromStack(stack).getOwnerId());
		assertEquals("Steve", Binding.fromStack(stack).getOwnerName());
	}

	@Test
	void anUnboundItemHasNoOwner()
	{
		assertNull(Binding.fromStack(stack));
	}

	/** A half-written binding used to crash whoever held the item. */
	@Test
	void aDamagedBindingCountsAsNone()
	{
		CompoundTag damaged = new CompoundTag();
		damaged.putString("name", "Steve");
		NBTHelper.put(stack, "binding", damaged);
		assertNull(Binding.fromStack(stack));
	}

	@Test
	void aNamelessOwnerIsStillAnOwner()
	{
		UUID owner = UUID.randomUUID();
		BindableHelper.applyBinding(stack, new Binding(owner, null));
		assertEquals(owner, Binding.fromStack(stack).getOwnerId());
	}
}
