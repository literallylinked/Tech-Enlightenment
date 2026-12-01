package dev.techenlightenment.registry;

import dev.techenlightenment.TechEnlightenmentMod;
import dev.techenlightenment.block.ComputerTerminalBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ModBlocks {
    public static final DeferredRegister.Blocks BLOCKS = DeferredRegister.createBlocks(TechEnlightenmentMod.MOD_ID);

    public static final DeferredBlock<ComputerTerminalBlock> COMPUTER_TERMINAL = BLOCKS.register(
            "computer_terminal",
            () -> new ComputerTerminalBlock(
                    BlockBehaviour.Properties.of()
                            .mapColor(MapColor.COLOR_GRAY)
                            .strength(3.5F, 6.0F)
                            .requiresCorrectToolForDrops()
                            .noOcclusion()
            )
    );

    private ModBlocks() {
    }
}
