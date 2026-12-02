package dev.techenlightenment.menu;

import dev.techenlightenment.blockentity.ComputerBlockEntity;
import dev.techenlightenment.registry.ModBlocks;
import dev.techenlightenment.registry.ModItems;
import dev.techenlightenment.registry.ModMenus;
import net.minecraft.core.BlockPos;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.inventory.DataSlot;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

public class ComputerMenu extends AbstractContainerMenu {
    public static final int BUTTON_POWER = 0;
    public static final int PLAYER_SLOT_START = 1;
    public static final int PLAYER_SLOT_END = PLAYER_SLOT_START + 36;

    private final BlockPos blockPos;
    private final ComputerBlockEntity computer;
    private final ContainerLevelAccess access;
    private final Container bootDrive;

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
        this.bootDrive = computer == null ? new SimpleContainer(1) : computer;

        this.addSlot(new Slot(this.bootDrive, 0, 268, 232) {
            @Override
            public boolean mayPlace(ItemStack stack) {
                return stack.is(ModItems.OS_BOOT_TAPE.get());
            }

            @Override
            public int getMaxStackSize() {
                return 1;
            }
        });

        for (int row = 0; row < 3; row++) {
            for (int column = 0; column < 9; column++) {
                this.addSlot(new Slot(playerInventory, column + row * 9 + 9, 16 + column * 18, 250 + row * 18));
            }
        }
        for (int column = 0; column < 9; column++) {
            this.addSlot(new Slot(playerInventory, column, 16 + column * 18, 308));
        }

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
        return false;
    }

    @Override
    public boolean stillValid(Player player) {
        return AbstractContainerMenu.stillValid(this.access, player, ModBlocks.COMPUTER_TERMINAL.get());
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        Slot slot = this.slots.get(index);
        if (!slot.hasItem()) {
            return ItemStack.EMPTY;
        }

        ItemStack stack = slot.getItem();
        ItemStack original = stack.copy();
        if (index == 0) {
            if (!this.moveItemStackTo(stack, PLAYER_SLOT_START, PLAYER_SLOT_END, true)) {
                return ItemStack.EMPTY;
            }
        } else if (stack.is(ModItems.OS_BOOT_TAPE.get())) {
            if (!this.moveItemStackTo(stack, 0, 1, false)) {
                return ItemStack.EMPTY;
            }
        } else if (index < 28) {
            if (!this.moveItemStackTo(stack, 28, PLAYER_SLOT_END, false)) {
                return ItemStack.EMPTY;
            }
        } else if (!this.moveItemStackTo(stack, PLAYER_SLOT_START, 28, false)) {
            return ItemStack.EMPTY;
        }

        if (stack.isEmpty()) {
            slot.set(ItemStack.EMPTY);
        } else {
            slot.setChanged();
        }
        return original;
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
