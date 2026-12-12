package com.okoro4ok.ir.client.gui;

import com.okoro4ok.ir.IndustrialReNew;
import com.okoro4ok.ir.world.inventory.CrucibleMenu;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Inventory;

/**
 * Client container screen for the Crucible using the artist's 176x188 melting_pot_gui.png layout.
 */
public class CrucibleScreen extends AbstractContainerScreen<CrucibleMenu> {
	private static final Identifier TEXTURE = IndustrialReNew.id("textures/gui/container/crucible.png");
	private static final Identifier BUBBLES_INTRO_TEXTURE = IndustrialReNew.id("textures/gui/container/crucible_bubbles_intro.png");
	private static final Identifier BUBBLES_TEXTURE = IndustrialReNew.id("textures/gui/container/crucible_bubbles.png");
	private static final int GUI_WIDTH = 176;
	private static final int GUI_HEIGHT = 188;
	private static final int SLOT_BG_COLOR = 0xFF8B8B8B;

	// Animated bubbles strips: 32-frame rising intro (64x1536) transitioning seamlessly into 80-frame loop (64x3840)
	private static final int BUBBLE_X = 53;
	private static final int BUBBLE_Y = 51;
	private static final int BUBBLE_W = 64;
	private static final int BUBBLE_H = 48;
	private static final int BUBBLE_INTRO_FRAME_COUNT = 32;
	private static final int BUBBLE_INTRO_STRIP_HEIGHT = BUBBLE_H * BUBBLE_INTRO_FRAME_COUNT;
	private static final int BUBBLE_LOOP_FRAME_COUNT = 80;
	private static final int BUBBLE_LOOP_STRIP_HEIGHT = BUBBLE_H * BUBBLE_LOOP_FRAME_COUNT;
	private static final long BUBBLE_FRAME_MS = 50L;
	private static final long SMELT_IDLE_GRACE_MS = 250L;

	// Exact pixel coordinates of the 4 droplet progress indicators: {dstX, dstY, srcU, srcV, width, height}
	private static final int[][] DROPLETS = {
		{42, 33, 181, 33, 12, 12},
		{67, 30, 204, 30, 7, 13},
		{94, 30, 225, 30, 7, 13},
		{113, 33, 242, 33, 12, 12}
	};

	private long smeltAnimStartMs = -1L;
	private long lastActiveSmeltMs = -1L;

	public CrucibleScreen(final CrucibleMenu menu, final Inventory playerInventory, final Component title) {
		super(menu, playerInventory, title, GUI_WIDTH, GUI_HEIGHT);
	}

	@Override
	public void extractBackground(final GuiGraphicsExtractor graphics, final int mouseX, final int mouseY, final float a) {
		super.extractBackground(graphics, mouseX, mouseY, a);
		int xo = this.leftPos;
		int yo = this.topPos;
		graphics.blit(RenderPipelines.GUI_TEXTURED, TEXTURE, xo, yo, 0.0F, 0.0F, this.imageWidth, this.imageHeight, 256, 256);

		// Hide baked-in slot ghost icons (ingot / ingot / plate / dust) whenever an input slot is occupied.
		for (int i = 0; i < CrucibleMenu.INPUT_SLOT_COUNT; i++) {
			if (this.menu.hasInput(i)) {
				int sx = xo + CrucibleMenu.INPUT_SLOT_X[i];
				int sy = yo + CrucibleMenu.INPUT_SLOT_Y;
				graphics.fill(sx, sy, sx + 16, sy + 16, SLOT_BG_COLOR);
			}
		}

		// Render bottom-to-top bubble rising intro followed by the seamless 80-frame boiling loop while smelting.
		long nowMs = System.currentTimeMillis();
		int progress = this.menu.getProgress();
		if (progress > 0) {
			if (this.smeltAnimStartMs < 0L || (this.lastActiveSmeltMs >= 0L && nowMs - this.lastActiveSmeltMs > SMELT_IDLE_GRACE_MS)) {
				// Anchor start time to current progress ticks if opened mid-smelt, or 0 at fresh smelt start.
				this.smeltAnimStartMs = nowMs - (long) Math.max(0, progress - 1) * BUBBLE_FRAME_MS;
			}
			this.lastActiveSmeltMs = nowMs;

			long totalFrame = Math.max(0L, (nowMs - this.smeltAnimStartMs) / BUBBLE_FRAME_MS);
			if (totalFrame < BUBBLE_INTRO_FRAME_COUNT) {
				graphics.blit(
					RenderPipelines.GUI_TEXTURED,
					BUBBLES_INTRO_TEXTURE,
					xo + BUBBLE_X,
					yo + BUBBLE_Y,
					0.0F,
					(float) (totalFrame * BUBBLE_H),
					BUBBLE_W,
					BUBBLE_H,
					BUBBLE_W,
					BUBBLE_INTRO_STRIP_HEIGHT
				);
			} else {
				int loopFrame = (int) ((totalFrame - BUBBLE_INTRO_FRAME_COUNT) % BUBBLE_LOOP_FRAME_COUNT);
				graphics.blit(
					RenderPipelines.GUI_TEXTURED,
					BUBBLES_TEXTURE,
					xo + BUBBLE_X,
					yo + BUBBLE_Y,
					0.0F,
					(float) (loopFrame * BUBBLE_H),
					BUBBLE_W,
					BUBBLE_H,
					BUBBLE_W,
					BUBBLE_LOOP_STRIP_HEIGHT
				);
			}

			int maxProgress = this.menu.getMaxProgress();
			float ratio = Math.min(1.0F, (float) progress / (float) maxProgress);
			for (int i = 0; i < DROPLETS.length; i++) {
				if (!this.menu.isDropletActive(i)) {
					continue;
				}
				int[] d = DROPLETS[i];
				int fillHeight = Math.round(d[5] * ratio);
				if (fillHeight > 0) {
					graphics.blit(
						RenderPipelines.GUI_TEXTURED,
						TEXTURE,
						xo + d[0],
						yo + d[1],
						(float) d[2],
						(float) d[3],
						d[4],
						fillHeight,
						256,
						256
					);
				}
			}
		}
	}

	@Override
	protected void extractLabels(final GuiGraphicsExtractor graphics, final int xm, final int ym) {
		// Custom GUI layout places top slots at y=11 and cauldron feet down to y=100; omit vanilla text labels to avoid overlap.
	}
}
