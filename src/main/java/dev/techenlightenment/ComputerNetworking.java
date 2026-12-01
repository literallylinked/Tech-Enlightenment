package dev.techenlightenment;

import dev.techenlightenment.network.PlayYoutubePayload;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;

public final class ComputerNetworking {
    private ComputerNetworking() {
    }

    public static void register(RegisterPayloadHandlersEvent event) {
        PayloadRegistrar registrar = event.registrar("1");
        registrar.playToServer(PlayYoutubePayload.TYPE, PlayYoutubePayload.STREAM_CODEC, PlayYoutubePayload::handle);
    }
}
