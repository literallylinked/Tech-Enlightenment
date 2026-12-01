package dev.techenlightenment;

import dev.techenlightenment.registry.ModBlockEntities;
import dev.techenlightenment.registry.ModBlocks;
import dev.techenlightenment.registry.ModItems;
import dev.techenlightenment.registry.ModMenus;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;

@Mod(TechEnlightenmentMod.MOD_ID)
public final class TechEnlightenmentMod {
    public static final String MOD_ID = "tech_enlightenment";

    public TechEnlightenmentMod(IEventBus modEventBus, ModContainer modContainer) {
        ModBlocks.BLOCKS.register(modEventBus);
        ModItems.ITEMS.register(modEventBus);
        ModItems.TABS.register(modEventBus);
        ModBlockEntities.BLOCK_ENTITY_TYPES.register(modEventBus);
        ModMenus.MENUS.register(modEventBus);
        modEventBus.addListener(ComputerNetworking::register);
        modEventBus.addListener(this::registerCapabilities);
    }

    private void registerCapabilities(RegisterCapabilitiesEvent event) {
        event.registerBlockEntity(
                net.neoforged.neoforge.capabilities.Capabilities.EnergyStorage.BLOCK,
                ModBlockEntities.COMPUTER_TERMINAL.get(),
                (computer, side) -> computer.getEnergyStorage()
        );
    }
}
