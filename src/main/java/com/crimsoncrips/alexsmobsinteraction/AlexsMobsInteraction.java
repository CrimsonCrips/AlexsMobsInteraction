package com.crimsoncrips.alexsmobsinteraction;

import com.crimsoncrips.alexsmobsinteraction.server.attachment.AttachmentSyncEvents;
import com.crimsoncrips.alexsmobsinteraction.server.enchantment.AMIEnchantmentRegistry;
import com.crimsoncrips.alexsmobsinteraction.client.AMIClientConfig;
import com.crimsoncrips.alexsmobsinteraction.client.AMISoundRegistry;
import com.crimsoncrips.alexsmobsinteraction.datagen.AMIDatagen;
import com.crimsoncrips.alexsmobsinteraction.datagen.loottables.AMILootModifiers;
import com.crimsoncrips.alexsmobsinteraction.networking.AMIPacketHandler;
import com.crimsoncrips.alexsmobsinteraction.server.*;
import com.crimsoncrips.alexsmobsinteraction.server.effect.AMIEffects;
import com.crimsoncrips.alexsmobsinteraction.server.entity.AMIEntityRegistry;
import com.crimsoncrips.alexsmobsinteraction.server.item.AMIItemRegistry;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.ModLoadingContext;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.config.ModConfig;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;
import net.minecraftforge.fml.loading.FMLEnvironment;
import net.minecraftforge.common.ForgeConfigSpec;
import net.minecraftforge.common.MinecraftForge;
import org.apache.commons.lang3.tuple.Pair;

import java.util.Locale;

@Mod(AlexsMobsInteraction.MODID)
public class AlexsMobsInteraction {

    public static final String MODID = "alexsmobsinteraction";
    public static final AMICommonProxy PROXY = FMLEnvironment.dist.isClient() ? new AMIClientProxy() : new AMICommonProxy();

    public static final AMIServerConfig COMMON_CONFIG;
    public static final ForgeConfigSpec COMMON_CONFIG_SPEC;

    public static final AMIAddTargetsConfig TARGETS_CONFIG;
    public static final ForgeConfigSpec TARGETS_CONFIG_SPEC;

    public static final AMIClientConfig CLIENT_CONFIG;
    public static final ForgeConfigSpec CLIENT_CONFIG_SPEC;

    static {
        final Pair<AMIServerConfig, ForgeConfigSpec> serverPair = new ForgeConfigSpec.Builder().configure(AMIServerConfig::new);
        COMMON_CONFIG = serverPair.getLeft();
        COMMON_CONFIG_SPEC = serverPair.getRight();
        final Pair<AMIAddTargetsConfig, ForgeConfigSpec> targetPair = new ForgeConfigSpec.Builder().configure(AMIAddTargetsConfig::new);
        TARGETS_CONFIG = targetPair.getLeft();
        TARGETS_CONFIG_SPEC = targetPair.getRight();
        final Pair<AMIClientConfig, ForgeConfigSpec> clientPair = new ForgeConfigSpec.Builder().configure(AMIClientConfig::new);
        CLIENT_CONFIG = clientPair.getLeft();
        CLIENT_CONFIG_SPEC = clientPair.getRight();
    }

    public AlexsMobsInteraction() {
        IEventBus modEventBus = FMLJavaModLoadingContext.get().getModEventBus();
        ModLoadingContext.get().registerConfig(ModConfig.Type.SERVER, COMMON_CONFIG_SPEC, "alexsmobsinteraction-general.toml");
        ModLoadingContext.get().registerConfig(ModConfig.Type.SERVER, TARGETS_CONFIG_SPEC, "alexsmobsinteraction-add_targets.toml");
        ModLoadingContext.get().registerConfig(ModConfig.Type.CLIENT, CLIENT_CONFIG_SPEC, "alexsmobsinteraction-client.toml");

        AMIPacketHandler.register();

        MinecraftForge.EVENT_BUS.register(new AMIServerEvents());
        MinecraftForge.EVENT_BUS.register(new AttachmentSyncEvents());
        MinecraftForge.EVENT_BUS.addListener(AMIAddTargets::onEntityJoinLevel);
        MinecraftForge.EVENT_BUS.addListener(AMIAddGoals::onEntityJoinLevel);
        MinecraftForge.EVENT_BUS.addListener(AMICommands::register);

        AMIEffects.EFFECT_REGISTER.register(modEventBus);
        AMIEffects.POTION_REGISTER.register(modEventBus);
        AMIItemRegistry.DEF_REG.register(modEventBus);
        AMIEnchantmentRegistry.DEF_REG.register(modEventBus);
        AMISoundRegistry.DEF_REG.register(modEventBus);
        AMILootModifiers.LOOT_MODIFIERS.register(modEventBus);
        AMIEntityRegistry.DEF_REG.register(modEventBus);
        modEventBus.addListener(AMIDatagen::generateData);
        modEventBus.addListener(AMIModEvents::addCreativeTabs);
        modEventBus.addListener(AMIModEvents::registerSpawnPlacements);
        modEventBus.addListener(AMIModEvents::registerDatapackRegistries);
        modEventBus.addListener(AMIModEvents::registerAttributes);
        modEventBus.addListener(this::setupCommon);
        modEventBus.addListener(this::setupClient);
        PROXY.init(modEventBus);
        if (FMLEnvironment.dist.isClient()) {
            AMIClientProxy.registerConfigScreen();
        }
    }

    private void setupCommon(FMLCommonSetupEvent event) {
        event.enqueueWork(AMIEffects::registerBrewingRecipes);
    }

    private void setupClient(FMLClientSetupEvent event) {
        event.enqueueWork(PROXY::clientInit);
    }

    public static boolean serverConfigsLoaded() {
        return COMMON_CONFIG_SPEC.isLoaded() && TARGETS_CONFIG_SPEC.isLoaded();
    }

    public static ResourceLocation prefix(String name) {
        return new ResourceLocation(MODID, name.toLowerCase(Locale.ROOT));
    }

    public static void sendNonLocal(Object payload, ServerPlayer player) {
        AMIPacketHandler.sendToPlayer(player, payload);
    }
}
