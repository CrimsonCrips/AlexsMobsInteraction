package com.crimsoncrips.alexsmobsinteraction.server;

import net.minecraft.server.level.ServerBossEvent;
import com.crimsoncrips.alexsmobsinteraction.mixins.mobs.void_worm.AMIVoidWormAccessor;
import com.github.alexthe666.alexsmobs.entity.EntityVoidWormPart;
import com.github.alexthe666.alexsmobs.entity.EntityVoidWorm;
import com.crimsoncrips.alexsmobsinteraction.mixins.mobs.flutter.AMIFlutterAccessor;
import com.crimsoncrips.alexsmobsinteraction.compat.ACCompat;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.item.BlockItem;
import com.github.alexthe666.alexsmobs.misc.AMTagRegistry;
import net.minecraft.world.InteractionResult;
import com.crimsoncrips.alexsmobsinteraction.datagen.loottables.AMILootTables;
import com.crimsoncrips.alexsmobsinteraction.misc.FalconBombing;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.EntityTypeTags;
import net.minecraft.world.entity.animal.frog.Frog;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.ShearsItem;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import com.crimsoncrips.alexsmobsinteraction.server.event.AMIEntityTickEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.living.MobSpawnEvent;
import net.minecraftforge.eventbus.api.Event;
import com.crimsoncrips.alexsmobsinteraction.networking.AMIPacketHandler;
import com.crimsoncrips.alexsmobsinteraction.AlexsMobsInteraction;
import com.crimsoncrips.alexsmobsinteraction.compat.BOPCompat;
import com.crimsoncrips.alexsmobsinteraction.compat.CuriosCompat;
import com.crimsoncrips.alexsmobsinteraction.compat.SoulFiredCompat;
import com.crimsoncrips.alexsmobsinteraction.misc.AMIUtils;
import com.crimsoncrips.alexsmobsinteraction.networking.AlterPacket;
import com.crimsoncrips.alexsmobsinteraction.server.effect.AMIEffects;
import com.crimsoncrips.alexsmobsinteraction.server.enchantment.AMIEnchantmentRegistry;
import com.crimsoncrips.alexsmobsinteraction.mixins.mobs.farseer.AMIFarseerAccessor;
import com.crimsoncrips.alexsmobsinteraction.server.item.AMIItemRegistry;
import com.github.alexthe666.alexsmobs.block.AMBlockRegistry;
import com.github.alexthe666.alexsmobs.effect.AMEffectRegistry;
import com.github.alexthe666.alexsmobs.entity.*;
import com.github.alexthe666.alexsmobs.item.AMItemRegistry;
import com.github.alexthe666.alexsmobs.item.ItemDimensionalCarver;
import com.github.alexthe666.alexsmobs.misc.EmeraldsForItemsTrade;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.entity.monster.*;
import net.minecraft.world.entity.npc.VillagerProfession;
import net.minecraft.world.entity.npc.VillagerTrades;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BoneMealItem;
import net.minecraft.world.item.BrushItem;
import net.minecraft.world.item.ItemStack;
import com.crimsoncrips.alexsmobsinteraction.networking.MimicChatPacket;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.world.item.FishingRodItem;
import net.minecraft.world.inventory.ClickAction;
import net.minecraft.util.Unit;
import com.crimsoncrips.alexsmobsinteraction.server.item.AMIDataComponents;
import net.minecraftforge.event.ItemStackedOnOtherEvent;
import net.minecraft.world.item.PickaxeItem;
import net.minecraft.world.item.SpyglassItem;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.event.ServerChatEvent;
import net.minecraftforge.event.entity.EntityStruckByLightningEvent;
import net.minecraftforge.event.entity.living.*;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.event.level.BlockEvent;
import net.minecraftforge.event.level.ExplosionEvent;
import net.minecraftforge.event.village.VillagerTradesEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.ModList;
import com.crimsoncrips.alexsmobsinteraction.networking.WelcomeToastPacket;

import java.util.List;
import java.util.stream.Stream;

import static com.github.alexthe666.alexsmobs.block.BlockLeafcutterAntChamber.FUNGUS;
import static net.minecraft.world.level.block.SculkShriekerBlock.CAN_SUMMON;

public class AMIServerEvents {

    @SubscribeEvent
    public void onItemStackedOnOther(ItemStackedOnOtherEvent event) {
        ItemStack carried = event.getCarriedItem();
        ItemStack rod = event.getStackedOnItem();
        Player player = event.getPlayer();
        if (event.getClickAction() != ClickAction.SECONDARY || !AlexsMobsInteraction.COMMON_CONFIG.MAGGOT_FISHING_ENABLED.get())
            return;
        if (!carried.is(AMItemRegistry.MAGGOT.get()) || !(rod.getItem() instanceof FishingRodItem))
            return;

        var currentAmount = (AMIDataComponents.hasMaggotBait(rod) ? Integer.valueOf(AMIDataComponents.getMaggotBait(rod)) : null);

        AMIDataComponents.setMaggotBait(rod, currentAmount == null ? carried.getCount() : currentAmount + carried.getCount());
        carried.shrink(carried.getCount());
        if (player.level().isClientSide) {
            player.playSound(SoundEvents.BUNDLE_INSERT, 0.8F, 0.8F + player.getRandom().nextFloat() * 0.4F);
        }
        event.setCanceled(true);
    }

    @SubscribeEvent
    public void onEntityFinalizeSpawn(MobSpawnEvent.FinalizeSpawn event) {
        final var entity = event.getEntity();

        if (entity instanceof EntityCrimsonMosquito crimsonMosquito){
            if (crimsonMosquito.getRandom().nextDouble() < AlexsMobsInteraction.COMMON_CONFIG.BLOODED_CHANCE.get()){
                crimsonMosquito.setBloodLevel(crimsonMosquito.getBloodLevel() + 1);
            }
        }

        if (entity instanceof EntityEnderiophage enderiophage && AlexsMobsInteraction.COMMON_CONFIG.ENDERIOPHAGE_ADAPTION_ENABLED.get()){
            enderiophage.setSkinForDimension();
        }


    }

    @SubscribeEvent
    public void tradeEvents(VillagerTradesEvent villagerTradesEvent){
        if (villagerTradesEvent.getType() == VillagerProfession.FISHERMAN) {
            VillagerTrades.ItemListing pupfishBucketTrade = new EmeraldsForItemsTrade(AMItemRegistry.DEVILS_HOLE_PUPFISH_BUCKET.get(), 24, 2, 5);
            VillagerTrades.ItemListing pupfishTrade = (trader, random) -> AlexsMobsInteraction.COMMON_CONFIG.DEVILS_FISHING_INDUSTRY.get() ? pupfishBucketTrade.getOffer(trader, random) : null;
            final var list = villagerTradesEvent.getTrades().get(5);
            list.add(pupfishTrade);
            villagerTradesEvent.getTrades().put(5, list);
        }
    }

