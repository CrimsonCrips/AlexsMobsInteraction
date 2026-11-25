package com.crimsoncrips.alexsmobsinteraction.server;

import com.crimsoncrips.alexsmobsinteraction.AlexsMobsInteraction;
import com.crimsoncrips.alexsmobsinteraction.networking.AMIPacketHandler;
import com.crimsoncrips.alexsmobsinteraction.networking.AttachmentSyncPacket;
import com.crimsoncrips.alexsmobsinteraction.server.attachment.AttachmentHolder;
import com.crimsoncrips.alexsmobsinteraction.server.attachment.AttachmentType;
import com.crimsoncrips.alexsmobsinteraction.server.attachment.SyncCodec;
import com.mojang.serialization.Codec;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.Tag;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.Util;
import net.minecraft.core.UUIDUtil;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;
import java.util.function.Supplier;

public class AMIAttachments {

    private static final Map<String, AttachmentType<?>> BY_ID = new HashMap<>();

    public static final Supplier<AttachmentType<Integer>> SWIPES = register("swipes", () -> AttachmentType.builder(() -> 0).serialize(Codec.INT, value -> value != 0).sync((holder, player) -> holder == player, SyncCodec.VAR_INT).build());
    public static final Supplier<AttachmentType<Integer>> SWIPE_DELAY = savedInt("swipe_delay", 0);
    public static final Supplier<AttachmentType<Integer>> NO_HONEY = savedInt("no_honey", 0);
    public static final Supplier<AttachmentType<Integer>> GUST_SPIN = register("gust_spin", () -> AttachmentType.builder(() -> 0).build());
    public static final Supplier<AttachmentType<Integer>> GUST_HOLDER = register("gust_holder", () -> AttachmentType.builder(() -> -1).build());
    public static final Supplier<AttachmentType<Integer>> URSA_FLURRY_TIME = savedInt("ursa_flurry_time", 0);
    public static final Supplier<AttachmentType<Integer>> URSA_FLURRY_COOLDOWN = savedInt("ursa_flurry_cooldown", 0);
    public static final Supplier<AttachmentType<Integer>> URSA_ENRAGE_TIME = syncedInt("ursa_enrage_time", 0);
    public static final Supplier<AttachmentType<Integer>> ORIGIN_ID = savedInt("origin_id", 0);
    public static final Supplier<AttachmentType<Integer>> SHOOT_COOLDOWN = savedInt("shoot_cooldown", 0);
    public static final Supplier<AttachmentType<Integer>> SHOOT_SHOTS = savedInt("shoot_shots", 0);
    public static final Supplier<AttachmentType<Integer>> POTION_LEVEL = savedInt("potion_level", 0);
    public static final Supplier<AttachmentType<Boolean>> URSA_ENRAGED = register("ursa_enraged", () -> AttachmentType.builder(() -> false).serialize(Codec.BOOL, value -> value).build());
    public static final Supplier<AttachmentType<UUID>> CHILD_UUID = savedUUID("child_uuid");
    public static final Supplier<AttachmentType<UUID>> WORSHIPING_UUID = savedUUID("worshiping_uuid");
    public static final Supplier<AttachmentType<Float>> ELEPHANT_ALERT = register("elephant_alert", () -> AttachmentType.builder(() -> 0.0F).sync(SyncCodec.FLOAT).build());
    public static final Supplier<AttachmentType<Integer>> ELEPHANT_ALERT_TARGET = register("elephant_alert_target", () -> AttachmentType.builder(() -> -1).sync(SyncCodec.VAR_INT).build());
    public static final Supplier<AttachmentType<Boolean>> SUSPENDED = register("suspended", () -> AttachmentType.builder(() -> false).serialize(Codec.BOOL, value -> value).build());
    public static final Supplier<AttachmentType<Integer>> TENDON_HOLDER = register("tendon_holder", () -> AttachmentType.builder(() -> -1).sync(SyncCodec.VAR_INT).build());
    public static final Supplier<AttachmentType<Long>> POTOO_VISION_END = register("potoo_vision_end", () -> AttachmentType.builder(() -> 0L).sync(SyncCodec.VAR_LONG).build());
    public static final Supplier<AttachmentType<Long>> MITOSIS_START = register("mitosis_start", () -> AttachmentType.builder(() -> 0L).sync(SyncCodec.VAR_LONG).build());
    public static final Supplier<AttachmentType<Boolean>> MITOSIS_SUCCESS = register("mitosis_success", () -> AttachmentType.builder(() -> false).sync(SyncCodec.BOOL).build());
    public static final Supplier<AttachmentType<Integer>> MITOSIS_FAILS = savedInt("mitosis_fails", 0);
    public static final Supplier<AttachmentType<Boolean>> MITOSIS_FROZE = register("mitosis_froze", () -> AttachmentType.builder(() -> false).serialize(Codec.BOOL, value -> value).build());

