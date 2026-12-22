package wayoftime.bloodmagic.client.screens;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import wayoftime.bloodmagic.BloodMagic;

public abstract class ScreenBase<T extends AbstractContainerMenu> extends AbstractContainerScreen<T>
{
	private static final ResourceLocation background = BloodMagic.rl("textures/gui/soulforge.png");

	public final T container;

	public ScreenBase(T container, Inventory playerInventory, Component title)
	{
		super(container, playerInventory, title);
		this.container = container;
	}

	public ResourceLocation getBackground()
	{
		return background;
	}


	@Override
	public void render(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTicks)
	{
		super.render(guiGraphics, mouseX, mouseY, partialTicks);

		this.renderTooltip(guiGraphics, mouseX, mouseY); // @mcp: renderTooltip = renderHoveredToolTip
	}

	@Override
	public void init()
	{
		super.init();
	}

	@Override
	protected void renderBg(GuiGraphics guiGraphics, float partialTicks, int mouseX, int mouseY)
	{

	}

	protected static Component getTrans(String key, Object... args)
	{
		return Component.translatable(BloodMagic.MODID + "." + key, args);
	}
}
