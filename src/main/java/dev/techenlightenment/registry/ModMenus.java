package dev.techenlightenment.registry;

import dev.techenlightenment.TechEnlightenmentMod;
import dev.techenlightenment.menu.ComputerMenu;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.inventory.MenuType;
import net.neoforged.neoforge.common.extensions.IMenuTypeExtension;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ModMenus {
    public static final DeferredRegister<MenuType<?>> MENUS =
            DeferredRegister.create(Registries.MENU, TechEnlightenmentMod.MOD_ID);

    public static final DeferredHolder<MenuType<?>, MenuType<ComputerMenu>> COMPUTER_TERMINAL =
            MENUS.register("computer_terminal", () -> IMenuTypeExtension.create(ComputerMenu::new));

    private ModMenus() {
    }
}
