package com.crimsoncrips.alexsmobsinteraction.server;

import com.crimsoncrips.alexsmobsinteraction.networking.AMIPacketHandler;
import com.crimsoncrips.alexsmobsinteraction.AlexsMobsInteraction;
import com.crimsoncrips.alexsmobsinteraction.misc.AMIUtils;
import com.crimsoncrips.alexsmobsinteraction.networking.PotooForecastPacket;
import com.github.alexthe666.alexsmobs.misc.AMSoundRegistry;
import com.github.alexthe666.alexsmobs.entity.EntityPotoo;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.storage.ServerLevelData;
import net.minecraftforge.network.PacketDistributor;

public class AMIPotooForecast {

    public static final int NONE = 0;
    public static final int RAIN = 1;
    public static final int THUNDER = 2;

    public static final int FORECAST_WINDOW = AMIUtils.seconds(300);
    private static final int AVERAGE_INTERVAL = AMIUtils.seconds(30);
    private static final int MOUTH_OPEN = AMIUtils.seconds(1.5F);
    private static final int VISION_DURATION = AMIUtils.seconds(15);

    public static void tickVision(EntityPotoo potoo) {
        if (!AlexsMobsInteraction.COMMON_CONFIG.VISIONARY_ENABLED.get() || potoo.level().isClientSide || !(potoo.getVehicle() instanceof Player player))
            return;
        long gameTime = player.level().getGameTime();
        boolean wasActive = AMIAttachments.getData(player, AMIAttachments.POTOO_VISION_END) > gameTime;
        AMIAttachments.setData(player, AMIAttachments.POTOO_VISION_END, gameTime + VISION_DURATION);
        if (!wasActive) {
            player.level().playSound(null, player.getX(), player.getY(), player.getZ(), SoundEvents.BELL_RESONATE, SoundSource.PLAYERS, 1.0F, 1.0F);
            AMIUtils.addParticlesAroundSelf(ParticleTypes.END_ROD, player, 6, 1);
            AMIUtils.awardAdvancement(player, "potoo_vision", "vision");
        }
    }

    public static void tickForecast(EntityPotoo potoo) {
        if (!AlexsMobsInteraction.COMMON_CONFIG.WEATHER_FORECAST_ENABLED.get() || !(potoo.level() instanceof ServerLevel level) || !potoo.isAlive() || potoo.isSleeping())
            return;
        if (potoo.getRandom().nextInt(AVERAGE_INTERVAL) != 0)
            return;
        int forecast = predict(level);
        if (forecast != NONE)
            announce(potoo, forecast);
    }

    public static void announce(EntityPotoo potoo, int forecast) {
        potoo.openMouth(MOUTH_OPEN);
        potoo.playSound(AMSoundRegistry.POTOO_CALL.get());
        AMIPacketHandler.sendToPlayersTrackingEntity(potoo, new PotooForecastPacket(potoo.getId(), forecast));
    }

    public static int predict(ServerLevel level) {
        if (!level.dimensionType().hasSkyLight() || level.dimensionType().hasCeiling() || !level.getGameRules().getBoolean(GameRules.RULE_WEATHER_CYCLE))
            return NONE;
        if (!(level.getLevelData() instanceof ServerLevelData data) || data.getClearWeatherTime() > 0)
            return NONE;
        int rainTime = data.getRainTime();
        int thunderTime = data.getThunderTime();
        if (!data.isRaining()) {
            if (rainTime <= 0 || rainTime > FORECAST_WINDOW)
                return NONE;
            return thunderingAt(data, rainTime) ? THUNDER : RAIN;
        }
        if (!data.isThundering() && thunderTime > 0 && thunderTime <= FORECAST_WINDOW && thunderTime < rainTime)
            return THUNDER;
        return NONE;
    }

    private static boolean thunderingAt(ServerLevelData data, int ticks) {
        int thunderTime = data.getThunderTime();
        return data.isThundering() ? thunderTime > ticks : thunderTime > 0 && thunderTime <= ticks;
    }
}
