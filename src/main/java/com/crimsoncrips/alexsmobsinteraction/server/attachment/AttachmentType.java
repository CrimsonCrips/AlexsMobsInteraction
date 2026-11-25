package com.crimsoncrips.alexsmobsinteraction.server.attachment;

import com.mojang.serialization.Codec;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;

import javax.annotation.Nullable;
import java.util.function.BiPredicate;
import java.util.function.Predicate;
import java.util.function.Supplier;

public final class AttachmentType<T> {

    private String id = "";
    private final Supplier<T> defaultValue;
    @Nullable
    private final Codec<T> codec;
    @Nullable
    private final Predicate<T> shouldSerialize;
    @Nullable
    private final SyncCodec<T> syncCodec;
    @Nullable
    private final BiPredicate<Entity, ServerPlayer> syncTarget;

    private AttachmentType(Builder<T> builder) {
        this.defaultValue = builder.defaultValue;
        this.codec = builder.codec;
        this.shouldSerialize = builder.shouldSerialize;
        this.syncCodec = builder.syncCodec;
        this.syncTarget = builder.syncTarget;
    }

    public static <T> Builder<T> builder(Supplier<T> defaultValue) {
        return new Builder<>(defaultValue);
    }

    public void setId(String id) {
        this.id = id;
    }

    public String id() {
        return id;
    }

    public T defaultValue() {
        return defaultValue.get();
    }

    @Nullable
    public Codec<T> codec() {
        return codec;
    }

    public boolean shouldSerialize(T value) {
        return codec != null && (shouldSerialize == null || shouldSerialize.test(value));
    }

    @Nullable
    public SyncCodec<T> syncCodec() {
        return syncCodec;
    }

    public boolean isSynced() {
        return syncCodec != null;
    }

    public boolean hasSyncTarget() {
        return syncTarget != null;
    }

    public boolean syncsTo(Entity holder, ServerPlayer player) {
        return syncCodec != null && (syncTarget == null || syncTarget.test(holder, player));
    }

    public static final class Builder<T> {
        private final Supplier<T> defaultValue;
        private Codec<T> codec;
        private Predicate<T> shouldSerialize;
        private SyncCodec<T> syncCodec;
        private BiPredicate<Entity, ServerPlayer> syncTarget;

        private Builder(Supplier<T> defaultValue) {
            this.defaultValue = defaultValue;
        }

        public Builder<T> serialize(Codec<T> codec) {
            this.codec = codec;
            return this;
        }

        public Builder<T> serialize(Codec<T> codec, Predicate<T> shouldSerialize) {
            this.codec = codec;
            this.shouldSerialize = shouldSerialize;
            return this;
        }

        public Builder<T> sync(SyncCodec<T> syncCodec) {
            this.syncCodec = syncCodec;
            return this;
        }

        public Builder<T> sync(BiPredicate<Entity, ServerPlayer> syncTarget, SyncCodec<T> syncCodec) {
            this.syncTarget = syncTarget;
            this.syncCodec = syncCodec;
            return this;
        }

        public AttachmentType<T> build() {
            return new AttachmentType<>(this);
        }
    }
}
