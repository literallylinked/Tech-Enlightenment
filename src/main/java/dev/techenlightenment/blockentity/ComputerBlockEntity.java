package dev.techenlightenment.blockentity;

import dev.techenlightenment.registry.ModBlockEntities;
import dev.techenlightenment.registry.ModItems;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.neoforged.neoforge.energy.IEnergyStorage;

public class ComputerBlockEntity extends BlockEntity {
    public static final int ENERGY_CAPACITY = 12_000;
    private static final int ENERGY_TRANSFER_LIMIT = 1_000;

    private boolean powered;
    private boolean osInstalled;
    private int energy;
    private String videoUrl = "";

    private final IEnergyStorage energyStorage = new IEnergyStorage() {
        @Override
        public int receiveEnergy(int maxReceive, boolean simulate) {
            int accepted = Math.min(Math.min(maxReceive, ENERGY_TRANSFER_LIMIT), ENERGY_CAPACITY - energy);
            if (!simulate && accepted > 0) {
                energy += accepted;
                markEnergyChanged();
            }
            return accepted;
        }

        @Override
        public int extractEnergy(int maxExtract, boolean simulate) {
            int extracted = Math.min(Math.min(maxExtract, ENERGY_TRANSFER_LIMIT), energy);
            if (!simulate && extracted > 0) {
                energy -= extracted;
                markEnergyChanged();
            }
            return extracted;
        }

        @Override
        public int getEnergyStored() {
            return energy;
        }

        @Override
        public int getMaxEnergyStored() {
            return ENERGY_CAPACITY;
        }

        @Override
        public boolean canExtract() {
            return true;
        }

        @Override
        public boolean canReceive() {
            return true;
        }
    };

    public ComputerBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.COMPUTER_TERMINAL.get(), pos, state);
    }

    public static void serverTick(Level level, BlockPos pos, BlockState state, ComputerBlockEntity computer) {
        // The terminal is passive: FE can be transferred through its standard NeoForge capability.
    }

    public boolean isPowered() {
        return this.powered;
    }

    public boolean isOsInstalled() {
        return this.osInstalled;
    }

    public int getEnergyStored() {
        return this.energy;
    }

    public String getVideoUrl() {
        return this.videoUrl;
    }

    public IEnergyStorage getEnergyStorage() {
        return this.energyStorage;
    }

    public void setPowered(boolean powered) {
        if (this.powered == powered) {
            return;
        }
        this.powered = powered;
        if (this.level != null && !this.level.isClientSide) {
            BlockState state = this.level.getBlockState(this.worldPosition);
            if (state.hasProperty(BlockStateProperties.LIT)
                    && state.getValue(BlockStateProperties.LIT) != powered) {
                this.level.setBlock(
                        this.worldPosition,
                        state.setValue(BlockStateProperties.LIT, powered),
                        Block.UPDATE_ALL
                );
            }
        }
        this.syncBlockEntity();
    }

    public boolean installOperatingSystem(Player player) {
        if (this.osInstalled || !this.powered) {
            return false;
        }

        Inventory inventory = player.getInventory();
        for (int slot = 0; slot < inventory.getContainerSize(); slot++) {
            ItemStack stack = inventory.getItem(slot);
            if (stack.is(ModItems.OS_BOOT_TAPE.get())) {
                stack.shrink(1);
                if (stack.isEmpty()) {
                    inventory.setItem(slot, ItemStack.EMPTY);
                }
                inventory.setChanged();
                this.osInstalled = true;
                this.syncBlockEntity();
                return true;
            }
        }
        return false;
    }

    public void setVideoUrl(String videoUrl) {
        this.videoUrl = videoUrl == null ? "" : videoUrl.substring(0, Math.min(512, videoUrl.length()));
        this.syncBlockEntity();
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.putBoolean("powered", this.powered);
        tag.putBoolean("os_installed", this.osInstalled);
        tag.putInt("energy", this.energy);
        tag.putString("video_url", this.videoUrl);
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        this.powered = tag.getBoolean("powered");
        this.osInstalled = tag.getBoolean("os_installed");
        this.energy = Math.max(0, Math.min(ENERGY_CAPACITY, tag.getInt("energy")));
        this.videoUrl = tag.getString("video_url");
        if (this.videoUrl.length() > 512) {
            this.videoUrl = this.videoUrl.substring(0, 512);
        }
    }

    @Override
    public CompoundTag getUpdateTag(HolderLookup.Provider registries) {
        return this.saveWithFullMetadata(registries);
    }

    @Override
    public Packet<ClientGamePacketListener> getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }

    private void syncBlockEntity() {
        this.setChanged();
        if (this.level != null && !this.level.isClientSide) {
            this.level.sendBlockUpdated(
                    this.worldPosition,
                    this.getBlockState(),
                    this.getBlockState(),
                    Block.UPDATE_ALL
            );
        }
    }

    private void markEnergyChanged() {
        this.setChanged();
    }
}
