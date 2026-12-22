package wayoftime.bloodmagic.common;

import com.mojang.serialization.Codec;
import net.minecraft.nbt.CompoundTag;
import net.neoforged.neoforge.attachment.AttachmentType;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;
import wayoftime.bloodmagic.BloodMagic;
import wayoftime.bloodmagic.will.DemonWillHolder;

public final class BloodMagicAttachments
{
	public static final DeferredRegister<AttachmentType<?>> ATTACHMENT_TYPES = DeferredRegister.create(NeoForgeRegistries.Keys.ATTACHMENT_TYPES, BloodMagic.MODID);

	private static final Codec<DemonWillHolder> WILL_CODEC = CompoundTag.CODEC.xmap(tag -> {
		DemonWillHolder will = new DemonWillHolder();
		will.readFromNBT(tag, "will");
		return will;
	}, will -> {
		CompoundTag tag = new CompoundTag();
		will.writeToNBT(tag, "will");
		return tag;
	});

	/** The demon will in the aura of a chunk. */
	public static final DeferredHolder<AttachmentType<?>, AttachmentType<DemonWillHolder>> DEMON_WILL = ATTACHMENT_TYPES.register("demon_will", () -> AttachmentType.builder(() -> new DemonWillHolder()).serialize(WILL_CODEC, will -> !will.willMap.isEmpty()).build());

	private BloodMagicAttachments()
	{
	}
}
