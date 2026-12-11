package com.okoro4ok.ir.client.inventory;

import com.mojang.blaze3d.platform.InputConstants;
import com.okoro4ok.ir.IndustrialReNew;
import com.okoro4ok.ir.cosmetic.CosmeticSlotType;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraft.world.inventory.Slot;
import org.jspecify.annotations.Nullable;

/**
 * Controls the expandable Survival inventory panel, its smooth bottom-to-top rollout animation,
 * toggle button states, mode-switch dot buttons, crafting grid shift, cosmetic slot visibility,
 * and remaining stub accessory slot tooltips.
 */
public final class ExpandableInventoryController {
	private static final Identifier TEX_COLLAPSED = IndustrialReNew.id("textures/gui/inventory/invnoexp.png");
	private static final Identifier[] TEX_EXPANDED = new Identifier[]{
		IndustrialReNew.id("textures/gui/inventory/exp0.png"),
		IndustrialReNew.id("textures/gui/inventory/exp1.png"),
		IndustrialReNew.id("textures/gui/inventory/exp2.png"),
		IndustrialReNew.id("textures/gui/inventory/exp3.png"),
		IndustrialReNew.id("textures/gui/inventory/exp4.png"),
		IndustrialReNew.id("textures/gui/inventory/exp5.png")
	};

	private static final Identifier PLUS_NORMAL = IndustrialReNew.id("textures/gui/inventory/plus_btn_normal.png");
	private static final Identifier PLUS_HOVER = IndustrialReNew.id("textures/gui/inventory/plus_btn_hover.png");
	private static final Identifier PLUS_PRESSED = IndustrialReNew.id("textures/gui/inventory/plus_btn_pressed.png");
	private static final Identifier MINUS_NORMAL = IndustrialReNew.id("textures/gui/inventory/minus_btn_normal.png");
	private static final Identifier MINUS_HOVER = IndustrialReNew.id("textures/gui/inventory/minus_btn_hover.png");
	private static final Identifier MINUS_PRESSED = IndustrialReNew.id("textures/gui/inventory/minus_btn_pressed.png");
	private static final Identifier SMALL_DOTS = IndustrialReNew.id("textures/gui/inventory/smll_btn_all.png");

	private static final int GUI_WIDTH = 176;
	private static final int GUI_HEIGHT = 166;
	// Artist's exp0..5 PNGs start at u=2 (x=2..177), whereas invnoexp.png starts at u=0 (x=0..175).
	private static final float EXP_U_OFFSET = 2.0F;
	private static final int PANEL_BG_COLOR = 0xFFC6C6C6;
	private static final int SLOT_BG_COLOR = 0xFF8B8B8B;
	private static final int SLOT_HOVER_COLOR = 0x55FFFFFF;

	private static final int CRAFTING_SHIFT_PX = 18;
	private static final int TOGGLE_BTN_BASE_X = 97;
	private static final int TOGGLE_BTN_Y = 63;
	private static final int TOGGLE_BTN_SIZE = 16;

	private static final int HEAD_DOT_X = 107;
	private static final int HEAD_DOT_Y = 6;
	private static final int BACK_DOT_X = 89;
	private static final int BACK_DOT_Y = 23;
	private static final int DOT_SIZE = 7;

	private static final long ANIMATION_DURATION_NANOS = 320_000_000L;

	private static boolean expanded = false;
	private static int headMode = 0; // 0 = hat, 1 = mask
	private static int backMode = 0; // 0 = necklace, 1 = wings, 2 = cape

	private static float animationProgress = 0.0F;
	private static long lastFrameNanos = 0L;

	private static boolean togglePressed = false;
	private static boolean headDotPressed = false;
	private static boolean backDotPressed = false;

	private ExpandableInventoryController() {
	}

	public static boolean isCosmeticSlotActiveOnClient(final CosmeticSlotType type) {
		Minecraft mc = Minecraft.getInstance();
		if (mc.gui == null || !(mc.gui.screen() instanceof InventoryScreen)) {
			return false;
		}
		if (animationProgress < 0.999F) {
			return false;
		}
		return switch (type) {
			case GLASSES -> true;
			case HAT -> headMode == 0;
			case MASK -> headMode == 1;
		};
	}

