package com.crimsoncrips.alexsmobsinteraction.server.attachment;

import net.minecraft.network.FriendlyByteBuf;

public interface SyncCodec<T> {

    SyncCodec<Integer> VAR_INT = of(FriendlyByteBuf::writeVarInt, FriendlyByteBuf::readVarInt);
    SyncCodec<Long> VAR_LONG = of(FriendlyByteBuf::writeVarLong, FriendlyByteBuf::readVarLong);
    SyncCodec<Float> FLOAT = of(FriendlyByteBuf::writeFloat, FriendlyByteBuf::readFloat);
    SyncCodec<Boolean> BOOL = of(FriendlyByteBuf::writeBoolean, FriendlyByteBuf::readBoolean);
    SyncCodec<String> STRING_UTF8 = of(FriendlyByteBuf::writeUtf, FriendlyByteBuf::readUtf);

    void encode(FriendlyByteBuf buf, T value);

    T decode(FriendlyByteBuf buf);

    static <T> SyncCodec<T> of(Encoder<T> encoder, Decoder<T> decoder) {
        return new SyncCodec<>() {
            @Override
            public void encode(FriendlyByteBuf buf, T value) {
                encoder.encode(buf, value);
            }

            @Override
            public T decode(FriendlyByteBuf buf) {
                return decoder.decode(buf);
            }
        };
    }

    interface Encoder<T> {
        void encode(FriendlyByteBuf buf, T value);
    }

    interface Decoder<T> {
        T decode(FriendlyByteBuf buf);
    }
}
