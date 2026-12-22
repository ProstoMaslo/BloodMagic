package wayoftime.bloodmagic.core.data;

import wayoftime.bloodmagic.util.helper.NBTHelper;

import java.util.UUID;

import javax.annotation.Nullable;

import net.minecraft.world.item.ItemStack;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;

public class Binding
{
	private UUID uuid;
	private String name;

	public Binding(UUID uuid, String name)
	{
		this.uuid = uuid;
		this.name = name;
	}

	private Binding()
	{
		// No-op
	}

	public CompoundTag serializeNBT()
	{
		CompoundTag tag = new CompoundTag();
//		tag.put("id", NBTUtil.writeUniqueId(uuid));
		tag.putUUID("id", uuid);
		tag.putString("name", name == null ? "" : name);
		return tag;
	}

	public void deserializeNBT(CompoundTag nbt)
	{
		this.uuid = nbt.getUUID("id");
		this.name = nbt.getString("name");
	}

	public UUID getOwnerId()
	{
		return uuid;
	}

	public Binding setOwnerId(UUID uuid)
	{
		this.uuid = uuid;
		return this;
	}

	public String getOwnerName()
	{
		return name;
	}

	public Binding setOwnerName(String name)
	{
		this.name = name;
		return this;
	}

	@Nullable
	public static Binding fromStack(ItemStack stack)
	{
		if (!NBTHelper.hasTag(stack)) // Definitely hasn't been bound yet.
			return null;

		Tag bindingTag = NBTHelper.read(stack).get("binding");
		if (!(bindingTag instanceof CompoundTag data) || !data.hasUUID("id")) // Make sure it's both a tag compound and that it has actual
															// data.
			return null;

		Binding binding = new Binding();
		binding.deserializeNBT(data);
		return binding;
	}

	@Override
	public String toString()
	{
		return "Binding{" + "uuid=" + uuid + ", name='" + name + '\'' + '}';
	}
}