	public static int getCraftingOffsetX() {
		return Math.round(CRAFTING_SHIFT_PX * easedProgress());
	}

	public static int getSlotOffsetX(final AbstractContainerScreen<?> screen, final Slot slot) {
		if (screen instanceof InventoryScreen && slot != null && slot.index >= 1 && slot.index <= 4) {
			return getCraftingOffsetX();
		}
		return 0;
	}

	public static @Nullable Identifier filterNoItemIcon(
		final AbstractContainerScreen<?> screen,
		final Slot slot,
		final @Nullable Identifier original
	) {
		// Suppress vanilla empty offhand shield sprite since invnoexp/exp0..5 already draw the hand icon in slot 45.
		if (screen instanceof InventoryScreen && slot != null && slot.index == InventoryMenu.SHIELD_SLOT) {
			return null;
		}
		return original;
	}

	public static void renderBackground(
		final GuiGraphicsExtractor graphics,
		final int xo,
		final int yo,
		final int mouseX,
		final int mouseY,
		final InventoryMenu menu
	) {
		updateAnimation();
		float eased = easedProgress();
		int shiftX = Math.round(CRAFTING_SHIFT_PX * eased);
		Identifier activeExpandedTex = TEX_EXPANDED[headMode * 3 + backMode];

		if (animationProgress <= 0.001F) {
			graphics.blit(RenderPipelines.GUI_TEXTURED, TEX_COLLAPSED, xo, yo, 0.0F, 0.0F, GUI_WIDTH, GUI_HEIGHT, 256, 256);
		} else if (animationProgress >= 0.999F) {
			graphics.blit(RenderPipelines.GUI_TEXTURED, activeExpandedTex, xo, yo, EXP_U_OFFSET, 0.0F, GUI_WIDTH, GUI_HEIGHT, 256, 256);
		} else {
			// Base frame + clear upper-right work area to composite sliding grid and bottom-to-top panel rollout.
			graphics.blit(RenderPipelines.GUI_TEXTURED, TEX_COLLAPSED, xo, yo, 0.0F, 0.0F, GUI_WIDTH, GUI_HEIGHT, 256, 256);
			graphics.fill(xo + 76, yo + 7, xo + 172, yo + 79, PANEL_BG_COLOR);

			// Sliding 2x2 crafting grid
			int gridX = 97 + shiftX;
			graphics.blit(RenderPipelines.GUI_TEXTURED, TEX_COLLAPSED, xo + gridX, yo + 17, 97.0F, 17.0F, 36, 36, 256, 256);

			// Arrow clipped cleanly as crafting grid slides toward the result slot
			int arrowVisibleWidth = Math.max(0, 153 - (gridX + 36));
			if (arrowVisibleWidth > 0) {
				graphics.blit(RenderPipelines.GUI_TEXTURED, TEX_COLLAPSED, xo + gridX + 36, yo + 27, 133.0F, 27.0F, arrowVisibleWidth, 17, 256, 256);
			}

			// Result slot stays fixed at (153, 27)
			graphics.blit(RenderPipelines.GUI_TEXTURED, TEX_COLLAPSED, xo + 153, yo + 27, 153.0F, 27.0F, 18, 18, 256, 256);

			// Extra 2-column accessory panel rolls upward from the bottom edge (y = 79)
			int revealHeight = 18 + Math.round(54.0F * eased);
			int topV = 79 - revealHeight;
			graphics.blit(RenderPipelines.GUI_TEXTURED, activeExpandedTex, xo + 76, yo + topV, 76.0F + EXP_U_OFFSET, (float) topV, 38, revealHeight, 256, 256);
		}

		// Hide baked-in slot background silhouettes whenever an item occupies the corresponding slot.
		if (hasSlotItem(menu, InventoryMenu.SHIELD_SLOT)) {
			graphics.fill(xo + 77, yo + 62, xo + 77 + 16, yo + 62 + 16, SLOT_BG_COLOR);
		}
		if (animationProgress >= 0.999F) {
			if (hasSlotItem(menu, CosmeticSlotType.GLASSES.menuSlotIndex())) {
				graphics.fill(xo + CosmeticSlotType.GLASSES.slotX(), yo + CosmeticSlotType.GLASSES.slotY(), xo + CosmeticSlotType.GLASSES.slotX() + 16, yo + CosmeticSlotType.GLASSES.slotY() + 16, SLOT_BG_COLOR);
			}
			CosmeticSlotType activeHeadSlot = headMode == 0 ? CosmeticSlotType.HAT : CosmeticSlotType.MASK;
			if (hasSlotItem(menu, activeHeadSlot.menuSlotIndex())) {
				graphics.fill(xo + activeHeadSlot.slotX(), yo + activeHeadSlot.slotY(), xo + activeHeadSlot.slotX() + 16, yo + activeHeadSlot.slotY() + 16, SLOT_BG_COLOR);
			}
		}

		// Render interactive +/- toggle button over clean panel background so hover/pressed states stay crisp
		int btnX = xo + TOGGLE_BTN_BASE_X + shiftX;
		int btnY = yo + TOGGLE_BTN_Y;
		graphics.fill(btnX, btnY, btnX + TOGGLE_BTN_SIZE, btnY + TOGGLE_BTN_SIZE, PANEL_BG_COLOR);
		boolean hoverToggle = isPointInToggle(xo, yo, mouseX, mouseY);
		Identifier toggleTex = selectToggleTexture(expanded, hoverToggle, togglePressed);
		graphics.blit(RenderPipelines.GUI_TEXTURED, toggleTex, btnX, btnY, 0.0F, 0.0F, TOGGLE_BTN_SIZE, TOGGLE_BTN_SIZE, 16, 16);

		if (animationProgress >= 0.999F) {
			renderStubSlotHover(graphics, xo, yo, mouseX, mouseY);
		}
	}

