package dev.techenlightenment.compat;

import me.srrapero720.waterframes.common.block.data.DisplayData;
import me.srrapero720.waterframes.common.block.entity.DisplayTile;
import me.srrapero720.waterframes.common.network.DisplayNetwork;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;

public final class WaterFramesCompat {
    private static final int SEARCH_RADIUS = 12;
    private static final double MAXIMUM_DISTANCE_SQUARED = SEARCH_RADIUS * SEARCH_RADIUS;

    private WaterFramesCompat() {
    }

    public static PlaybackResult playOnNearbyDisplay(
            Level level,
            BlockPos computerPos,
            ServerPlayer player,
            String url
    ) {
        DisplayTile display = findNearestDisplay(level, computerPos, null);
        if (display == null) {
            return PlaybackResult.noDisplay();
        }

        CompoundTag urlPatch = new CompoundTag();
        urlPatch.putString(DisplayData.URL, url);
        DisplayData.sync(display, player, urlPatch);
        if (!url.equals(display.data.getUrl())) {
            return PlaybackResult.rejected();
        }

        display.reload();
        return PlaybackResult.playing(display.getBlockPos(), displayName(display), relativeLocation(computerPos, display.getBlockPos()));
    }

    public static ControlResult controlDisplay(
            Level level,
            BlockPos computerPos,
            BlockPos preferredDisplayPos,
            ServerPlayer player,
            String action
    ) {
        DisplayTile display = findNearestDisplay(level, computerPos, preferredDisplayPos);
        if (display == null) {
            return ControlResult.noDisplay();
        }

        switch (action) {
            case "pause" -> display.setPause(false, !display.data.paused);
            case "stop" -> display.setStop(false);
            case "volume_up" -> display.volumeUp(false);
            case "volume_down" -> display.volumeDown(false);
            case "open_controls" -> DisplayNetwork.openScreen(player, display.getBlockPos(), false);
            default -> {
                return ControlResult.invalidAction();
            }
        }

        return ControlResult.success(
                display.getBlockPos(),
                displayName(display),
                relativeLocation(computerPos, display.getBlockPos())
        );
    }

    private static DisplayTile findNearestDisplay(Level level, BlockPos computerPos, BlockPos preferredPos) {
        if (preferredPos != null
                && preferredPos.distSqr(computerPos) <= MAXIMUM_DISTANCE_SQUARED
                && level.isLoaded(preferredPos)
                && level.getBlockEntity(preferredPos) instanceof DisplayTile display) {
            return display;
        }

        DisplayTile nearest = null;
        double nearestDistance = Double.MAX_VALUE;
        BlockPos min = computerPos.offset(-SEARCH_RADIUS, -SEARCH_RADIUS, -SEARCH_RADIUS);
        BlockPos max = computerPos.offset(SEARCH_RADIUS, SEARCH_RADIUS, SEARCH_RADIUS);
        for (BlockPos cursor : BlockPos.betweenClosed(min, max)) {
            if (!level.isLoaded(cursor)) {
                continue;
            }
            BlockEntity blockEntity = level.getBlockEntity(cursor);
            if (blockEntity instanceof DisplayTile display) {
                double distance = cursor.distSqr(computerPos);
                if (distance <= MAXIMUM_DISTANCE_SQUARED && distance < nearestDistance) {
                    nearest = display;
                    nearestDistance = distance;
                }
            }
        }
        return nearest;
    }

    private static String displayName(DisplayTile display) {
        return display.getBlockState().getBlock().getName().getString();
    }

    private static String relativeLocation(BlockPos computerPos, BlockPos displayPos) {
        int dx = displayPos.getX() - computerPos.getX();
        int dy = displayPos.getY() - computerPos.getY();
        int dz = displayPos.getZ() - computerPos.getZ();
        int absX = Math.abs(dx);
        int absY = Math.abs(dy);
        int absZ = Math.abs(dz);
        String direction;

        if (absX >= absY && absX >= absZ) {
            direction = dx >= 0 ? "east" : "west";
        } else if (absZ >= absY) {
            direction = dz >= 0 ? "south" : "north";
        } else {
            direction = dy >= 0 ? "up" : "down";
        }

        int distance = Math.max(1, (int) Math.round(Math.sqrt((double) dx * dx + (double) dy * dy + (double) dz * dz)));
        return distance + (distance == 1 ? " block " : " blocks ") + direction;
    }

    public record PlaybackResult(Status status, BlockPos displayPos, String displayName, String relativeLocation) {
        public static PlaybackResult playing(BlockPos displayPos, String displayName, String relativeLocation) {
            return new PlaybackResult(Status.PLAYING, displayPos.immutable(), displayName, relativeLocation);
        }

        public static PlaybackResult noDisplay() {
            return new PlaybackResult(Status.NO_DISPLAY, null, "", "");
        }

        public static PlaybackResult rejected() {
            return new PlaybackResult(Status.REJECTED, null, "", "");
        }
    }

    public record ControlResult(Status status, BlockPos displayPos, String displayName, String relativeLocation) {
        public static ControlResult success(BlockPos displayPos, String displayName, String relativeLocation) {
            return new ControlResult(Status.PLAYING, displayPos.immutable(), displayName, relativeLocation);
        }

        public static ControlResult noDisplay() {
            return new ControlResult(Status.NO_DISPLAY, null, "", "");
        }

        public static ControlResult invalidAction() {
            return new ControlResult(Status.REJECTED, null, "", "");
        }
    }

    public enum Status {
        PLAYING,
        NO_DISPLAY,
        REJECTED
    }
}