    public static final Supplier<AttachmentType<Integer>> TRANSFORMING_TIME = syncedInt("transform_time", 0);
    public static final Supplier<AttachmentType<Boolean>> URSA = syncedBool("ursa");
    public static final Supplier<AttachmentType<Boolean>> IS_GOD = syncedBool("is_god");
    public static final Supplier<AttachmentType<Boolean>> RELAVA = syncedBool("relava");
    public static final Supplier<AttachmentType<Boolean>> COSMAW_WEAKENED = syncedBool("cosmaw_weakened");
    public static final Supplier<AttachmentType<Boolean>> DAY_SLEEPING = syncedBool("day_sleeping");
    public static final Supplier<AttachmentType<Integer>> VARIANT = syncedInt("variant", 0);
    public static final Supplier<AttachmentType<Integer>> TOTEM_INDEX = syncedInt("totem_index", -1);
    public static final Supplier<AttachmentType<Integer>> STALK_DELAY = savedInt("stalk_delay", 0);
    public static final Supplier<AttachmentType<Integer>> ALTER_COOLDOWN = savedInt("alter_cooldown", 0);
    public static final Supplier<AttachmentType<Integer>> CONVERSION_TIME = savedInt("conversion_time", 0);
    public static final Supplier<AttachmentType<Integer>> ENDERGRADE_BOOST = savedInt("endergrade_boost", 0);
    public static final Supplier<AttachmentType<Boolean>> WALLY = syncedBool("wally");
    public static final Supplier<AttachmentType<Boolean>> BLUE_KOOPA = syncedBool("blue_koopa");
    public static final Supplier<AttachmentType<Boolean>> SPINNING_SEAL = syncedBool("spinning_seal");
    public static final Supplier<AttachmentType<Integer>> VOID_WORM_MODE = savedInt("void_worm_mode", 0);
    public static final Supplier<AttachmentType<Integer>> SHATTER_TICKS = register("shatter_ticks", () -> AttachmentType.builder(() -> 0).build());
    public static final Supplier<AttachmentType<Integer>> SHATTER_SEGMENTS = register("shatter_segments", () -> AttachmentType.builder(() -> 0).build());
    public static final Supplier<AttachmentType<Integer>> SHATTER_HEAD_START = register("shatter_head_start", () -> AttachmentType.builder(() -> -1).build());
    public static final Supplier<AttachmentType<Boolean>> SPLITTER_SHRUNK = syncedBool("splitter_shrunk");
    public static final Supplier<AttachmentType<Boolean>> BOSS_SCALED = register("boss_scaled", () -> AttachmentType.builder(() -> false).serialize(Codec.BOOL, value -> value).build());
    public static final Supplier<AttachmentType<Integer>> SPLIT_TICKS = savedInt("split_ticks", 0);
    public static final Supplier<AttachmentType<Integer>> RECOMBINE_TICKS = savedInt("recombine_ticks", 0);
    public static final Supplier<AttachmentType<Boolean>> BARRAGE_SPLITTER = register("barrage_splitter", () -> AttachmentType.builder(() -> false).serialize(Codec.BOOL, value -> value).build());
    public static final Supplier<AttachmentType<Integer>> VOID_SHOT_MODE = syncedInt("void_shot_mode", 0);
    public static final Supplier<AttachmentType<Integer>> VOID_WORM_FORCED_ATTACK = register("void_worm_forced_attack", () -> AttachmentType.builder(() -> -1).build());
    public static final Supplier<AttachmentType<Boolean>> VOID_SHOT_LOST = register("void_shot_lost", () -> AttachmentType.builder(() -> false).build());
    public static final Supplier<AttachmentType<UUID>> PORTAL_OWNER = savedUUID("portal_owner");
    public static final Supplier<AttachmentType<Boolean>> PORTAL_USED = register("portal_used", () -> AttachmentType.builder(() -> false).serialize(Codec.BOOL, value -> value).build());
    public static final Supplier<AttachmentType<Float>> STALK_TIME = register("stalk_time", () -> AttachmentType.builder(() -> 0F).serialize(Codec.FLOAT, value -> value != 0F).sync((holder, player) -> holder == player, SyncCodec.FLOAT).build());
    public static final Supplier<AttachmentType<Integer>> ALTER_TIME = register("alter_time", () -> AttachmentType.builder(() -> 0).serialize(Codec.INT, value -> value != 0).sync((holder, player) -> holder == player, SyncCodec.VAR_INT).build());
    public static final Supplier<AttachmentType<String>> POTION_ID = register("potion_id", () -> AttachmentType.builder(() -> "").serialize(Codec.STRING, value -> !value.isEmpty()).sync(SyncCodec.STRING_UTF8).build());
    public static final Supplier<AttachmentType<String>> PORTAL_DIMENSION = register("portal_dimension", () -> AttachmentType.builder(() -> "").serialize(Codec.STRING, value -> !value.isEmpty()).sync(SyncCodec.STRING_UTF8).build());
    public static final long NO_BLOCK = Long.MIN_VALUE;
    public static final Supplier<AttachmentType<Long>> BONEMEAL_TARGET = register("bonemeal_target", () -> AttachmentType.builder(() -> NO_BLOCK).sync(SyncCodec.VAR_LONG).build());
    public static final Supplier<AttachmentType<Long>> POLLINATE_TARGET = register("pollinate_target", () -> AttachmentType.builder(() -> NO_BLOCK).build());
    public static final Supplier<AttachmentType<Integer>> POLLINATE_COOLDOWN = register("pollinate_cooldown", () -> AttachmentType.builder(() -> 0).build());

