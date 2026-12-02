package dev.techenlightenment.network;

import dev.techenlightenment.TechEnlightenmentMod;
import dev.techenlightenment.blockentity.ComputerBlockEntity;
import dev.techenlightenment.menu.ComputerMenu;
import net.minecraft.core.BlockPos;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.network.handling.IPayloadContext;

public record SaveNotepadPayload(BlockPos computerPos, String text) implements CustomPacketPayload {
    public static final Type<SaveNotepadPayload> TYPE = new Type<>(
            net.minecraft.resources.ResourceLocation.fromNamespaceAndPath(TechEnlightenmentMod.MOD_ID, "save_notepad")
    );
    public static final StreamCodec<RegistryFriendlyByteBuf, SaveNotepadPayload> STREAM_CODEC =
            StreamCodec.composite(
                    BlockPos.STREAM_CODEC,
                    SaveNotepadPayload::computerPos,
                    ByteBufCodecs.STRING_UTF8,
                    SaveNotepadPayload::text,
                    SaveNotepadPayload::new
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
                || this.text == null
                || this.text.length() > 2048) {
            return;
        }
        if (player.level().getBlockEntity(this.computerPos) instanceof ComputerBlockEntity computer
                && computer.isPowered()
                && computer.isOsInstalled()) {
            computer.setNotepadText(this.text);
            player.displayClientMessage(Component.literal("Note saved."), true);
        }
    }
}