    Stream<BlockPos> getNearbySirens(ServerLevel world, int range,EntityBaldEagle baldEagle) {
        return FalconBombing.getNearbySirens(world,range,baldEagle);
    }

    @SubscribeEvent
    public void mobTickEvents(AMIEntityTickEvent.Pre entityTickEvent){
        if (!(entityTickEvent.getEntity() instanceof LivingEntity livingEntity))
            return;
        Level level = livingEntity.level();

        if (livingEntity instanceof EntityCosmaw cosmaw && AlexsMobsInteraction.COMMON_CONFIG.COSMAW_WEAKENED_ENABLED.get()){
            LivingEntity owner = cosmaw.getOwner();
            if (owner != null && cosmaw.hasPassenger(owner) && owner.getArmorValue() > 8 && cosmaw.getRandom().nextDouble() < 0.3){
                AMIUtils.addParticlesAroundSelf(ParticleTypes.SPLASH,cosmaw,1,0.2);
            }
        }

        if (livingEntity instanceof EntityCockroach cockroach && AlexsMobsInteraction.COMMON_CONFIG.COCKROACH_MUTATION_ENABLED.get() && ModList.get().isLoaded("alexscaves")) {
            if (ACCompat.toxicCaves(cockroach)){
                AMIAttachments.setData(cockroach, AMIAttachments.CONVERSION_TIME, AMIAttachments.getData(cockroach, AMIAttachments.CONVERSION_TIME) + 1);
            }
            if (AMIAttachments.getData(cockroach, AMIAttachments.CONVERSION_TIME) > AMIUtils.seconds(18) && !cockroach.level().isClientSide) {
                ACCompat.gammaroach().spawn((ServerLevel) cockroach.level(), BlockPos.containing(cockroach.getPosition(1)), MobSpawnType.MOB_SUMMONED);
                cockroach.remove(Entity.RemovalReason.DISCARDED);
            }
        }

        if ((livingEntity instanceof Frog || livingEntity instanceof EntityRainFrog) && !level.isClientSide && AMIUtils.tickTransforming(livingEntity)){
            LivingEntity entityToSpawn = AMEntityRegistry.WARPED_TOAD.get().spawn((ServerLevel) level, livingEntity.blockPosition(), MobSpawnType.MOB_SUMMONED);
            if (entityToSpawn != null) {
                livingEntity.playSound(SoundEvents.ZOMBIE_VILLAGER_CONVERTED);
                livingEntity.remove(Entity.RemovalReason.DISCARDED);
            }
        }

        if (livingEntity instanceof EntityGrizzlyBear grizzlyBear && AlexsMobsInteraction.COMMON_CONFIG.FREDDYABLE_ENABLED.get() && grizzlyBear.getName().getString().equals("Freddy Fazbear")) {
            grizzlyBear.setAprilFoolsFlag(2);
            grizzlyBear.setTame(false);
            grizzlyBear.setOwnerUUID(null);
        }

        if (livingEntity instanceof EntityFly fly && !level.isClientSide && AMIUtils.tickTransforming(fly)) {
            LivingEntity entityToSpawn = AMEntityRegistry.CRIMSON_MOSQUITO.get().spawn((ServerLevel) level, fly.blockPosition(), MobSpawnType.MOB_SUMMONED);
            if (entityToSpawn instanceof EntityCrimsonMosquito crimsonMosquito) {
                crimsonMosquito.onSpawnFromFly();
                fly.remove(Entity.RemovalReason.DISCARDED);
            }
        }

        if (livingEntity instanceof EntityBaldEagle baldEagle){
            List<String> nukes = List.of(new String[]{"alexscaves:nuclear_bomb","alexscavesexemplified:gamma_nuclear_bomb"});


            if (nukes.contains(baldEagle.getItemInHand(InteractionHand.MAIN_HAND).getItem().toString()) && level instanceof ServerLevel serverLevel){
                for (BlockPos sirenPos : getNearbySirens(serverLevel, 130,baldEagle).toList()){
                    FalconBombing.activateSiren(sirenPos,baldEagle);
                }
            }
        }




        if (AlexsMobsInteraction.COMMON_CONFIG.HEMOGENICISM_ENABLED.get()){
            if (ModList.get().isLoaded("biomesoplenty") && livingEntity.getFeetBlockState().is(BOPCompat.getBOPBlock())) {
                livingEntity.addEffect(new MobEffectInstance(AMIEffects.BLOODED.get(), AMIUtils.seconds(20), 0));
            }

            if (livingEntity.isInWaterRainOrBubble()) {
                AMIUtils.washBlood(livingEntity);
            }

            if (livingEntity.hasEffect(AMEffectRegistry.EXSANGUINATION.get()) && livingEntity.getRandom().nextDouble() < 0.01
                    && !level.getEntitiesOfClass(LivingEntity.class, livingEntity.getBoundingBox().inflate(1.2), entity -> entity != livingEntity).isEmpty()) {
                livingEntity.addEffect(new MobEffectInstance(AMIEffects.BLOODED.get(), AMIUtils.seconds(15), 1));
            }
        }




        if(livingEntity instanceof Player player){

            BlockState feetBlockstate = player.getBlockStateOn();

            if (AlexsMobsInteraction.COMMON_CONFIG.COMBUSTIBLE_ENABLED.get() && player.hasEffect(AMEffectRegistry.OILED.get())){
                if (feetBlockstate.is(Blocks.MAGMA_BLOCK) || feetBlockstate.is(Blocks.CAMPFIRE)) {
                    player.setSecondsOnFire(20);
                    AMIUtils.awardAdvancement(player,"combustible","combust");
                }

                if (feetBlockstate.is(Blocks.SOUL_CAMPFIRE)){
                    if (ModList.get().isLoaded("soul_fire_d")) {
                        SoulFiredCompat.setOnFire(player,20);
                    } else player.setSecondsOnFire(20);
                    AMIUtils.awardAdvancement(player,"combustible","combust");
                }

            }




            if(AlexsMobsInteraction.COMMON_CONFIG.JUDGEMENTAL_RETURNS_ENABLED.get()){

                for (LivingEntity entity : level.getEntitiesOfClass(LivingEntity.class, player.getBoundingBox().inflate(7, 4, 7))) {
                    if (entity.getMobType() == MobType.UNDEAD && !entity.isInWater()) {
                        if (player.hasEffect(AMEffectRegistry.SUNBIRD_BLESSING.get())) {
                            entity.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, AMIUtils.seconds(10), 0));
                            entity.setSecondsOnFire(3);
                        }
                        if (player.hasEffect(AMEffectRegistry.SUNBIRD_CURSE.get())) {
                            entity.addEffect(new MobEffectInstance(MobEffects.DAMAGE_BOOST, AMIUtils.seconds(17.5F), 2));
                            entity.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, AMIUtils.seconds(30), 0));
                        }
                    }
                }
            }



        }



    }

    @SubscribeEvent
    public void mobTickPostEvents(AMIEntityTickEvent.Post entityTickEvent){
        Entity tickingEntity = entityTickEvent.getEntity();
        Level level = tickingEntity.level();

        if (tickingEntity instanceof EntityFarseer farseer) {
            AMIFarseerAltering.tickFarseer(farseer);
        }

        if (tickingEntity instanceof EntityMimicube mimicube && !level.isClientSide) {
            AMIMimicubeMitosis.tick(mimicube);
        }

        if (tickingEntity instanceof EntityEndergrade endergrade) {
            if (AlexsMobsInteraction.COMMON_CONFIG.UNAVOIDABLE_ENABLED.get() && endergrade.getY() < (double) (level.getMinBuildHeight() - 64) && endergrade.getFirstPassenger() instanceof LivingEntity living) {
                AMIUtils.awardAdvancement(living, "void_dweller", "void");
            }
            int boostTime = AMIAttachments.getData(endergrade, AMIAttachments.ENDERGRADE_BOOST);
            if (boostTime > 0) {
                AMIAttachments.setData(endergrade, AMIAttachments.ENDERGRADE_BOOST, --boostTime);
            }
            if (boostTime == 70 && endergrade.getControllingPassenger() instanceof Player player) {
                endergrade.playSound(SoundEvents.FIREWORK_ROCKET_LAUNCH, 1, endergrade.getVoicePitch());
                endergrade.addDeltaMovement(player.getLookAngle().multiply(1.0F, 0.5F, 1.0F).normalize().scale(5F * endergrade.getAttributeValue(Attributes.MOVEMENT_SPEED)));
            }
        }

        if (tickingEntity instanceof EntityFlutter flutter && !level.isClientSide && AlexsMobsInteraction.COMMON_CONFIG.FLUTTER_POLLINATION_ENABLED.get() && flutter.isTame()) {
            long pendingPlant = AMIAttachments.getData(flutter, AMIAttachments.POLLINATE_TARGET);
            if (flutter.getTarget() != null) {
                AMIAttachments.setData(flutter, AMIAttachments.POLLINATE_TARGET, AMIAttachments.NO_BLOCK);
            } else if (pendingPlant != AMIAttachments.NO_BLOCK) {
                if (flutter.shootProgress >= 5) {
                    AMIAttachments.setData(flutter, AMIAttachments.POLLINATE_TARGET, AMIAttachments.NO_BLOCK);
                    BlockPos plant = BlockPos.of(pendingPlant);
                    EntityPollenBall pollenBall = new EntityPollenBall(level, flutter);
                    AMIAttachments.setData(pollenBall, AMIAttachments.BONEMEAL_TARGET, pendingPlant);
                    Vec3 toPlant = Vec3.atCenterOf(plant).subtract(pollenBall.position());
                    pollenBall.shoot(toPlant.x, toPlant.y, toPlant.z, 0.35F, 0F);
                    if (!flutter.isSilent()) {
                        level.playSound(null, flutter.getX(), flutter.getY(), flutter.getZ(), SoundEvents.LLAMA_SPIT, flutter.getSoundSource(), 1.0F, 1.0F + (flutter.getRandom().nextFloat() - flutter.getRandom().nextFloat()) * 0.2F);
                    }
                    level.addFreshEntity(pollenBall);
                }
            } else if (AMIAttachments.getData(flutter, AMIAttachments.POLLINATE_COOLDOWN) > 0) {
                AMIAttachments.setData(flutter, AMIAttachments.POLLINATE_COOLDOWN, AMIAttachments.getData(flutter, AMIAttachments.POLLINATE_COOLDOWN) - 1);
            } else {
                AMIAttachments.setData(flutter, AMIAttachments.POLLINATE_COOLDOWN, AMIUtils.seconds(10) + flutter.getRandom().nextInt(AMIUtils.seconds(10)));
                BlockPos plant = AMIUtils.findPollinatablePlant(flutter, 8, 4);
                if (plant != null) {
                    AMIAttachments.setData(flutter, AMIAttachments.POLLINATE_TARGET, plant.asLong());
                    ((AMIFlutterAccessor) flutter).alexsMobsInteraction$setupShooting();
                }
            }
        }

        if (tickingEntity instanceof EntityVoidWorm voidWorm && !level.isClientSide && voidWorm.isAlive() && AMIVoidWormBoss.enabled()) {
            if (voidWorm.isSplitter()) {
                ServerBossEvent splitterBar = ((AMIVoidWormAccessor) voidWorm).alexsMobsInteraction$getBossInfo();
                if (!splitterBar.getPlayers().isEmpty()) {
                    splitterBar.removeAllPlayers();
                }
                EntityVoidWorm main = AMIVoidWormBoss.getMain(voidWorm);
                if (main == null || AMIAttachments.getData(voidWorm, AMIAttachments.SHATTER_TICKS) > 0 || AMIAttachments.getData(voidWorm, AMIAttachments.SPLIT_TICKS) >= AMIVoidWormBoss.SPLIT_EXPIRE) {
                    if (!voidWorm.isNoAi())
                        voidWorm.setNoAi(true);
                    if (!AMIVoidWormBoss.tickShatterDeath(voidWorm) || !AMIVoidWormBoss.tickShatterDeath(voidWorm))
                        voidWorm.discard();
                } else {
                    AMIAttachments.setData(voidWorm, AMIAttachments.SPLIT_TICKS, AMIAttachments.getData(voidWorm, AMIAttachments.SPLIT_TICKS) + 1);
                    AMIVoidWormBoss.shrinkSplitter(voidWorm);
                    AMIVoidWormBoss.setGlowing(voidWorm, false);
                    if (!voidWorm.isSilent())
                        voidWorm.setSilent(true);
                    voidWorm.setHealth(Math.max(1.0F, voidWorm.getMaxHealth() * main.getHealth() / main.getMaxHealth()));
                    if (voidWorm.getTarget() == null && main.getTarget() != null) {
                        voidWorm.setTarget(main.getTarget());
                    }
                }
            } else {
                AMIVoidWormBoss.updateBossBar(voidWorm);
                AMIVoidWormBoss.setGlowing(voidWorm, true);
                if (AMIVoidWormBoss.getMode(voidWorm) == AMIVoidWormBoss.MODE_RECOMBINE) {
                    int recombineTicks = AMIAttachments.getData(voidWorm, AMIAttachments.RECOMBINE_TICKS) + 1;
                    AMIAttachments.setData(voidWorm, AMIAttachments.RECOMBINE_TICKS, recombineTicks);
                    List<EntityVoidWorm> barrageSplitters = AMIVoidWormBoss.getBarrageSplitters(voidWorm);
                    if (recombineTicks > AMIVoidWormBoss.RECOMBINE_TIMEOUT) {
                        barrageSplitters.forEach(splitter -> AMIVoidWormBoss.rejoin(voidWorm, splitter));
                        barrageSplitters.clear();
                    }
                    if (barrageSplitters.isEmpty()) {
                        AMIVoidWormBoss.setMode(voidWorm, AMIVoidWormBoss.MODE_IDLE);
                        AMIAttachments.setData(voidWorm, AMIAttachments.RECOMBINE_TICKS, 0);
                    }
                }
            }
        }

        if (tickingEntity instanceof EntityCrocodile crocodile && !level.isClientSide) {
            AMIAttachments.setIfChanged(crocodile, AMIAttachments.WALLY, AMIUtils.isWally(crocodile));
        }

        if (tickingEntity instanceof EntityTerrapin terrapin && !level.isClientSide) {
            AMIAttachments.setIfChanged(terrapin, AMIAttachments.BLUE_KOOPA, AMIUtils.isBlueKoopa(terrapin));
        }

        if (tickingEntity instanceof EntityTendonSegment tendonSegment) {
            AMITendonGrab.tickSegment(tendonSegment);
        }

        if (AMITendonGrab.isGrabbable(tickingEntity)) {
            AMITendonGrab.tickCarried(tickingEntity);
        }

        if (tickingEntity instanceof AbstractArrow arrow) {
            AMIGusterRebound.tickArrow(arrow);
        }

        if (!(tickingEntity instanceof LivingEntity livingEntity))
            return;

        if (AMIGusterRebound.canRebound(livingEntity)) {
            AMIGusterRebound.tickHolder(livingEntity);
        }

        if (livingEntity instanceof EntityElephant alertElephant) {
            AMIElephantAlert.tick(alertElephant);
        }

        if (livingEntity instanceof EntityElephant elephant && AlexsMobsInteraction.COMMON_CONFIG.ELEPHANT_TRAMPLE_ENABLED.get()) {
            if (elephant.isTame() && elephant.getFirstPassenger() instanceof Player) {
                for (LivingEntity entity : level.getEntitiesOfClass(LivingEntity.class, elephant.getBoundingBox().expandTowards(0.25, -2, 0.25))) {
                    if (entity != elephant && entity != elephant.getControllingPassenger() && entity.getBbHeight() <= 2.0F) {
                        entity.hurt(elephant.damageSources().mobAttack(elephant), 3);
                        AMIUtils.awardAdvancement(elephant.getFirstPassenger(), "elephant_trample", "trample");
                    }
                }
            }
        }

        if (livingEntity instanceof EntityCentipedeHead centipede && AlexsMobsInteraction.COMMON_CONFIG.LIGHT_FEAR_ENABLED.get()) {
            if (centipede.getTarget() != null && CuriosCompat.hasLight(centipede.getTarget()) && centipede.getLastHurtByMob() != centipede.getTarget()) {
                LivingEntity target = centipede.getTarget();
                centipede.setTarget(null);
                AMIUtils.awardAdvancement(target, "light_warding", "lighted");
            }
        }

        if (livingEntity instanceof EntityStraddler straddler && AlexsMobsInteraction.COMMON_CONFIG.STRADDLER_SHOTS_AMOUNT.get() != 0) {
            if (AMIAttachments.getData(straddler, AMIAttachments.SHOOT_SHOTS) <= 0) {
                AMIAttachments.setData(straddler, AMIAttachments.SHOOT_COOLDOWN, AMIAttachments.getData(straddler, AMIAttachments.SHOOT_COOLDOWN) - 1);
            }
            if (AMIAttachments.getData(straddler, AMIAttachments.SHOOT_COOLDOWN) <= 0 && AMIAttachments.getData(straddler, AMIAttachments.SHOOT_SHOTS) <= 0) {
                AMIAttachments.setData(straddler, AMIAttachments.SHOOT_SHOTS, AlexsMobsInteraction.COMMON_CONFIG.STRADDLER_SHOTS_AMOUNT.get());
                AMIAttachments.setData(straddler, AMIAttachments.SHOOT_COOLDOWN, AMIUtils.seconds(5));
            }
        }

        if (livingEntity instanceof EntityTerrapin terrapin) {
            if (!level.isClientSide && (!terrapin.isInWater() && !terrapin.hasRetreated() || !terrapin.isSpinning())) {
                for (Player player : level.getEntitiesOfClass(Player.class, terrapin.getBoundingBox().inflate(0, 0.15F, 0))) {
                    if ((player.jumping || !player.onGround()) && player.getY() > terrapin.getEyeY() && AlexsMobsInteraction.COMMON_CONFIG.TERRAPIN_STOMP_ENABLED.get()) {
                        AMIUtils.awardAdvancement(player, "stomp", "stomp");
                        terrapin.hurt(player.damageSources().generic(), 2);
                    }
                }
            }
        }

        if (!(livingEntity instanceof Player)) {
            AMIUrsa.tickSwipes(livingEntity);
        }

        if (livingEntity instanceof EntityGrizzlyBear grizzlyBear) {
            AMIUrsa.tick(grizzlyBear);
            if (grizzlyBear.isHoneyed()) {
                AMIAttachments.setData(grizzlyBear, AMIAttachments.NO_HONEY, 0);
            } else {
                AMIAttachments.setData(grizzlyBear, AMIAttachments.NO_HONEY, AMIAttachments.getData(grizzlyBear, AMIAttachments.NO_HONEY) + 1);
            }
        }

        if (livingEntity instanceof EntityAlligatorSnappingTurtle snappingTurtle) {
            if (!level.isClientSide) {
                boolean awake = !AlexsMobsInteraction.COMMON_CONFIG.SNAPPING_DORMANCY_ENABLED.get() || level.isNight() || level.isRaining() || level.isThundering() || snappingTurtle.getTarget() != null || snappingTurtle.isInLove();
                AMIAttachments.setIfChanged(snappingTurtle, AMIAttachments.DAY_SLEEPING, !awake);
            }
            if (!level.isClientSide && AlexsMobsInteraction.COMMON_CONFIG.MOSS_PROPOGATION_ENABLED.get()) {
                if ((level.isRaining() || level.isThundering() || snappingTurtle.isInWater()) && snappingTurtle.getRandom().nextDouble() < 0.0001) {
                    snappingTurtle.setMoss(Math.min(10, snappingTurtle.getMoss() + 1));
                }
            }
        }

        if (livingEntity instanceof EntityLeafcutterAnt leafcutterAnt && !AlexsMobsInteraction.COMMON_CONFIG.ANT_WAR_ENABLED.get() && AMIAttachments.getData(leafcutterAnt, AMIAttachments.VARIANT) == 2) {
            AMIAttachments.setData(leafcutterAnt, AMIAttachments.VARIANT, 1);
        }
    }

    @SubscribeEvent
    public void playerTickEvents(TickEvent.PlayerTickEvent playerTickEvent){
        if (playerTickEvent.phase != TickEvent.Phase.START || !(playerTickEvent.player instanceof ServerPlayer player))
            return;

        AMIUrsa.tickSwipes(player);

        AMIFarseerAltering.tickPlayer(player);

        if (AlexsMobsInteraction.COMMON_CONFIG.SNAPPING_DORMANCY_ENABLED.get()){
            if (player.getUseItem().getItem() instanceof SpyglassItem) {
                Entity lookAt = AMIUtils.getClosestLookingAtEntityFor(player);
                if (lookAt instanceof EntityAlligatorSnappingTurtle snappingTurtle && AMIAttachments.getData(snappingTurtle, AMIAttachments.DAY_SLEEPING)) {
                    AMIUtils.awardAdvancement(player, "observe_dormancy", "observe");
                }
            }
        }
    }


    @SubscribeEvent
    public void playerLogin(PlayerEvent.PlayerLoggedInEvent event) {
        Player player = event.getEntity();

        if (player instanceof ServerPlayer serverPlayer) {
            AMIPacketHandler.sendToPlayer(serverPlayer, new WelcomeToastPacket());


        }
    }
    @SubscribeEvent
    public void onInteractWithEntity(PlayerInteractEvent.EntityInteract event) {
        Player player = event.getEntity();
        ItemStack itemStack = event.getItemStack();
        InteractionHand interactionHand = event.getHand();
        Entity entity = event.getTarget();



        if (AlexsMobsInteraction.COMMON_CONFIG.TRANSFORMATION_ENABLED.get() && entity instanceof LivingEntity livingEntity && (livingEntity instanceof EntityRainFrog || livingEntity instanceof Frog)) {
            if (itemStack.getItem() == Items.WARPED_FUNGUS && livingEntity.hasEffect(MobEffects.WEAKNESS) && !AMIUtils.isTransforming(livingEntity)){
                if (!player.isCreative()) {
                    itemStack.shrink(1);
                }
                AMIUtils.awardAdvancement(player,"mutate_frog","mutate");
                player.swing(interactionHand,true);
                livingEntity.gameEvent(GameEvent.EAT);
                livingEntity.playSound(SoundEvents.GENERIC_EAT, 1, livingEntity.getVoicePitch());
                AMIAttachments.setData(livingEntity, AMIAttachments.TRANSFORMING_TIME, AMIUtils.TRANSFORM_DURATION);
            }
        }

        if (AlexsMobsInteraction.COMMON_CONFIG.BANANA_SHEAR_ENABLED.get() && itemStack.getItem() instanceof ShearsItem && entity instanceof EntityBananaSlug slug) {
            if (!player.isCreative()) {
                itemStack.hurtAndBreak(1, player, breaker -> breaker.broadcastBreakEvent(interactionHand));
            }
            player.swing(interactionHand,true);
            AMIUtils.spawnLoot(AMILootTables.BANANA_SHEAR,slug,player,0);
            slug.playSound(SoundEvents.SHEEP_SHEAR, 1, slug.getVoicePitch());
            slug.discard();
            AMIUtils.awardAdvancement(player,"banana_shear","banana");
        }


        if (entity instanceof EntityBaldEagle eagle && eagle.isOwnedBy(player) && AlexsMobsInteraction.COMMON_CONFIG.BIRD_BOMBING_ENABLED.get()) {
            ItemStack itemStack1 = eagle.getItemInHand(InteractionHand.MAIN_HAND);

            if (FalconBombing.bombs.contains(itemStack.getItem().toString()) && itemStack1.isEmpty()){
                eagle.setItemInHand(InteractionHand.MAIN_HAND,itemStack.copyWithCount(1));
                if (!player.isCreative()) {
                    itemStack.shrink(1);
                }
            }

            if (itemStack.is(Items.SHEARS) && !itemStack1.isEmpty()) {
                eagle.playSound(SoundEvents.SHEEP_SHEAR, 1.0F, eagle.getVoicePitch());
                if (!eagle.level().isClientSide && player instanceof ServerPlayer) {
                    itemStack.hurtAndBreak(1, player, breaker -> breaker.broadcastBreakEvent(interactionHand));
                }

                eagle.spawnAtLocation(eagle.getItemInHand(InteractionHand.MAIN_HAND));
                eagle.setItemInHand(InteractionHand.MAIN_HAND,ItemStack.EMPTY);
            }
        }



    }

    @SubscribeEvent
    public void mobInteractEvents(PlayerInteractEvent.EntityInteract event) {
        Player player = event.getEntity();
        ItemStack itemStack = event.getItemStack();
        InteractionHand hand = event.getHand();
        Entity entity = event.getTarget();
        Level level = event.getLevel();

        if (!entity.isAlive())
            return;

        if (entity instanceof EntityMimicube mimicube && itemStack.is(AMItemRegistry.MIMICREAM.get()) && AMIMimicubeMitosis.enabled() && !AMIMimicubeMitosis.isSplitting(mimicube)) {
            if (!level.isClientSide) {
                AMIMimicubeMitosis.start(mimicube);
                if (!player.isCreative()) {
                    itemStack.shrink(1);
                }
            }
            event.setCancellationResult(InteractionResult.sidedSuccess(level.isClientSide));
            event.setCanceled(true);
            return;
        }

        if (entity instanceof EntityFly fly && AlexsMobsInteraction.COMMON_CONFIG.TRANSFORMATION_ENABLED.get()) {
            if (itemStack.getItem() == AMItemRegistry.BLOOD_SAC.get() && fly.hasEffect(MobEffects.WEAKNESS) && !AMIUtils.isTransforming(fly)){
                if (!player.isCreative()) {
                    itemStack.shrink(1);
                }
                fly.gameEvent(GameEvent.ENTITY_INTERACT);
                fly.gameEvent(GameEvent.EAT);
                fly.playSound(SoundEvents.GENERIC_EAT, 1.0F, fly.getVoicePitch());
                AMIAttachments.setData(fly, AMIAttachments.TRANSFORMING_TIME, AMIUtils.TRANSFORM_DURATION);
                AMIUtils.awardAdvancement(player, "fly_transform", "fly");
            }
        }

        if (entity instanceof EntityCrimsonMosquito crimsonMosquito && AlexsMobsInteraction.COMMON_CONFIG.TRANSFORMATION_ENABLED.get()) {
            if (itemStack.getItem() == AMItemRegistry.WARPED_MUSCLE.get() && crimsonMosquito.hasEffect(MobEffects.WEAKNESS)) {
                if (!player.isCreative()) {
                    itemStack.shrink(1);
                }
                crimsonMosquito.gameEvent(GameEvent.ENTITY_INTERACT);
                crimsonMosquito.playSound(SoundEvents.GENERIC_EAT, 1, crimsonMosquito.getVoicePitch());
                crimsonMosquito.setSick(true);
                player.swing(hand,true);
                AMIUtils.awardAdvancement(player, "mutate_mosquito", "mutate");
            }
        }

        if (entity instanceof EntityLaviathan laviathan && AlexsMobsInteraction.COMMON_CONFIG.OBSIDIAN_EXTRACT_ENABLED.get() && itemStack.getItem() instanceof PickaxeItem && laviathan.isObsidian() && !laviathan.hasBodyGear() && !laviathan.isBaby()) {
            if (!level.isClientSide) {
                AMIAttachments.setData(laviathan, AMIAttachments.RELAVA, true);
                laviathan.setObsidian(false);
                laviathan.playSound(SoundEvents.WITHER_BREAK_BLOCK, 2, laviathan.getVoicePitch());
                AMIUtils.spawnLoot(AMILootTables.OBSIDIAN_EXTRACT,laviathan,player,0);
                itemStack.hurtAndBreak(1, player, breaker -> breaker.broadcastBreakEvent(hand));
                laviathan.hurt(laviathan.damageSources().generic(),10);
                AMIUtils.awardAdvancement(player,"obsidian_extract","extract");
            }
            player.swing(hand);
            event.setCancellationResult(InteractionResult.sidedSuccess(level.isClientSide));
            event.setCanceled(true);
            return;
        }

        if (entity instanceof EntitySkelewag skelewag && AlexsMobsInteraction.COMMON_CONFIG.WITHERED_SKELEWAG_ENABLED.get() && (itemStack.is(Items.COAL) || itemStack.is(Items.CHARCOAL)) && skelewag.getVariant() < 2) {
            if (!player.isCreative()) {
                itemStack.shrink(1);
            }
            player.swing(hand, true);
            player.playSound(SoundEvents.BRUSH_GENERIC, 3, skelewag.getVoicePitch());
            skelewag.setVariant(player.getRandom().nextInt(3, 4));
        }

        if (entity instanceof EntityGrizzlyBear grizzlyBear) {
            if (itemStack.getItem() instanceof BrushItem && AMIUtils.canBrushGrizzly(grizzlyBear, player)) {
                player.startUsingItem(hand);
                event.setCancellationResult(InteractionResult.CONSUME);
                event.setCanceled(true);
            }
        }

        if (entity instanceof EntityFlutter flutter && itemStack.getItem() == Items.SHEARS && AlexsMobsInteraction.COMMON_CONFIG.FLUTTER_SHEAR_ENABLED.get() && !flutter.isTame() && level instanceof ServerLevel) {
            AMIUtils.spawnLoot(AMILootTables.FLUTTER_SHEAR,flutter,player,1);
            if (flutter.isPotted()){
                player.drop(Items.FLOWER_POT.getDefaultInstance(), false);
            }
            player.swing(hand,true);
            if (!player.isCreative()) itemStack.hurtAndBreak(3, player, breaker -> breaker.broadcastBreakEvent(hand));
            flutter.playSound(SoundEvents.SHEEP_SHEAR, 1, flutter.getVoicePitch());
            flutter.discard();
            AMIUtils.awardAdvancement(player,"flutter_shear","flutter");
        }

        if (entity instanceof EntityCrocodile crocodile && AMIAttachments.getData(crocodile, AMIAttachments.WALLY)) {
            AMIUtils.awardAdvancement(player, "wally", "wally");
        }

        if (entity instanceof EntityAlligatorSnappingTurtle snappingTurtle && AlexsMobsInteraction.COMMON_CONFIG.MOSS_PROPOGATION_ENABLED.get() && itemStack.getItem() instanceof BoneMealItem && snappingTurtle.isInWater()) {
            if (!player.isCreative()) {
                itemStack.shrink(1);
            }
            snappingTurtle.gameEvent(GameEvent.ENTITY_INTERACT);
            snappingTurtle.playSound(SoundEvents.BONE_MEAL_USE, 1, 1);
            AMIUtils.addParticlesAroundSelf(ParticleTypes.HAPPY_VILLAGER,snappingTurtle,8,1);
            if (!level.isClientSide && snappingTurtle.getRandom().nextDouble() < 0.05) {
                snappingTurtle.setMoss(Math.min(10, snappingTurtle.getMoss() + 1));
            }
            AMIUtils.awardAdvancement(player,"moss_propagation","propagate");
        }

        if (entity instanceof EntityCockroach cockroach && itemStack.is(AMIItemRegistry.ASMON_CROWN.get()) && AlexsMobsInteraction.COMMON_CONFIG.ASMONGOLD_ENABLED.get()) {
            if (!cockroach.isDancing() && !cockroach.hasMaracas() && !AMIAttachments.getData(cockroach, AMIAttachments.IS_GOD) && AMIUtils.getWorshiping(cockroach) == null) {
                if (!player.isCreative()) {
                    itemStack.shrink(1);
                }
                if (!level.isClientSide){
                    AMIAttachments.setData(cockroach, AMIAttachments.IS_GOD, true);
                    cockroach.refreshDimensions();
                    AMIUtils.awardAdvancement(player, "asmongold", "asmon");

                    cockroach.setCustomName(Component.nullToEmpty("Asmongold"));
                    cockroach.getAttribute(Attributes.ARMOR).setBaseValue(10F);
                    cockroach.getAttribute(Attributes.MAX_HEALTH).setBaseValue(100F);
                    cockroach.getAttribute(Attributes.MOVEMENT_SPEED).setBaseValue(0.10F);
                    cockroach.getAttribute(Attributes.KNOCKBACK_RESISTANCE).setBaseValue(3F);
                    cockroach.setHealth(100);
                    cockroach.setAge(0);
                    cockroach.setPersistenceRequired();

                    int vasalAmount = 0;
                    for (EntityCockroach nearRoaches : level.getEntitiesOfClass(EntityCockroach.class, cockroach.getBoundingBox().inflate(10))) {
                        if (nearRoaches != cockroach && !AMIAttachments.getData(nearRoaches, AMIAttachments.IS_GOD) && AMIUtils.getWorshiping(nearRoaches) == null) {
                            AMIUtils.makeServant(nearRoaches, cockroach);
                            vasalAmount++;
                        }
                    }
                    if (vasalAmount >= 20){
                        AMIUtils.awardAdvancement(player, "vassalized", "vassalize");
                    }
                }
                player.swing(hand);
            }
        }
    }

    @SubscribeEvent
    public void useItemStart(LivingEntityUseItemEvent.Start event) {
        if (event.getItem().getItem() instanceof ItemDimensionalCarver) {
            int speed = AMIUtils.carvingSpeed(event.getEntity());
            if (speed > 1)
                AMIUtils.awardAdvancement(event.getEntity(), "hasty_carving", "haste");
            event.setDuration(Math.max(1, event.getDuration() / speed));
        }
    }

    @SubscribeEvent
    public void rightClickItem(PlayerInteractEvent.RightClickItem event) {
        ItemStack itemStack = event.getItemStack();
        Player player = event.getEntity();
        Level level = event.getLevel();
        InteractionHand hand = event.getHand();

        if (AlexsMobsInteraction.COMMON_CONFIG.ENDERBOOSTING_ENABLED.get() && itemStack.is(AMItemRegistry.CHORUS_ON_A_STICK.get()) && player.getControlledVehicle() instanceof EntityEndergrade entityEndergrade && !player.getCooldowns().isOnCooldown(itemStack.getItem())){
            if (level.isClientSide){
                player.swing(hand);
            }
            AMIUtils.awardAdvancement(player,"ender_boost","ender_boost");
            player.getCooldowns().addCooldown(itemStack.getItem(), AMIUtils.seconds(25));
            AMIAttachments.setData(entityEndergrade, AMIAttachments.ENDERGRADE_BOOST, AMIUtils.seconds(5));
        }
    }

    @SubscribeEvent
    public void onUseItemOnBlock(PlayerInteractEvent.RightClickBlock event) {
        BlockState blockState = event.getEntity().level().getBlockState(event.getPos());
        BlockPos pos = event.getPos();
        Level worldIn = event.getLevel();
        RandomSource random = event.getEntity().getRandom();
        LivingEntity livingEntity = event.getEntity();


        if (AlexsMobsInteraction.COMMON_CONFIG.SKREECHER_WARD_ENABLED.get()){
            if (event.getItemStack().is(AMItemRegistry.SKREECHER_SOUL.get()) && blockState.is(Blocks.SCULK_SHRIEKER) && !blockState.getValue(CAN_SUMMON)) {
                for (int x = 0; x < 5; x++) {
                    for (int z = 0; z < 5; z++) {
                        BlockPos sculkPos = new BlockPos(pos.getX() + x - 2, pos.getY() - 1, pos.getZ() + z - 2);
                        BlockState sculkPosState = worldIn.getBlockState(sculkPos);
                        if (random.nextDouble() < 0.7 && sculkPosState.is(BlockTags.SCULK_REPLACEABLE)) {
                            worldIn.setBlock(sculkPos, Blocks.SCULK.defaultBlockState(), 2);
                            worldIn.scheduleTick(sculkPos, sculkPosState.getBlock(), 8);
                            worldIn.playSound((Player) null, sculkPos, SoundEvents.SCULK_CATALYST_BLOOM, SoundSource.BLOCKS, 2.0F, 0.6F + random.nextFloat() * 0.4F);
                            if (random.nextDouble() < 0.2)
                                worldIn.addParticle(ParticleTypes.SCULK_SOUL, sculkPos.getX() + 0.5, sculkPos.getY() + 1.15, sculkPos.getZ() + 0.5, 0.0, 0.05, 0.0);
                            if (random.nextDouble() < 0.2) for (int i = 0; i < random.nextInt(5); i++)
                                worldIn.addParticle(ParticleTypes.SCULK_CHARGE_POP, sculkPos.getX() + 0.5, sculkPos.getY() + 1.15, sculkPos.getZ() + 0.5, 0 + random.nextGaussian() * 0.02, 0.01 + random.nextGaussian() * 0.02, 0 + random.nextGaussian() * 0.02);
                        }
                    }
                }
                worldIn.playSound(null, pos, SoundEvents.SCULK_SHRIEKER_SHRIEK, SoundSource.AMBIENT, 1, 1);
                worldIn.setBlockAndUpdate(pos, blockState.setValue(CAN_SUMMON, true));
                if (livingEntity instanceof Player player && !player.isCreative())
                    event.getItemStack().shrink(1);
                AMIUtils.addParticlesAroundBlock(ParticleTypes.SCULK_SOUL,pos,worldIn,100);
                AMIUtils.awardAdvancement(livingEntity, "acclimate", "acclimate");
            }

        }


    }



    @SubscribeEvent
    public void mobDeath(LivingDeathEvent livingDeathEvent){
        LivingEntity deadEntity = livingDeathEvent.getEntity();
        LivingEntity murdererEntity = deadEntity.getLastAttacker();

        if (deadEntity instanceof EntityMurmurHead && AlexsMobsInteraction.COMMON_CONFIG.MURMUR_REGROW_ENABLED.get()) {
            AMIUtils.awardAdvancement(livingDeathEvent.getSource().getEntity(), "reheaded", "reheaded");
        }

        if(AlexsMobsInteraction.COMMON_CONFIG.SNOW_LUCK_ENABLED.get()){
            if (murdererEntity instanceof EntitySnowLeopard) {
                RandomSource random = murdererEntity.getRandom();
                AMIUtils.spawnLoot(deadEntity.getLootTable(),deadEntity,deadEntity,random.nextInt(1,2));
            }
        }

        if (deadEntity instanceof EntityStraddler straddler && AMIAttachments.getData(straddler, AMIAttachments.SHOOT_SHOTS) == 0){
            AMIUtils.awardAdvancement(livingDeathEvent.getSource().getEntity(), "rearming_kill", "rearm");
        }
    }

    @SubscribeEvent
    public void livingDamagePost(LivingDamageEvent damageEvent) {
        if (damageEvent.getEntity() instanceof EntityVoidWormPart part && !part.level().isClientSide && AMIVoidWormBoss.enabled()) {
            EntityVoidWorm worm = part.getWorm();
            Entity attacker = damageEvent.getSource().getEntity();
            if (worm != null && !worm.isSplitter() && worm.isAlive() && !(attacker instanceof EntityVoidWorm) && !(attacker instanceof EntityVoidWormPart)) {
                worm.hurt(damageEvent.getSource(), damageEvent.getAmount());
            }
        }
    }

    @SubscribeEvent
    public void singularityInteract(PlayerInteractEvent.RightClickBlock interactEvent) {
        if (AMISingularity.isConsuming(interactEvent.getLevel(), interactEvent.getPos())) {
            interactEvent.setCanceled(true);
            interactEvent.setCancellationResult(InteractionResult.FAIL);
        }
    }

    @SubscribeEvent
    public void singularityBreak(BlockEvent.BreakEvent breakEvent) {
        if (breakEvent.getLevel() instanceof Level level && AMISingularity.isConsuming(level, breakEvent.getPos())) {
            breakEvent.setCanceled(true);
        }
    }

    @SubscribeEvent
    public void singularityExplosion(ExplosionEvent.Detonate explosionEvent) {
        explosionEvent.getAffectedBlocks().removeIf(pos -> AMISingularity.isConsuming(explosionEvent.getLevel(), pos));
    }

    @SubscribeEvent
    public void singularityTick(TickEvent.LevelTickEvent levelTickEvent) {
        if (levelTickEvent.phase == TickEvent.Phase.END && levelTickEvent.level instanceof ServerLevel serverLevel) {
            AMISingularity.tick(serverLevel);
        }
    }

    @SubscribeEvent
    public void livingDrops(LivingDropsEvent dropsEvent) {
        if (dropsEvent.getEntity() instanceof EntityVoidWorm voidWorm && AMIVoidWormBoss.enabled() && (voidWorm.isSplitter() || voidWorm.deathTime < AMIVoidWormBoss.LOOT_DEATH_TIME)) {
            dropsEvent.setCanceled(true);
        }
    }

    @SubscribeEvent
    public void mobAttack(LivingAttackEvent attackEvent){
        if (AMIVoidWormBoss.enabled() && !attackEvent.getEntity().level().isClientSide) {
            EntityVoidWorm splitter = AMIVoidWormBoss.getSplitterOf(attackEvent.getEntity());
            if (splitter != null) {
                attackEvent.setCanceled(true);
                EntityVoidWorm main = AMIVoidWormBoss.getMain(splitter);
                Entity attacker = attackEvent.getSource().getEntity();
                if (main != null && !(attacker instanceof EntityVoidWorm) && !(attacker instanceof EntityVoidWormPart)) {
                    main.hurt(attackEvent.getSource(), attackEvent.getAmount());
                    AMIVoidWormBoss.flashHurt(splitter, attackEvent.getSource());
                }
                return;
            }
        }

        if (AMIAttachments.getData(attackEvent.getEntity(), AMIAttachments.SPINNING_SEAL) && !attackEvent.getSource().is(DamageTypes.GENERIC_KILL)) {
            attackEvent.setCanceled(true);
            return;
        }

        if(attackEvent.getSource().getDirectEntity() instanceof EntitySoulVulture soulVulture && AlexsMobsInteraction.COMMON_CONFIG.SOUL_STEAL_ENABLED.get()){
            soulVulture.setSoulLevel(soulVulture.getSoulLevel() + 1);
        }

        if (attackEvent.getEntity() instanceof EntityAlligatorSnappingTurtle && attackEvent.getSource().getEntity() instanceof Player player){
            AMIUtils.awardAdvancement(player,"interrupt_dormancy","interrupt");
        }

        if (AMIGusterRebound.canRebound(attackEvent.getEntity())
                && (attackEvent.getSource().getDirectEntity() instanceof AbstractArrow || attackEvent.getSource().is(DamageTypes.ARROW))) {
            attackEvent.setCanceled(true);
            return;
        }

    }

    @SubscribeEvent
    public void mobHurt(LivingHurtEvent hurtEvent){
        if (AMIUrsa.isEnraged(hurtEvent.getEntity())) {
            hurtEvent.setAmount(AMIUrsa.enragedDamage(hurtEvent.getAmount()));
        }
    }

    @SubscribeEvent
    public void mobDamaged(LivingDamageEvent damageEvent){
        if (damageEvent.getEntity() instanceof EntityCatfish catfish && damageEvent.getSource().getDirectEntity() instanceof LivingEntity living && AlexsMobsInteraction.COMMON_CONFIG.CAT_VENOM_ENABLED.get() && catfish.getRandom().nextDouble() < 0.4){
            living.addEffect(new MobEffectInstance(MobEffects.POISON, AMIUtils.seconds(5) * (catfish.getCatfishSize() + 1)));
            AMIUtils.awardAdvancement(living,"venomous_cat","venom");
        }

        if (AMIUrsa.isUrsa(damageEvent.getSource().getEntity())) {
            AMIUrsa.addSwipe(damageEvent.getEntity());
        }

        if (damageEvent.getEntity() instanceof EntityGrizzlyBear grizzlyBear && AMIUrsa.isUrsa(grizzlyBear)) {
            AMIUrsa.onUrsaDamaged(grizzlyBear);
        }
    }

    @SubscribeEvent
    public void effectApplicable(MobEffectEvent.Applicable effectEvent){
        if (AMIUrsa.isEnraged(effectEvent.getEntity()) && AMIUrsa.isHarmful(effectEvent.getEffectInstance())) {
            effectEvent.setResult(Event.Result.DENY);
        }
    }

    @SubscribeEvent
    public void talkEvent(ServerChatEvent serverChatEvent){
        Player player = serverChatEvent.getPlayer();

        for (EntityMimicube entity : player.level().getEntitiesOfClass(EntityMimicube.class, player.getBoundingBox().inflate(9))) {
            if (entity != null && entity.getRandom().nextDouble() < 0.8 && entity.getTarget() == player && AlexsMobsInteraction.COMMON_CONFIG.MIMICKRY_ENABLED.get()) {
                String message = serverChatEvent.getMessage().getString();
                char firstLetter = (char) ('a' + player.getRandom().nextInt(26));
                char secondLetter = (char) ('a' + player.getRandom().nextInt(26));
                MutableComponent mimicked = Component.empty();
                for (char letter : message.toCharArray()) {
                    if (letter == firstLetter || letter == secondLetter) {
                        mimicked.append(Component.literal("" + letter + letter).withStyle(ChatFormatting.OBFUSCATED));
                    } else {
                        mimicked.append(String.valueOf(letter));
                    }
                }

                AMIUtils.awardAdvancement(player,"mimickry","mimic");
                AMIPacketHandler.sendToPlayersTrackingEntity(entity, new MimicChatPacket(entity.getId(), mimicked));
            }
        }
    }

    @SubscribeEvent
    public void blockBreak(BlockEvent.BreakEvent breakEvent){
        BlockState blockState = breakEvent.getState();
        Level level = (Level) breakEvent.getLevel();
        if (AlexsMobsInteraction.COMMON_CONFIG.COCKROACH_CHAMBER_ENABLED.get()) {
            if (blockState.is(AMBlockRegistry.LEAFCUTTER_ANT_CHAMBER.get()) && breakEvent.getLevel().getRandom().nextDouble() < 0.1) {
                 if (blockState.getValue(FUNGUS) < 3)
                     return;
                Entity entityToSpawn = (AMEntityRegistry.COCKROACH.get()).spawn((ServerLevel) level, BlockPos.containing(breakEvent.getPos().getX() + 0.5, breakEvent.getPos().getY() + 1.0, breakEvent.getPos().getZ() + 0.5), MobSpawnType.MOB_SUMMONED);
                if (entityToSpawn instanceof EntityCockroach cockroach && breakEvent.getLevel().getRandom().nextDouble() < 0.8)
                    cockroach.setBaby(true);
                if (entityToSpawn != null)
                    AMIUtils.flingFromChamber(entityToSpawn);
                AMIUtils.awardAdvancement(breakEvent.getPlayer(),"uncover_roach","uncover");
            }
        }

    }

    @SubscribeEvent
    public void struckLightning(EntityStruckByLightningEvent lightningEvent){
        if (lightningEvent.getEntity() instanceof EntityTusklin tusklin && AlexsMobsInteraction.COMMON_CONFIG.ZOGLINNED_ENABLED.get()){
            Level level = tusklin.level();
            if (!level.isClientSide) {
                LivingEntity entityToSpawn = EntityType.ZOGLIN.spawn((ServerLevel) level, BlockPos.containing(tusklin.getX() + 0.5, tusklin.getY() + 1.0, tusklin.getZ() + 0.5), MobSpawnType.TRIGGERED);
                if (tusklin.isBaby() && entityToSpawn instanceof Zoglin zoglin) zoglin.setBaby(true);
                tusklin.discard();
            }
            AMIUtils.awardAdvancement(lightningEvent.getLightning().getCause(), "zoglinned", "zoglinned");

        }
    }












}