    public static int getHolder(Object holder) {
        return getExistingData(holder, TENDON_HOLDER).orElse(-1);
    }

    public static <T> void setIfChanged(Object holder, Supplier<AttachmentType<T>> type, T value) {
        if (!Objects.equals(getData(holder, type), value)) {
            setData(holder, type, value);
        }
    }

    @Nullable
    public static UUID getUUID(Object holder, Supplier<AttachmentType<UUID>> type) {
        return getExistingData(holder, type).filter(uuid -> !Util.NIL_UUID.equals(uuid)).orElse(null);
    }

    public static void setUUID(Object holder, Supplier<AttachmentType<UUID>> type, @Nullable UUID uuid) {
        if (uuid == null) {
            removeData(holder, type);
        } else {
            setData(holder, type, uuid);
        }
    }

    @SuppressWarnings("unchecked")
    public static <T> T getData(Object holder, Supplier<AttachmentType<T>> type) {
        Map<AttachmentType<?>, Object> map = attachments(holder, false);
        AttachmentType<T> attachment = type.get();
        if (map != null && map.containsKey(attachment)) {
            return (T) map.get(attachment);
        }
        return attachment.defaultValue();
    }

    @SuppressWarnings("unchecked")
    public static <T> Optional<T> getExistingData(Object holder, Supplier<AttachmentType<T>> type) {
        Map<AttachmentType<?>, Object> map = attachments(holder, false);
        return map == null ? Optional.empty() : Optional.ofNullable((T) map.get(type.get()));
    }

    public static boolean hasData(Object holder, Supplier<? extends AttachmentType<?>> type) {
        Map<AttachmentType<?>, Object> map = attachments(holder, false);
        return map != null && map.containsKey(type.get());
    }

    @SuppressWarnings("unchecked")
    @Nullable
    public static <T> T setData(Object holder, Supplier<AttachmentType<T>> type, T value) {
        AttachmentType<T> attachment = type.get();
        T previous = (T) attachments(holder, true).put(attachment, value);
        sync((Entity) holder, attachment, value);
        return previous;
    }

    @SuppressWarnings("unchecked")
    @Nullable
    public static <T> T removeData(Object holder, Supplier<AttachmentType<T>> type) {
        Map<AttachmentType<?>, Object> map = attachments(holder, false);
        if (map == null || !map.containsKey(type.get())) {
            return null;
        }
        AttachmentType<T> attachment = type.get();
        T previous = (T) map.remove(attachment);
        sync((Entity) holder, attachment, attachment.defaultValue());
        return previous;
    }

    public static <T> void setLocal(Entity entity, AttachmentType<T> type, T value) {
        attachments(entity, true).put(type, value);
    }

    @Nullable
    public static AttachmentType<?> byId(String id) {
        return BY_ID.get(id);
    }

    @Nullable
    private static Map<AttachmentType<?>, Object> attachments(Object holder, boolean create) {
        return ((AttachmentHolder) holder).alexsMobsInteraction$getAttachments(create);
    }