	/**
	 * Renders the small mode-switch dot buttons above slots (but below dragged cursor item and tooltips).
	 */
	public static void renderForegroundButtons(
		final GuiGraphicsExtractor graphics,
		final int xo,
		final int yo,
		final int mouseX,
		final int mouseY
	) {
		if (animationProgress < 0.999F) {
			return;
		}
		renderSmallDot(graphics, xo + HEAD_DOT_X, yo + HEAD_DOT_Y, isPointInRect(xo + HEAD_DOT_X, yo + HEAD_DOT_Y, DOT_SIZE, DOT_SIZE, mouseX, mouseY), headDotPressed);
		renderSmallDot(graphics, xo + BACK_DOT_X, yo + BACK_DOT_Y, isPointInRect(xo + BACK_DOT_X, yo + BACK_DOT_Y, DOT_SIZE, DOT_SIZE, mouseX, mouseY), backDotPressed);
	}

	public static void renderTooltips(
		final GuiGraphicsExtractor graphics,
		final int xo,
		final int yo,
		final int mouseX,
		final int mouseY,
		final InventoryMenu menu
	) {
		if (animationProgress < 0.999F) {
			return;
		}
		if (isPointInRect(xo + HEAD_DOT_X, yo + HEAD_DOT_Y, DOT_SIZE, DOT_SIZE, mouseX, mouseY)) {
			graphics.setTooltipForNextFrame(
				Component.translatable(headMode == 0 ? "gui.ir.inventory.toggle_head_hat" : "gui.ir.inventory.toggle_head_mask"),
				mouseX,
				mouseY
			);
			return;
		}
		if (isPointInRect(xo + BACK_DOT_X, yo + BACK_DOT_Y, DOT_SIZE, DOT_SIZE, mouseX, mouseY)) {
			String key = switch (backMode) {
				case 1 -> "gui.ir.inventory.toggle_back_wings";
				case 2 -> "gui.ir.inventory.toggle_back_cape";
				default -> "gui.ir.inventory.toggle_back_necklace";
			};
			graphics.setTooltipForNextFrame(Component.translatable(key), mouseX, mouseY);
			return;
		}

		if (!menu.getCarried().isEmpty()) {
			return;
		}

		Component slotTooltip = getHoveredSlotHintTooltip(xo, yo, mouseX, mouseY, menu);
		if (slotTooltip != null) {
			graphics.setTooltipForNextFrame(slotTooltip, mouseX, mouseY);
		}
	}

