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

import java.util.Set;

public record ComputerActionPayload(BlockPos computerPos, String action) implements CustomPacketPayload {
    private static final Set<String> ACTIONS = Set.of("pause", "stop", "volume_up", "volume_down", "open_controls");

    public static final Type<ComputerActionPayload> TYPE = new Type<>(
            net.minecraft.resources.ResourceLocation.fromNamespaceAndPath(TechEnlightenmentMod.MOD_ID, "computer_action")
    );
    public static final StreamCodec<RegistryFriendlyByteBuf, ComputerActionPayload> STREAM_CODEC =
            StreamCodec.composite(
                    BlockPos.STREAM_CODEC,
                    ComputerActionPayload::computerPos,
                    ByteBufCodecs.STRING_UTF8,
                    ComputerActionPayload::action,
                    ComputerActionPayload::new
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
                || player.distanceToSqr(Vec3.atCenterOf(this.computerPos)) > 64.0D
                || !ACTIONS.contains(this.action)) {
            return;
        }

        Level level = player.level();
        if (!level.isLoaded(this.computerPos)
                || !(level.getBlockEntity(this.computerPos) instanceof ComputerBlockEntity computer)
                || !computer.isPowered()
                || !computer.isOsInstalled()) {
            return;
        }

        if (!ModList.get().isLoaded("waterframes")) {
            computer.setMediaStatus("No media display is connected");
            player.displayClientMessage(Component.literal("No media display is connected."), true);
            return;
        }

        WaterFramesCompat.ControlResult result = WaterFramesCompat.controlDisplay(
                level,
                this.computerPos,
                computer.getDisplayPos(),
                player,
                this.action
        );
        if (result.status() == WaterFramesCompat.Status.NO_DISPLAY) {
            computer.setMediaStatus("No display found within 12 blocks");
            player.displayClientMessage(Component.literal("No display found within 12 blocks."), true);
            return;
        }
        if (result.status() == WaterFramesCompat.Status.REJECTED) {
            player.displayClientMessage(Component.literal("That display control is unavailable."), true);
            return;
        }

        computer.setDisplayPos(result.displayPos());
        String target = result.displayName() + ", " + result.relativeLocation();
        String status = switch (this.action) {
            case "pause" -> "Playback toggled on " + target;
            case "stop" -> "Playback stopped on " + target;
            case "volume_up" -> "Volume raised on " + target;
            case "volume_down" -> "Volume lowered on " + target;
            case "open_controls" -> "Controls opened for " + target;
            default -> "Connected to " + target;
        };
        computer.setMediaStatus(status);
        player.displayClientMessage(Component.literal(status), true);
    }
}