    private static <T> void sync(Entity entity, AttachmentType<T> type, T value) {
        if (!type.isSynced() || entity.level().isClientSide) {
            return;
        }
        AttachmentSyncPacket packet = new AttachmentSyncPacket(entity.getId(), List.of(AttachmentSyncPacket.entry(type, value)));
        if (type.hasSyncTarget()) {
            if (entity instanceof ServerPlayer self && self.connection != null && type.syncsTo(entity, self)) {
                AMIPacketHandler.sendToPlayer(self, packet);
            }
        } else if (entity instanceof ServerPlayer self) {
            if (self.connection != null) {
                AMIPacketHandler.sendToPlayer(self, packet);
            }
            AMIPacketHandler.sendToPlayersTrackingEntity(entity, packet);
        } else {
            AMIPacketHandler.sendToPlayersTrackingEntity(entity, packet);
        }
    }

    public static void syncAllTo(Entity entity, ServerPlayer player) {
        Map<AttachmentType<?>, Object> map = attachments(entity, false);
        if (map == null || map.isEmpty() || player.connection == null) {
            return;
        }
        List<AttachmentSyncPacket.Entry> entries = new ArrayList<>();
        for (Map.Entry<AttachmentType<?>, Object> entry : map.entrySet()) {
            if (entry.getKey().syncsTo(entity, player)) {
                entries.add(entryOf(entry.getKey(), entry.getValue()));
            }
        }
        if (!entries.isEmpty()) {
            AMIPacketHandler.sendToPlayer(player, new AttachmentSyncPacket(entity.getId(), entries));
        }
    }

    @SuppressWarnings("unchecked")
    private static <T> AttachmentSyncPacket.Entry entryOf(AttachmentType<T> type, Object value) {
        return AttachmentSyncPacket.entry(type, (T) value);
    }

    public static void save(Entity entity, CompoundTag tag) {
        Map<AttachmentType<?>, Object> map = attachments(entity, false);
        if (map == null || map.isEmpty()) {
            return;
        }
        CompoundTag saved = new CompoundTag();
        for (Map.Entry<AttachmentType<?>, Object> entry : map.entrySet()) {
            writeEntry(saved, entry.getKey(), entry.getValue());
        }
        if (!saved.isEmpty()) {
            tag.put(NBT_KEY, saved);
        }
    }

    @SuppressWarnings("unchecked")
    private static <T> void writeEntry(CompoundTag saved, AttachmentType<T> type, Object value) {
        T typed = (T) value;
        Codec<T> codec = type.codec();
        if (codec != null && type.shouldSerialize(typed)) {
            codec.encodeStart(NbtOps.INSTANCE, typed).result().ifPresent(encoded -> saved.put(type.id(), encoded));
        }
    }

    public static void load(Entity entity, CompoundTag tag) {
        if (!tag.contains(NBT_KEY, Tag.TAG_COMPOUND)) {
            return;
        }
        CompoundTag saved = tag.getCompound(NBT_KEY);
        for (String key : saved.getAllKeys()) {
            AttachmentType<?> type = BY_ID.get(key);
            if (type != null && type.codec() != null) {
                readEntry(entity, type, saved.get(key));
            }
        }
    }

    private static <T> void readEntry(Entity entity, AttachmentType<T> type, Tag tag) {
        type.codec().parse(NbtOps.INSTANCE, tag).result().ifPresent(value -> attachments(entity, true).put(type, value));
    }

    private static final String NBT_KEY = AlexsMobsInteraction.MODID + ":attachments";

    private static <T> Supplier<AttachmentType<T>> register(String name, Supplier<AttachmentType<T>> factory) {
        AttachmentType<T> type = factory.get();
        type.setId(name);
        BY_ID.put(name, type);
        return () -> type;
    }

    private static Supplier<AttachmentType<Integer>> savedInt(String name, int defaultValue) {
        return register(name, () -> AttachmentType.builder(() -> defaultValue).serialize(Codec.INT, value -> value != defaultValue).build());
    }

    private static Supplier<AttachmentType<Integer>> syncedInt(String name, int defaultValue) {
        return register(name, () -> AttachmentType.builder(() -> defaultValue).serialize(Codec.INT, value -> value != defaultValue).sync(SyncCodec.VAR_INT).build());
    }

    private static Supplier<AttachmentType<Boolean>> syncedBool(String name) {
        return register(name, () -> AttachmentType.builder(() -> false).serialize(Codec.BOOL, value -> value).sync(SyncCodec.BOOL).build());
    }

    private static Supplier<AttachmentType<UUID>> savedUUID(String name) {
        Supplier<UUID> nil = () -> Util.NIL_UUID;
        return register(name, () -> AttachmentType.builder(nil).serialize(UUIDUtil.CODEC, value -> !Util.NIL_UUID.equals(value)).build());
    }
}
