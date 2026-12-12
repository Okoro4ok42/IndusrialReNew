package com.okoro4ok.ir.registry;

import com.okoro4ok.ir.IndustrialReNew;
import com.okoro4ok.ir.world.inventory.CrucibleMenu;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.flag.FeatureFlags;
import net.minecraft.world.inventory.MenuType;

/**
 * Registers custom container menu types for Industrial ReNew.
 */
public final class ModMenus {
	public static final MenuType<CrucibleMenu> CRUCIBLE = Registry.register(
		BuiltInRegistries.MENU,
		IndustrialReNew.id("crucible"),
		new MenuType<>(CrucibleMenu::new, FeatureFlags.VANILLA_SET)
	);

	private ModMenus() {
	}

	public static void initialize() {
	}
}
