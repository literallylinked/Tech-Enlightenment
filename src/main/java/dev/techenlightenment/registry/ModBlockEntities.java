package dev.techenlightenment.registry;

import dev.techenlightenment.TechEnlightenmentMod;
import dev.techenlightenment.blockentity.ComputerBlockEntity;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ModBlockEntities {
    public static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITY_TYPES =
            DeferredRegister.create(Registries.BLOCK_ENTITY_TYPE, TechEnlightenmentMod.MOD_ID);

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<ComputerBlockEntity>> COMPUTER_TERMINAL =
            BLOCK_ENTITY_TYPES.register(
                    "computer_terminal",
                    () -> BlockEntityType.Builder.of(
                            ComputerBlockEntity::new,
                            ModBlocks.COMPUTER_TERMINAL.get()
                    ).build(null)
            );

    private ModBlockEntities() {
    }
}
