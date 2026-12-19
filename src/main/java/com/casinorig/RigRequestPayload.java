package com.casinorig;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;

/** Client -> server: "open the picker for the dispenser I'm looking at". Carries no data. */
public record RigRequestPayload() implements CustomPacketPayload {
    public static final CustomPacketPayload.Type<RigRequestPayload> TYPE =
            new CustomPacketPayload.Type<>(Identifier.fromNamespaceAndPath("casinorig", "rig_request"));

    public static final StreamCodec<RegistryFriendlyByteBuf, RigRequestPayload> CODEC =
            StreamCodec.unit(new RigRequestPayload());

    @Override
    public CustomPacketPayload.Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
