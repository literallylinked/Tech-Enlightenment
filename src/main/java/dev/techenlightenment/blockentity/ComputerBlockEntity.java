package dev.techenlightenment.blockentity;

import dev.techenlightenment.registry.ModBlockEntities;
import dev.techenlightenment.registry.ModItems;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.NonNullList;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.world.Container;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.neoforged.neoforge.energy.IEnergyStorage;

public class ComputerBlockEntity extends BlockEntity implements Container {
    public static final int ENERGY_CAPACITY = 12_000;
    private static final int ENERGY_TRANSFER_LIMIT = 1_000;
    private static final int BOOT_DRIVE_SLOT = 0;

    private boolean powered;
    private boolean osInstalled;
    private int energy;
    private String videoUrl = "";
    private String mediaStatus = "";
    private String notepadText = "";
    private BlockPos displayPos;
    private final NonNullList<ItemStack> items = NonNullList.withSize(1, ItemStack.EMPTY);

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
        computer.tryInstallOperatingSystem();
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

    public String getMediaStatus() {
        return this.mediaStatus;
    }

    public BlockPos getDisplayPos() {
        return this.displayPos;
    }

    public String getNotepadText() {
        return this.notepadText;
    }

    public IEnergyStorage getEnergyStorage() {
        return this.energyStorage;
    }

    public void setPowered(boolean powered) {
        if (this.powered == powered) {
            return;
        }
        this.powered = powered;
        this.tryInstallOperatingSystem();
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

    public void setVideoUrl(String videoUrl) {
        this.videoUrl = videoUrl == null ? "" : videoUrl.substring(0, Math.min(512, videoUrl.length()));
        this.syncBlockEntity();
    }

    public void setMediaStatus(String mediaStatus) {
        this.mediaStatus = mediaStatus == null ? "" : mediaStatus.substring(0, Math.min(160, mediaStatus.length()));
        this.syncBlockEntity();
    }

    public void setDisplayPos(BlockPos displayPos) {
        this.displayPos = displayPos == null ? null : displayPos.immutable();
        this.syncBlockEntity();
    }

    public void setNotepadText(String notepadText) {
        this.notepadText = notepadText == null ? "" : notepadText.substring(0, Math.min(2048, notepadText.length()));
        this.syncBlockEntity();
    }

    private void tryInstallOperatingSystem() {
        if (this.level == null || this.level.isClientSide || !this.powered || this.osInstalled) {
            return;
        }

        ItemStack bootTape = this.items.get(BOOT_DRIVE_SLOT);
        if (bootTape.is(ModItems.OS_BOOT_TAPE.get())) {
            bootTape.shrink(1);
            if (bootTape.isEmpty()) {
                this.items.set(BOOT_DRIVE_SLOT, ItemStack.EMPTY);
            }
            this.osInstalled = true;
            this.mediaStatus = "Cobblestone OS installed";
            this.syncBlockEntity();
        }
    }

    @Override
    public int getContainerSize() {
        return this.items.size();
    }

    @Override
    public boolean isEmpty() {
        return this.items.get(BOOT_DRIVE_SLOT).isEmpty();
    }

    @Override
    public ItemStack getItem(int slot) {
        return slot >= 0 && slot < this.items.size() ? this.items.get(slot) : ItemStack.EMPTY;
    }

    @Override
    public ItemStack removeItem(int slot, int amount) {
        if (slot < 0 || slot >= this.items.size()) {
            return ItemStack.EMPTY;
        }
        ItemStack removed = ContainerHelper.removeItem(this.items, slot, amount);
        if (!removed.isEmpty()) {
            this.setChanged();
            this.syncBlockEntity();
        }
        return removed;
    }

    @Override
    public ItemStack removeItemNoUpdate(int slot) {
        if (slot < 0 || slot >= this.items.size()) {
            return ItemStack.EMPTY;
        }
        ItemStack removed = this.items.get(slot);
        this.items.set(slot, ItemStack.EMPTY);
        return removed;
    }

    @Override
    public void setItem(int slot, ItemStack stack) {
        if (slot < 0 || slot >= this.items.size()) {
            return;
        }
        if (!stack.isEmpty() && !stack.is(ModItems.OS_BOOT_TAPE.get())) {
            return;
        }
        if (stack.getCount() > 1) {
            stack.setCount(1);
        }
        this.items.set(slot, stack);
        this.tryInstallOperatingSystem();
        this.setChanged();
        this.syncBlockEntity();
    }

    @Override
    public void clearContent() {
        this.items.set(BOOT_DRIVE_SLOT, ItemStack.EMPTY);
        this.setChanged();
        this.syncBlockEntity();
    }

    @Override
    public boolean stillValid(Player player) {
        return this.level != null
                && this.level.getBlockEntity(this.worldPosition) == this
                && player.distanceToSqr(
                        this.worldPosition.getX() + 0.5D,
                        this.worldPosition.getY() + 0.5D,
                        this.worldPosition.getZ() + 0.5D
                ) <= 64.0D;
    }

    @Override
    public int getMaxStackSize() {
        return 1;
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        ContainerHelper.saveAllItems(tag, this.items, registries);
        tag.putBoolean("powered", this.powered);
        tag.putBoolean("os_installed", this.osInstalled);
        tag.putInt("energy", this.energy);
        tag.putString("video_url", this.videoUrl);
        tag.putString("media_status", this.mediaStatus);
        tag.putString("notepad_text", this.notepadText);
        if (this.displayPos != null) {
            tag.putLong("display_pos", this.displayPos.asLong());
        }
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        ContainerHelper.loadAllItems(tag, this.items, registries);
        this.powered = tag.getBoolean("powered");
        this.osInstalled = tag.getBoolean("os_installed");
        this.energy = Math.max(0, Math.min(ENERGY_CAPACITY, tag.getInt("energy")));
        this.videoUrl = tag.getString("video_url");
        this.mediaStatus = tag.getString("media_status");
        this.notepadText = tag.getString("notepad_text");
        this.displayPos = tag.contains("display_pos") ? BlockPos.of(tag.getLong("display_pos")) : null;
        if (this.videoUrl.length() > 512) {
            this.videoUrl = this.videoUrl.substring(0, 512);
        }
        if (this.mediaStatus.length() > 160) {
            this.mediaStatus = this.mediaStatus.substring(0, 160);
        }
        if (this.notepadText.length() > 2048) {
            this.notepadText = this.notepadText.substring(0, 2048);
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
