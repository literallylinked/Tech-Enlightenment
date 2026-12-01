package dev.techenlightenment.menu;

import dev.techenlightenment.blockentity.ComputerBlockEntity;
import dev.techenlightenment.registry.ModBlocks;
import dev.techenlightenment.registry.ModMenus;
import net.minecraft.core.BlockPos;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.inventory.DataSlot;
import net.minecraft.world.item.ItemStack;

public class ComputerMenu extends AbstractContainerMenu {
    public static final int BUTTON_POWER = 0;
    public static final int BUTTON_INSTALL_OS = 1;

    private final BlockPos blockPos;
    private final ComputerBlockEntity computer;
    private final ContainerLevelAccess access;

    private int syncedPowered;
    private int syncedOsInstalled;
    private int syncedEnergy;

    public ComputerMenu(int containerId, Inventory playerInventory, RegistryFriendlyByteBuf extraData) {
        this(containerId, playerInventory, extraData.readBlockPos(), null);
    }

    public ComputerMenu(
            int containerId,
            Inventory playerInventory,
            BlockPos blockPos,
            ComputerBlockEntity computer
    ) {
        super(ModMenus.COMPUTER_TERMINAL.get(), containerId);
        this.blockPos = blockPos;
        this.computer = computer;
        this.access = computer != null && computer.getLevel() != null
                ? ContainerLevelAccess.create(computer.getLevel(), blockPos)
                : ContainerLevelAccess.NULL;

        this.addDataSlot(new DataSlot() {
            @Override
            public int get() {
                return computer == null ? syncedPowered : (computer.isPowered() ? 1 : 0);
            }

            @Override
            public void set(int value) {
                syncedPowered = value;
            }
        });
        this.addDataSlot(new DataSlot() {
            @Override
            public int get() {
                return computer == null ? syncedOsInstalled : (computer.isOsInstalled() ? 1 : 0);
            }

            @Override
            public void set(int value) {
                syncedOsInstalled = value;
            }
        });
        this.addDataSlot(new DataSlot() {
            @Override
            public int get() {
                return computer == null ? syncedEnergy : computer.getEnergyStored();
            }

            @Override
            public void set(int value) {
                syncedEnergy = value;
            }
        });
    }

    @Override
    public boolean clickMenuButton(Player player, int buttonId) {
        if (this.computer == null || !this.stillValid(player)) {
            return false;
        }

        if (buttonId == BUTTON_POWER) {
            this.computer.setPowered(!this.computer.isPowered());
            return true;
        }

        if (buttonId == BUTTON_INSTALL_OS) {
            if (!this.computer.isPowered()) {
                player.displayClientMessage(Component.translatable("message.tech_enlightenment.power_on_first"), true);
                return true;
            }
            if (!this.computer.installOperatingSystem(player)) {
                player.displayClientMessage(Component.translatable("message.tech_enlightenment.boot_tape_required"), true);
            } else {
                player.displayClientMessage(Component.translatable("message.tech_enlightenment.os_installed"), true);
            }
            return true;
        }
        return false;
    }

    @Override
    public boolean stillValid(Player player) {
        return AbstractContainerMenu.stillValid(this.access, player, ModBlocks.COMPUTER_TERMINAL.get());
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        return ItemStack.EMPTY;
    }

    public BlockPos getBlockPos() {
        return this.blockPos;
    }

    public boolean isPowered() {
        return this.computer == null ? this.syncedPowered != 0 : this.computer.isPowered();
    }

    public boolean isOsInstalled() {
        return this.computer == null ? this.syncedOsInstalled != 0 : this.computer.isOsInstalled();
    }

    public int getEnergyStored() {
        return this.computer == null ? this.syncedEnergy : this.computer.getEnergyStored();
    }

    public ComputerBlockEntity getComputer() {
        return this.computer;
    }
}
