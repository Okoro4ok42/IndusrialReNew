package com.okoro4ok.ir.client.gui;

import com.okoro4ok.ir.IndustrialReNew;
import com.okoro4ok.ir.world.inventory.SewingTableMenu;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Inventory;

/**
 * Client container screen for the Sewing Table using the artist's 176x188 sewing_table_gui.png layout.
 * Renders left-to-right progress over the spool + horizontal needle sprite (39x19) leading into the output slot.
 */
public class SewingTableScreen extends AbstractContainerScreen<SewingTableMenu> {
	private static final Identifier TEXTURE = IndustrialReNew.id("textures/gui/container/sewing_table.png");
	private static final int GUI_WIDTH = 176;
	private static final int GUI_HEIGHT = 188;

	// Exact coordinates of the filled spool + horizontal needle progress indicator
	private static final int PROGRESS_DST_X = 95;
	private static final int PROGRESS_DST_Y = 62;
	private static final float PROGRESS_SRC_U = 179.0F;
	private static final float PROGRESS_SRC_V = 7.0F;
	private static final int PROGRESS_W = 39;
	private static final int PROGRESS_H = 19;

	public SewingTableScreen(final SewingTableMenu menu, final Inventory playerInventory, final Component title) {
		super(menu, playerInventory, title, GUI_WIDTH, GUI_HEIGHT);
	}

	@Override
	public void extractBackground(final GuiGraphicsExtractor graphics, final int mouseX, final int mouseY, final float a) {
		super.extractBackground(graphics, mouseX, mouseY, a);
		int xo = this.leftPos;
		int yo = this.topPos;
		graphics.blit(RenderPipelines.GUI_TEXTURED, TEXTURE, xo, yo, 0.0F, 0.0F, this.imageWidth, this.imageHeight, 256, 256);

		int progress = this.menu.getProgress();
		if (progress > 0) {
			int maxProgress = this.menu.getMaxProgress();
			int fillWidth = Math.min(PROGRESS_W, Math.round((float) PROGRESS_W * (float) progress / (float) maxProgress));
			if (fillWidth > 0) {
				graphics.blit(
					RenderPipelines.GUI_TEXTURED,
					TEXTURE,
					xo + PROGRESS_DST_X,
					yo + PROGRESS_DST_Y,
					PROGRESS_SRC_U,
					PROGRESS_SRC_V,
					fillWidth,
					PROGRESS_H,
					256,
					256
				);
			}
		}
	}

	@Override
	protected void extractLabels(final GuiGraphicsExtractor graphics, final int xm, final int ym) {
		// Custom cloth-patch frame fills the upper area cleanly; omit vanilla text labels to avoid overlap.
	}
}
