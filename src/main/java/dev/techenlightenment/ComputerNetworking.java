package dev.techenlightenment;

import dev.techenlightenment.network.ComputerActionPayload;
import dev.techenlightenment.network.OpenUrlPayload;
import dev.techenlightenment.network.SaveNotepadPayload;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;

public final class ComputerNetworking {
    private ComputerNetworking() {
    }

    public static void register(RegisterPayloadHandlersEvent event) {
        PayloadRegistrar registrar = event.registrar("1");
        registrar.playToServer(OpenUrlPayload.TYPE, OpenUrlPayload.STREAM_CODEC, OpenUrlPayload::handle);
        registrar.playToServer(ComputerActionPayload.TYPE, ComputerActionPayload.STREAM_CODEC, ComputerActionPayload::handle);
        registrar.playToServer(SaveNotepadPayload.TYPE, SaveNotepadPayload.STREAM_CODEC, SaveNotepadPayload::handle);
    }
}