	public static boolean isHoveringModeDot(final int xo, final int yo, final double mouseX, final double mouseY) {
		if (animationProgress < 0.999F) {
			return false;
		}
		return isPointInRect(xo + HEAD_DOT_X, yo + HEAD_DOT_Y, DOT_SIZE, DOT_SIZE, mouseX, mouseY)
			|| isPointInRect(xo + BACK_DOT_X, yo + BACK_DOT_Y, DOT_SIZE, DOT_SIZE, mouseX, mouseY);
	}

	public static boolean mouseClicked(final int xo, final int yo, final double mouseX, final double mouseY, final int button) {
		if (button != InputConstants.MOUSE_BUTTON_LEFT) {
			return false;
		}
		if (isPointInToggle(xo, yo, mouseX, mouseY)) {
			togglePressed = true;
			return true;
		}
		if (animationProgress >= 0.999F) {
			if (isPointInRect(xo + HEAD_DOT_X, yo + HEAD_DOT_Y, DOT_SIZE, DOT_SIZE, mouseX, mouseY)) {
				headDotPressed = true;
				return true;
			}
			if (isPointInRect(xo + BACK_DOT_X, yo + BACK_DOT_Y, DOT_SIZE, DOT_SIZE, mouseX, mouseY)) {
				backDotPressed = true;
				return true;
			}
		}
		return false;
	}

	public static boolean mouseReleased(final int xo, final int yo, final double mouseX, final double mouseY, final int button) {
		if (button != InputConstants.MOUSE_BUTTON_LEFT) {
			return false;
		}
		boolean handled = false;
		if (togglePressed) {
			togglePressed = false;
			if (isPointInToggle(xo, yo, mouseX, mouseY)) {
				expanded = !expanded;
				playClick();
			}
			handled = true;
		}
		if (headDotPressed) {
			headDotPressed = false;
			if (animationProgress >= 0.999F && isPointInRect(xo + HEAD_DOT_X, yo + HEAD_DOT_Y, DOT_SIZE, DOT_SIZE, mouseX, mouseY)) {
				headMode = (headMode + 1) % 2;
				playClick();
			}
			handled = true;
		}
		if (backDotPressed) {
			backDotPressed = false;
			if (animationProgress >= 0.999F && isPointInRect(xo + BACK_DOT_X, yo + BACK_DOT_Y, DOT_SIZE, DOT_SIZE, mouseX, mouseY)) {
				backMode = (backMode + 1) % 3;
				playClick();
			}
			handled = true;
		}
		return handled;
	}

	private static boolean hasSlotItem(final InventoryMenu menu, final int slotIndex) {
		return slotIndex >= 0 && slotIndex < menu.slots.size() && menu.getSlot(slotIndex).hasItem();
	}

	private static void updateAnimation() {
		long now = System.nanoTime();
		if (lastFrameNanos == 0L) {
			lastFrameNanos = now;
			return;
		}
		long deltaNanos = Math.min(now - lastFrameNanos, 100_000_000L);
		lastFrameNanos = now;
		float step = (float) deltaNanos / (float) ANIMATION_DURATION_NANOS;
		if (expanded) {
			animationProgress = Math.min(1.0F, animationProgress + step);
		} else {
			animationProgress = Math.max(0.0F, animationProgress - step);
		}
	}

	private static float easedProgress() {
		float inv = 1.0F - animationProgress;
		return 1.0F - inv * inv * inv;
	}

	private static Identifier selectToggleTexture(final boolean isExpanded, final boolean hovered, final boolean pressed) {
		if (isExpanded) {
			if (pressed) {
				return MINUS_PRESSED;
			}
			return hovered ? MINUS_HOVER : MINUS_NORMAL;
		}
		if (pressed) {
			return PLUS_PRESSED;
		}
		return hovered ? PLUS_HOVER : PLUS_NORMAL;
	}

	private static void renderSmallDot(
		final GuiGraphicsExtractor graphics,
		final int x,
		final int y,
		final boolean hovered,
		final boolean pressed
	) {
		float u;
		float v;
		if (pressed) {
			u = 0.0F;
			v = 7.0F;
		} else if (hovered) {
			u = 7.0F;
			v = 0.0F;
		} else {
			u = 0.0F;
			v = 0.0F;
		}
		graphics.blit(RenderPipelines.GUI_TEXTURED, SMALL_DOTS, x, y, u, v, DOT_SIZE, DOT_SIZE, 15, 15);
	}

