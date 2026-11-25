package com.crimsoncrips.alexsmobsinteraction.server;

import com.crimsoncrips.alexsmobsinteraction.networking.AMIPacketHandler;
import com.crimsoncrips.alexsmobsinteraction.AlexsMobsInteraction;
import com.crimsoncrips.alexsmobsinteraction.misc.AMIUtils;
import com.crimsoncrips.alexsmobsinteraction.mixins.misc.transmutation.AMITransmutationMenuAccessor;
import com.crimsoncrips.alexsmobsinteraction.networking.SingularityScreenPacket;
import com.crimsoncrips.alexsmobsinteraction.server.item.AMIItemRegistry;
import com.github.alexthe666.alexsmobs.block.AMBlockRegistry;
import com.github.alexthe666.alexsmobs.inventory.MenuTransmutationTable;
import com.github.alexthe666.alexsmobs.tileentity.TileEntityTransmutationTable;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraftforge.network.PacketDistributor;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;

public class AMISingularity {

    public static final int CONSUME_TICKS = AMIUtils.seconds(1.75F);
    private static final float EXPLOSION_POWER = 3.0F;

    private static final Map<ResourceKey<Level>, Map<BlockPos, Long>> CONSUMING = new HashMap<>();

    public static boolean enabled() {
        return AlexsMobsInteraction.COMMON_CONFIG.ASCENDER_ENABLED.get();
    }

    public static boolean isAscender(ItemStack stack) {
        return stack.is(AMIItemRegistry.ASCENDER.get());
    }

    public static boolean isConsuming(Level level, BlockPos tablePos) {
        Map<BlockPos, Long> tables = CONSUMING.get(level.dimension());
        return tables != null && tables.containsKey(tablePos);
    }

    public static void consume(ServerLevel level, BlockPos tablePos) {
        if (isConsuming(level, tablePos))
            return;
        CONSUMING.computeIfAbsent(level.dimension(), dimension -> new HashMap<>()).put(tablePos.immutable(), level.getGameTime() + CONSUME_TICKS);
        for (ServerPlayer player : getViewers(level, tablePos)) {
            AMIPacketHandler.sendToPlayer(player, new SingularityScreenPacket());
        }
    }

    public static void tick(ServerLevel level) {
        Map<BlockPos, Long> tables = CONSUMING.get(level.dimension());
        if (tables == null || tables.isEmpty())
            return;
        long now = level.getGameTime();
        List<BlockPos> finished = new ArrayList<>();
        Iterator<Map.Entry<BlockPos, Long>> iterator = tables.entrySet().iterator();
        while (iterator.hasNext()) {
            Map.Entry<BlockPos, Long> entry = iterator.next();
            if (now >= entry.getValue()) {
                finished.add(entry.getKey());
                iterator.remove();
            }
        }
        for (BlockPos tablePos : finished) {
            explode(level, tablePos);
        }
    }

    private static void explode(ServerLevel level, BlockPos tablePos) {
        for (ServerPlayer player : getViewers(level, tablePos)) {
            player.closeContainer();
        }
        if (level.getBlockState(tablePos).is(AMBlockRegistry.TRANSMUTATION_TABLE.get())) {
            level.explode(null, tablePos.getX() + 0.5D, tablePos.getY() + 0.5D, tablePos.getZ() + 0.5D, EXPLOSION_POWER, false, Level.ExplosionInteraction.BLOCK);
        }
    }

    private static List<ServerPlayer> getViewers(ServerLevel level, BlockPos tablePos) {
        List<ServerPlayer> viewers = new ArrayList<>();
        for (ServerPlayer player : level.players()) {
            if (player.containerMenu instanceof MenuTransmutationTable menu && ((AMITransmutationMenuAccessor) menu).alexsMobsInteraction$getTable() != null && ((AMITransmutationMenuAccessor) menu).alexsMobsInteraction$getTable().getBlockPos().equals(tablePos)) {
                viewers.add(player);
            }
        }
        return viewers;
    }
}
