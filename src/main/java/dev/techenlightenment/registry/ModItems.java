package dev.techenlightenment.registry;

import dev.techenlightenment.TechEnlightenmentMod;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ModItems {
    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(TechEnlightenmentMod.MOD_ID);
    public static final DeferredRegister<CreativeModeTab> TABS =
            DeferredRegister.create(Registries.CREATIVE_MODE_TAB, TechEnlightenmentMod.MOD_ID);

    public static final DeferredHolder<Item, BlockItem> COMPUTER_TERMINAL = ITEMS.register(
            "computer_terminal",
            () -> new BlockItem(ModBlocks.COMPUTER_TERMINAL.get(), new Item.Properties())
    );

    public static final DeferredHolder<Item, Item> OS_BOOT_TAPE = ITEMS.register(
            "os_boot_tape",
            () -> new Item(new Item.Properties().stacksTo(16))
    );

    public static final DeferredHolder<CreativeModeTab, CreativeModeTab> TECH_TAB = TABS.register(
            "main",
            () -> CreativeModeTab.builder()
                    .title(Component.translatable("itemGroup.tech_enlightenment"))
                    .withTabsBefore(CreativeModeTabs.REDSTONE_BLOCKS)
                    .icon(() -> new net.minecraft.world.item.ItemStack(COMPUTER_TERMINAL.get()))
                    .displayItems((parameters, output) -> {
                        output.accept(COMPUTER_TERMINAL.get());
                        output.accept(OS_BOOT_TAPE.get());
                    })
                    .build()
    );

    private ModItems() {
    }
}
