package dev.techenlightenment.network;

import dev.techenlightenment.TechEnlightenmentMod;
import dev.techenlightenment.blockentity.ComputerBlockEntity;
import dev.techenlightenment.compat.WaterFramesCompat;
import dev.techenlightenment.menu.ComputerMenu;
import net.minecraft.core.BlockPos;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.neoforged.fml.ModList;
import net.neoforged.neoforge.network.handling.IPayloadContext;

import java.net.URI;
import java.util.Locale;

public record OpenUrlPayload(BlockPos computerPos, String address) implements CustomPacketPayload {
    public static final Type<OpenUrlPayload> TYPE = new Type<>(
            net.minecraft.resources.ResourceLocation.fromNamespaceAndPath(TechEnlightenmentMod.MOD_ID, "open_url")
    );
    public static final StreamCodec<RegistryFriendlyByteBuf, OpenUrlPayload> STREAM_CODEC = StreamCodec.composite(
            BlockPos.STREAM_CODEC,
            OpenUrlPayload::computerPos,
            ByteBufCodecs.STRING_UTF8,
            OpenUrlPayload::address,
            OpenUrlPayload::new
    );

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public void handle(IPayloadContext context) {
        Player sender = context.player();
        if (!(sender instanceof ServerPlayer player)
                || !(player.containerMenu instanceof ComputerMenu menu)
                || !menu.getBlockPos().equals(this.computerPos)
                || player.distanceToSqr(Vec3.atCenterOf(this.computerPos)) > 64.0D) {
            return;
        }

        Level level = player.level();
        if (!level.isLoaded(this.computerPos)
                || !(level.getBlockEntity(this.computerPos) instanceof ComputerBlockEntity computer)
                || !computer.isPowered()
                || !computer.isOsInstalled()) {
            return;
        }

        String safeAddress = this.address == null ? "" : this.address.trim();
        if (safeAddress.length() > 512 || !isSafeHttpsAddress(safeAddress)) {
            computer.setMediaStatus("Enter a valid HTTPS address");
            player.displayClientMessage(Component.literal("Enter a valid HTTPS address."), true);
            return;
        }

        computer.setVideoUrl(safeAddress);
        computer.setMediaStatus("Loading video...");
        if (!ModList.get().isLoaded("waterframes")) {
            computer.setMediaStatus("No media display is connected");
            player.displayClientMessage(Component.literal("No media display is connected."), true);
            return;
        }

        WaterFramesCompat.PlaybackResult result =
                WaterFramesCompat.playOnNearbyDisplay(level, this.computerPos, player, safeAddress);
        switch (result.status()) {
            case PLAYING -> {
                computer.setDisplayPos(result.displayPos());
                String status = "Playing on " + result.displayName() + ", " + result.relativeLocation();
                computer.setMediaStatus(status);
                player.displayClientMessage(Component.literal(status), true);
            }
            case NO_DISPLAY -> {
                computer.setMediaStatus("No display found within 12 blocks");
                player.displayClientMessage(Component.literal("No display found within 12 blocks."), true);
            }
            case REJECTED -> {
                computer.setMediaStatus("Display rejected this address");
                player.displayClientMessage(
                        Component.literal("The display rejected this address. Check its URL whitelist and permissions."),
                        true
                );
            }
        }
    }

    private static boolean isSafeHttpsAddress(String value) {
        try {
            URI uri = URI.create(value);
            if (!"https".equalsIgnoreCase(uri.getScheme()) || uri.getHost() == null || uri.getUserInfo() != null) {
                return false;
            }
            int port = uri.getPort();
            if (port != -1 && port != 443) {
                return false;
            }
            return !uri.getHost().toLowerCase(Locale.ROOT).isBlank();
        } catch (IllegalArgumentException exception) {
            return false;
        }
    }
}
