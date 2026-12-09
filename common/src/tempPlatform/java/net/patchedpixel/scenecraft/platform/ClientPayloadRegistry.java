package net.patchedpixel.scenecraft.platform;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

// The public constructor takes a loader event, so it is not declared here. Only the loader creates this class.
public final class ClientPayloadRegistry {
    private ClientPayloadRegistry() {}

    public <T extends CustomPacketPayload> void configurationToClient(CustomPacketPayload.Type<T> type, StreamCodec<? super FriendlyByteBuf, T> codec) {
        throw new UnsupportedOperationException();
    }

    public <T extends CustomPacketPayload> void playToClient(CustomPacketPayload.Type<T> type, StreamCodec<? super FriendlyByteBuf, T> codec) {
        throw new UnsupportedOperationException();
    }
}
