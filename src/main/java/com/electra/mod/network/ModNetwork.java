package com.electra.mod.network;

import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;

/** Paquets réseau du mod (menu radial). Le réseau d'énergie, lui, ne transite pas par ici. */
public final class ModNetwork {

    /** Version du protocole : à changer si la forme d'un paquet change. */
    private static final String PROTOCOL_VERSION = "1";

    private ModNetwork() {}

    public static void register(RegisterPayloadHandlersEvent event) {
        PayloadRegistrar registrar = event.registrar(PROTOCOL_VERSION);
        registrar.playToServer(SetModePayload.TYPE, SetModePayload.STREAM_CODEC, SetModePayload::handle);
    }
}