	private static void renderStubSlotHover(
		final GuiGraphicsExtractor graphics,
		final int xo,
		final int yo,
		final int mouseX,
		final int mouseY
	) {
		// Remaining 5 stub slots (glasses at 77,8 and hat/mask at 96,8 are real InventoryMenu slots now).
		int[][] stubSlots = {
			{77, 26}, {77, 44},
			{96, 26}, {96, 44}, {96, 62}
		};
		for (int[] slot : stubSlots) {
			int sx = xo + slot[0];
			int sy = yo + slot[1];
			if (isPointInRect(sx, sy, 16, 16, mouseX, mouseY)
				&& !isPointInRect(xo + HEAD_DOT_X, yo + HEAD_DOT_Y, DOT_SIZE, DOT_SIZE, mouseX, mouseY)
				&& !isPointInRect(xo + BACK_DOT_X, yo + BACK_DOT_Y, DOT_SIZE, DOT_SIZE, mouseX, mouseY)) {
				graphics.fill(sx, sy, sx + 16, sy + 16, SLOT_HOVER_COLOR);
				return;
			}
		}
	}

	private static @Nullable Component getHoveredSlotHintTooltip(
		final int xo,
		final int yo,
		final int mouseX,
		final int mouseY,
		final InventoryMenu menu
	) {
		if (isPointInRect(xo + 77, yo + 8, 16, 16, mouseX, mouseY)) {
			return hasSlotItem(menu, CosmeticSlotType.GLASSES.menuSlotIndex())
				? null
				: Component.translatable("gui.ir.inventory.slot.glasses");
		}
		if (isPointInRect(xo + 96, yo + 8, 16, 16, mouseX, mouseY)) {
			CosmeticSlotType activeHead = headMode == 0 ? CosmeticSlotType.HAT : CosmeticSlotType.MASK;
			if (hasSlotItem(menu, activeHead.menuSlotIndex())) {
				return null;
			}
			return Component.translatable(headMode == 0 ? "gui.ir.inventory.slot.hat" : "gui.ir.inventory.slot.mask");
		}
		if (isPointInRect(xo + 77, yo + 26, 16, 16, mouseX, mouseY)) {
			String key = switch (backMode) {
				case 1 -> "gui.ir.inventory.slot.wings";
				case 2 -> "gui.ir.inventory.slot.cape";
				default -> "gui.ir.inventory.slot.necklace";
			};
			return Component.translatable(key);
		}
		if (isPointInRect(xo + 77, yo + 44, 16, 16, mouseX, mouseY)) {
			return Component.translatable("gui.ir.inventory.slot.belt");
		}
		if (isPointInRect(xo + 96, yo + 26, 16, 16, mouseX, mouseY)) {
			return Component.translatable("gui.ir.inventory.slot.cosmetic_chest");
		}
		if (isPointInRect(xo + 96, yo + 44, 16, 16, mouseX, mouseY)) {
			return Component.translatable("gui.ir.inventory.slot.cosmetic_legs");
		}
		if (isPointInRect(xo + 96, yo + 62, 16, 16, mouseX, mouseY)) {
			return Component.translatable("gui.ir.inventory.slot.cosmetic_boots");
		}
		return null;
	}

	private static boolean isPointInToggle(final int xo, final int yo, final double mouseX, final double mouseY) {
		int btnX = xo + TOGGLE_BTN_BASE_X + getCraftingOffsetX();
		int btnY = yo + TOGGLE_BTN_Y;
		return isPointInRect(btnX, btnY, TOGGLE_BTN_SIZE, TOGGLE_BTN_SIZE, mouseX, mouseY);
	}

	private static boolean isPointInRect(final int x, final int y, final int w, final int h, final double mouseX, final double mouseY) {
		return mouseX >= x && mouseX < x + w && mouseY >= y && mouseY < y + h;
	}

	private static void playClick() {
		Minecraft.getInstance().getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.UI_BUTTON_CLICK, 1.0F));
	}
}
