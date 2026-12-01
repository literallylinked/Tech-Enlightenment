package dev.techenlightenment.network;

import dev.techenlightenment.blockentity.ComputerBlockEntity;
import dev.techenlightenment.compat.WaterFramesCompat;
import dev.techenlightenment.menu.ComputerMenu;
import dev.techenlightenment.TechEnlightenmentMod;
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

public record PlayYoutubePayload(BlockPos computerPos, String url) implements CustomPacketPayload {
    public static final Type<PlayYoutubePayload> TYPE =
            new Type<>(net.minecraft.resources.ResourceLocation.fromNamespaceAndPath(
                    TechEnlightenmentMod.MOD_ID,
                    "play_youtube"
            ));

    public static final StreamCodec<RegistryFriendlyByteBuf, PlayYoutubePayload> STREAM_CODEC =
            StreamCodec.composite(
                    BlockPos.STREAM_CODEC,
                    PlayYoutubePayload::computerPos,
                    ByteBufCodecs.STRING_UTF8,
                    PlayYoutubePayload::url,
                    PlayYoutubePayload::new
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

        String safeUrl = this.url == null ? "" : this.url.trim();
        if (safeUrl.length() > 512 || !isYouTubeUrl(safeUrl)) {
            player.displayClientMessage(
                    Component.translatable("message.tech_enlightenment.invalid_youtube_url"),
                    true
            );
            return;
        }

        computer.setVideoUrl(safeUrl);
        if (!ModList.get().isLoaded("waterframes")) {
            player.displayClientMessage(
                    Component.translatable("message.tech_enlightenment.waterframes_missing"),
                    true
            );
            return;
        }

        switch (WaterFramesCompat.playOnNearbyDisplay(level, this.computerPos, player, safeUrl)) {
            case PLAYING -> player.displayClientMessage(
                    Component.translatable("message.tech_enlightenment.waterframes_opened"),
                    true
            );
            case NO_DISPLAY -> player.displayClientMessage(
                    Component.translatable("message.tech_enlightenment.waterframes_display_missing"),
                    true
            );
            case REJECTED -> player.displayClientMessage(
                    Component.translatable("message.tech_enlightenment.waterframes_rejected"),
                    true
            );
        }
    }

    private static boolean isYouTubeUrl(String value) {
        try {
            URI uri = URI.create(value);
            if (!"https".equalsIgnoreCase(uri.getScheme()) || uri.getHost() == null) {
                return false;
            }
            String host = uri.getHost().toLowerCase(Locale.ROOT);
            return host.equals("youtube.com")
                    || host.endsWith(".youtube.com")
                    || host.equals("youtu.be")
                    || host.endsWith(".youtu.be")
                    || host.equals("youtube-nocookie.com")
                    || host.endsWith(".youtube-nocookie.com");
        } catch (IllegalArgumentException exception) {
            return false;
        }
    }
}
