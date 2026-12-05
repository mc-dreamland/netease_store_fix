package com.neteasestorefix;

import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;

/**
 * Serverbound "purchase succeeded" notification on {@code storemod:buy}.
 *
 * <p>Wire-compatible with netease_official for 1.20.1: that version registered {@code StoreNotifyMessage}
 * on a Forge SimpleChannel under discriminator 99 without an encoder, so the packet body is that single byte.
 */
public record StoreBuyPayload() implements CustomPacketPayload {
    public static final StoreBuyPayload INSTANCE = new StoreBuyPayload();
    public static final Type<StoreBuyPayload> TYPE = new Type<>(Identifier.fromNamespaceAndPath("storemod", "buy"));

    private static final int LEGACY_DISCRIMINATOR = 99;

    public static final StreamCodec<ByteBuf, StoreBuyPayload> STREAM_CODEC = StreamCodec.of(
        (buf, payload) -> buf.writeByte(LEGACY_DISCRIMINATOR),
        buf -> {
            buf.readByte();
            return INSTANCE;
        });

    @Override
    public Type<StoreBuyPayload> type() {
        return TYPE;
    }
}
