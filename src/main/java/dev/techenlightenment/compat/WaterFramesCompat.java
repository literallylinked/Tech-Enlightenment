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

    private WaterFramesCompat() {
    }

    public static Result playOnNearbyDisplay(Level level, BlockPos computerPos, ServerPlayer player, String url) {
        DisplayTile nearest = null;
        BlockPos nearestPos = null;
        double nearestDistance = Double.MAX_VALUE;

        BlockPos min = computerPos.offset(-SEARCH_RADIUS, -SEARCH_RADIUS, -SEARCH_RADIUS);
        BlockPos max = computerPos.offset(SEARCH_RADIUS, SEARCH_RADIUS, SEARCH_RADIUS);
        double maximumDistance = SEARCH_RADIUS * SEARCH_RADIUS;
        for (BlockPos cursor : BlockPos.betweenClosed(min, max)) {
            if (!level.isLoaded(cursor)) {
                continue;
            }
            BlockEntity blockEntity = level.getBlockEntity(cursor);
            if (blockEntity instanceof DisplayTile display) {
                double distance = cursor.distSqr(computerPos);
                if (distance <= maximumDistance && distance < nearestDistance) {
                    nearest = display;
                    nearestPos = cursor.immutable();
                    nearestDistance = distance;
                }
            }
        }

        if (nearest == null || nearestPos == null) {
            return Result.NO_DISPLAY;
        }

        // Use WaterFrames' own server-side validation so its URL whitelist and permission
        // settings remain authoritative.
        CompoundTag urlPatch = new CompoundTag();
        urlPatch.putString(DisplayData.URL, url);
        DisplayData.sync(nearest, player, urlPatch);
        if (!url.equals(nearest.data.getUrl())) {
            return Result.REJECTED;
        }

        nearest.reload();
        DisplayNetwork.openScreen(player, nearestPos, false);
        return Result.PLAYING;
    }

    public enum Result {
        PLAYING,
        NO_DISPLAY,
        REJECTED
    }
}
