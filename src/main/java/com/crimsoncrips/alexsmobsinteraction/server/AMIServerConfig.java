package com.crimsoncrips.alexsmobsinteraction.server;

import net.minecraftforge.common.ForgeConfigSpec;

import java.util.Set;

public class AMIServerConfig {
    public final ForgeConfigSpec.BooleanValue DART_EFFECTS_ENABLED;
    public final ForgeConfigSpec.BooleanValue ASCENDER_ENABLED;
    public final ForgeConfigSpec.BooleanValue BANANA_SHEAR_ENABLED;
    public final ForgeConfigSpec.BooleanValue BIRD_BOMBING_ENABLED;
    public final ForgeConfigSpec.BooleanValue BLEEDING_HUNGER_ENABLED;
    public final ForgeConfigSpec.BooleanValue HEMOGENICISM_ENABLED;
    public final ForgeConfigSpec.BooleanValue BRUSHED_ENABLED;
    public final ForgeConfigSpec.BooleanValue BURROW_AWAY_ENABLED;
    public final ForgeConfigSpec.BooleanValue EGG_ATTACK_ENABLED;
    public final ForgeConfigSpec.BooleanValue SCENTED_INTERACTION_ENABLED;
    public final ForgeConfigSpec.BooleanValue COCKROACH_CHAMBER_ENABLED;
    public final ForgeConfigSpec.BooleanValue COCKROACH_MUTATION_ENABLED;
    public final ForgeConfigSpec.BooleanValue COMBUSTIBLE_ENABLED;
    public final ForgeConfigSpec.BooleanValue COSMAW_WEAKENED_ENABLED;
    public final ForgeConfigSpec.BooleanValue DEVILS_FISHING_INDUSTRY;
    public final ForgeConfigSpec.BooleanValue DIMENSIONAL_LODESTONE_ENABLED;
    public final ForgeConfigSpec.BooleanValue VOID_WORM_REWORK_ENABLED;
    public final ForgeConfigSpec.BooleanValue TUSKED_TERRITORIAL_ENABLED;
    public final ForgeConfigSpec.BooleanValue ELEPHANT_TRAMPLE_ENABLED;
    public final ForgeConfigSpec.BooleanValue EMOTIONAL_REMEMEMBRANCE_ENABLED;
    public final ForgeConfigSpec.BooleanValue ENDERIOPHAGE_ADAPTION_ENABLED;
    public final ForgeConfigSpec.BooleanValue FARSEER_ALTERING_ENABLED;
    public final ForgeConfigSpec.BooleanValue FLOWERING_ATTRACTION_ENABLED;
    public final ForgeConfigSpec.BooleanValue FLUTTER_SHEAR_ENABLED;
    public final ForgeConfigSpec.BooleanValue FLUTTER_POLLINATION_ENABLED;
    public final ForgeConfigSpec.BooleanValue TRANSFORMATION_ENABLED;
    public final ForgeConfigSpec.BooleanValue FOOD_FX_ENABLED;
    public final ForgeConfigSpec.BooleanValue FREDDYABLE_ENABLED;
    public final ForgeConfigSpec.BooleanValue TAMED_FRIENDLIES_ENABLED;
    public final ForgeConfigSpec.BooleanValue GUSTING_ENABLED;
    public final ForgeConfigSpec.BooleanValue HASTY_CARVING_ENABLED;
    public final ForgeConfigSpec.BooleanValue HELD_FOOD_ENABLED;
    public final ForgeConfigSpec.BooleanValue INFECT_INTERACTION_ENABLED;
    public final ForgeConfigSpec.BooleanValue ANT_WAR_ENABLED;
    public final ForgeConfigSpec.BooleanValue LEOPARD_DESIRES_ENABLED;
    public final ForgeConfigSpec.BooleanValue LIGHT_FEAR_ENABLED;
    public final ForgeConfigSpec.BooleanValue MAGGOT_FISHING_ENABLED;
    public final ForgeConfigSpec.BooleanValue MIGHT_UPGRADE_ENABLED;
    public final ForgeConfigSpec.BooleanValue MIMICKRY_ENABLED;
    public final ForgeConfigSpec.BooleanValue MIMICUBE_MITOSIS_ENABLED;
    public final ForgeConfigSpec.BooleanValue MIMICREAM_COPIES_ENABLED;
    public final ForgeConfigSpec.BooleanValue MOSS_PROPOGATION_ENABLED;
    public final ForgeConfigSpec.BooleanValue MURMUR_REGROW_ENABLED;
    public final ForgeConfigSpec.BooleanValue OBSIDIAN_EXTRACT_ENABLED;
    public final ForgeConfigSpec.BooleanValue DAY_POLINATION_ENABLED;
    public final ForgeConfigSpec.BooleanValue VISIONARY_ENABLED;
    public final ForgeConfigSpec.BooleanValue WEATHER_FORECAST_ENABLED;
    public final ForgeConfigSpec.BooleanValue RANGED_AGGRO_ENABLED;
    public final ForgeConfigSpec.BooleanValue ROLLING_THUNDER_ENABLED;
    public final ForgeConfigSpec.BooleanValue SNATCH_INTERACTION_ENABLED;
    public final ForgeConfigSpec.BooleanValue BODY_SHIELDING_ENABLED;
    public final ForgeConfigSpec.BooleanValue SKREECHER_WARD_ENABLED;
    public final ForgeConfigSpec.BooleanValue SKREECH_YOUR_LAST_ENABLED;
    public final ForgeConfigSpec.BooleanValue SNAPPING_DORMANCY_ENABLED;
    public final ForgeConfigSpec.BooleanValue SNOW_LUCK_ENABLED;
    public final ForgeConfigSpec.BooleanValue HONEYLESS_HUNTING_ENABLED;
    public final ForgeConfigSpec.BooleanValue STRADDLE_SCAVENGE_ENABLED;
    public final ForgeConfigSpec.BooleanValue JUDGEMENTAL_RETURNS_ENABLED;
    public final ForgeConfigSpec.BooleanValue TENDON_GRAB_ENABLED;
    public final ForgeConfigSpec.BooleanValue TERRAPIN_STOMP_ENABLED;
    public final ForgeConfigSpec.BooleanValue THROWABLE_PUPI_ENABLED;
    public final ForgeConfigSpec.BooleanValue ZOGLINNED_ENABLED;
    public final ForgeConfigSpec.BooleanValue UNSETTLING_BACKFIRE_ENABLED;
    public final ForgeConfigSpec.BooleanValue UNAVOIDABLE_ENABLED;
    public final ForgeConfigSpec.BooleanValue SOUL_STEAL_ENABLED;
    public final ForgeConfigSpec.BooleanValue WEAVING_WATERS_ENABLED;
    public final ForgeConfigSpec.BooleanValue WITCH_ADDITIONS_ENABLED;
    public final ForgeConfigSpec.BooleanValue WITHERED_SKELEWAG_ENABLED;
    public final ForgeConfigSpec.DoubleValue BLOODED_CHANCE;
    public final ForgeConfigSpec.IntValue STRADDLER_SHOTS_AMOUNT;
    public final ForgeConfigSpec.BooleanValue CAT_VENOM_ENABLED;
    public final ForgeConfigSpec.BooleanValue CROP_FARMING_ENABLED;
    public final ForgeConfigSpec.BooleanValue BLUE_SHELL_ENABLED;
    public final ForgeConfigSpec.BooleanValue ASMONGOLD_ENABLED;
    public final ForgeConfigSpec.BooleanValue ARMAMENTS_ENABLED;
    public final ForgeConfigSpec.BooleanValue ENDERBOOSTING_ENABLED;
    public final ForgeConfigSpec.BooleanValue CONSUME_COMPASS_ENABLED;

    public AMIServerConfig(final ForgeConfigSpec.Builder builder) {
        builder.push("General");
        this.FOOD_FX_ENABLED = buildBoolean(builder, "FOOD_FX_ENABLED", true, "Whether animals that target food recieve the effects of the food they grab");
        this.EGG_ATTACK_ENABLED = buildBoolean(builder, "EGG_ATTACK_ENABLED", true, "Animals with eggs will be hostile to those seen holding their eggs");
        this.TRANSFORMATION_ENABLED = buildBoolean(builder, "TRANSFORMATION_ENABLED", true, "Mob Transformation");
        this.TAMED_FRIENDLIES_ENABLED = buildBoolean(builder, "TAMED_FRIENDLIES_ENABLED", true, "Tamed animals have their behaviors be more passive");
        builder.comment("--Compatibility with Soul Fire--");
        this.COMBUSTIBLE_ENABLED = buildBoolean(builder, "COMBUSTIBLE_ENABLED", true, "Being oiled will cause you to combust more from 'hot' blocks");


        builder.pop();
        builder.push("Mobs");
        builder.push("Vanilla Mob Tweaks");
        this.WITCH_ADDITIONS_ENABLED = buildBoolean(builder, "WITCH_ADDITIONS_ENABLED", true, "Witch drinks poison resistance when poisoned");

        builder.pop();
        builder.push("Alligator Snapping Turtle");
        this.SNAPPING_DORMANCY_ENABLED = buildBoolean(builder, "SNAPPING_DORMANCY_ENABLED", true, "ASTs will sleep unless raining or disturbed");
        this.MOSS_PROPOGATION_ENABLED = buildBoolean(builder, "MOSS_PROPOGATION_ENABLED", true, "ASTs will rarely accumulate moss when raining or within water or grown by bonemealing watered turtles");

        builder.pop();
        builder.push("Bald Eagle");
        builder.comment("--Compatibility with Alexs Caves--");
        this.BIRD_BOMBING_ENABLED = buildBoolean(builder, "BIRD_BOMBING_ENABLED", true, "Bald Eagle can bomb targetted areas when being controlled");

        builder.pop();
        builder.push("Banana Slug");
        this.BANANA_SHEAR_ENABLED = buildBoolean(builder, "BANANA_SHEAR_ENABLED", true, "Banana Slugs can be lethally sheared for bananas");
        builder.pop();
        builder.push("Bone Serpent");
        this.BODY_SHIELDING_ENABLED = buildBoolean(builder, "BODY_SHIELDING_ENABLED", true, "Bone Serpents have their body segments act as a shield to the main body");
        builder.pop();
        builder.push("Bunfungus");
        this.CROP_FARMING_ENABLED = buildBoolean(builder, "CROP_FARMING_ENABLED", true, "Bunfungus harvests crops and heal a bit");
        builder.pop();
        builder.push("Capuchin Monkey");
        this.DART_EFFECTS_ENABLED = buildBoolean(builder, "DART_EFFECTS_ENABLED", true, "Capuchin Monkeys's darts can be applied with potions");
        builder.pop();
        builder.push("Catfish");
        this.CAT_VENOM_ENABLED = buildBoolean(builder, "CAT_VENOM_ENABLED", true, "Catfish has a chance to inflict poison to attackers");
        builder.pop();
        builder.push("Cave Centipede");
        builder.comment("--Compatibility with Curios Light--");
        this.LIGHT_FEAR_ENABLED = buildBoolean(builder, "LIGHT_FEAR_ENABLED", true, "Cave Centipedes fear light and players that hold light, They will attack if attacked");
        builder.pop();
        builder.push("Cockroach");
        this.ASMONGOLD_ENABLED = buildBoolean(builder, "ASMONGOLD_ENABLED", true, "Use 'The Roach Crown',to convert an average cockroach into a king");
        builder.comment("--Requires Alexs Caves--");
        this.COCKROACH_MUTATION_ENABLED = buildBoolean(builder, "COCKROACH_MUTATION_ENABLED", true, "Cockroaches will mutate into Gammaroaches from Alex's Caves when in the Toxic Caves (if the mod is present)");

        builder.pop();
        builder.push("Cosmaw");
        this.COSMAW_WEAKENED_ENABLED = buildBoolean(builder, "COSMAW_WEAKENED_ENABLED", true, "Cosmaws will get weak when they carry a heavy player, while weak, they cannot carry their owners at all");
        builder.pop();
        builder.push("Crimson Mosquito");
        this.BLOODED_CHANCE = buildDouble(builder, "BLOODED_CHANCE", 0.2,0.0,1.0, "Chance of crimson mosquitoes to spawn with blood inside them");
        builder.comment("--Compatibility with Biomes Of Plenty--");
        this.HEMOGENICISM_ENABLED = buildBoolean(builder, "HEMOGENICISM_ENABLED", true, "New blood interactions with Crimson Mosquitoes and more");
        builder.pop();
        builder.push("Devils Hole Pupfish");
        this.DEVILS_FISHING_INDUSTRY = buildBoolean(builder, "DEVILS_FISHING_INDUSTRY", true, "Added mechanics with Devil Hole Pupfish in terms of fishing");
        builder.pop();
        builder.push("Elephant");
        this.TUSKED_TERRITORIAL_ENABLED = buildBoolean(builder, "TUSKED_TERRITORIAL_ENABLED", true, "Tusked Elephants fill an alert meter while players linger nearby, attacking once it is full, unless the player holds an Acacia Blossom or the difficulty is Peaceful");
        this.ELEPHANT_TRAMPLE_ENABLED = buildBoolean(builder, "ELEPHANT_TRAMPLE_ENABLED", true, "Tamed Elephants will trample small entities when ridden");
        builder.pop();
        builder.push("Emu");
        this.RANGED_AGGRO_ENABLED = buildBoolean(builder, "RANGED_AGGRO_ENABLED", true, "Emus will attack any that are seen with a ranged weapon");
        builder.pop();
        builder.push("Endergrade");
        this.UNAVOIDABLE_ENABLED = buildBoolean(builder, "UNAVOIDABLE_ENABLED", true, "Endergrade and its passengers are immune to the void");
        this.ENDERBOOSTING_ENABLED = buildBoolean(builder, "ENDERBOOSTING_ENABLED", true, "Endergrades can be boosted with a chorus fruit on a stick");

        builder.pop();
        builder.push("Enderiophage");
        this.INFECT_INTERACTION_ENABLED = buildBoolean(builder, "INFECT_INTERACTION_ENABLED", true, "Added interaction with Enderiophage infection");
        this.ENDERIOPHAGE_ADAPTION_ENABLED = buildBoolean(builder, "ENDERIOPHAGE_ADAPTION_ENABLED", true, "Enderiophage when created will adapt to their dimension");

        builder.pop();
        builder.push("Farseer");
        this.ASCENDER_ENABLED = buildBoolean(builder, "ASCENDER_ENABLED", true, "Farseer parts can be turned into an Ascender, quickly putting you at the peak of where you place it, though trying to transmute one is a terrible idea");
        builder.comment("--Compatibility with Alexs Caves--");
        this.FARSEER_ALTERING_ENABLED = buildBoolean(builder, "FARSEER_ALTERING_ENABLED", true, "Farseer will discombobulate players when targeted,by scrambling their inventory and flashing them with illusions");
        builder.pop();
        builder.push("Flutter");
        this.FLUTTER_SHEAR_ENABLED = buildBoolean(builder, "FLUTTER_SHEAR_ENABLED", true, "Flutter can be sheared for azalea and related");
        this.FLOWERING_ATTRACTION_ENABLED = buildBoolean(builder, "FLOWERING_ATTRACTION_ENABLED", true, "Flutters attract bees and hummingbirds");
        this.FLUTTER_POLLINATION_ENABLED = buildBoolean(builder, "FLUTTER_POLLINATION_ENABLED", true, "Tamed Flutters periodically shoot pollen at nearby plants, bonemealing them");

        builder.pop();
        builder.push("Fly");
        this.SCENTED_INTERACTION_ENABLED = buildBoolean(builder, "SCENTED_INTERACTION_ENABLED", true, "Added interactions with animals and blocks for the fly");
        this.MAGGOT_FISHING_ENABLED = buildBoolean(builder, "MAGGOT_FISHING_ENABLED", true, "Right clicking a maggot onto a fishing rod baits it, the bait is consumed on the next cast and increases luck for fishing");

        builder.pop();
        builder.push("Flying Fish");
        this.WEAVING_WATERS_ENABLED = buildBoolean(builder, "WEAVING_WATERS_ENABLED", true, "Flying Fish Boots's mechanics are changed to be more fluid and based on speed and look angle");
        
        builder.pop();
        builder.push("Frilled Shark");
        this.BLEEDING_HUNGER_ENABLED = buildBoolean(builder, "BLEEDING_HUNGER_ENABLED", true, "Frilled Shark will attack players with exsanguination or low on health");
        builder.pop();
        builder.push("Grizzly Bear");
        this.BRUSHED_ENABLED = buildBoolean(builder, "BRUSHED_ENABLED", true, "Grizzlies that are pacified with honey can be brushed for hair");
        this.HONEYLESS_HUNTING_ENABLED = buildBoolean(builder, "HONEYLESS_HUNTING_ENABLED", true, "Grizzlies hunt food differently when havent had honey for a while");
        builder.pop();
        builder.push("Guster");
        this.GUSTING_ENABLED = buildBoolean(builder, "GUSTING_ENABLED", true, "New interactions from gusters, along with a new effect available. Gusters, and anyone with the Gusting effect, catch arrows in their winds, spinning them around and flinging them back at whoever shot them");

        builder.pop();
        builder.push("Hummingbird");
        this.DAY_POLINATION_ENABLED = buildBoolean(builder, "DAY_POLINATION_ENABLED", true, "Humming Birds pollinate only in the day");
        builder.pop();
        builder.push("Kangaroo");
        this.ARMAMENTS_ENABLED = buildBoolean(builder, "ARMAMENTS_ENABLED", true, "Kangaroos can be given totems");
        builder.pop();
        builder.push("Laviathan");
        this.OBSIDIAN_EXTRACT_ENABLED = buildBoolean(builder, "OBSIDIAN_EXTRACT_ENABLED", true, "Obsidian Laviathans can be mined for obsidian, but will cause them slight harm");
        builder.pop();
        builder.push("Leafcutter Ants");
        this.COCKROACH_CHAMBER_ENABLED = buildBoolean(builder, "COCKROACH_CHAMBER_ENABLED", true, "Leafcutter Chambers that are bustling with fungus can burst out cockroaches");
        this.THROWABLE_PUPI_ENABLED = buildBoolean(builder, "THROWABLE_PUPI_ENABLED", true, "Whether leafcutter pupi is throwable that places anthills like normal");
        this.ANT_WAR_ENABLED = buildBoolean(builder, "ANT_WAR_ENABLED", true, "Leafcutters have variants which also causes rivalry");
        builder.pop();
        builder.push("Mimicube");
        this.MIMICKRY_ENABLED = buildBoolean(builder, "MIMICKRY_ENABLED", true, "Mimicubes attempt to mimic targeted player chats");
        this.MIMICUBE_MITOSIS_ENABLED = buildBoolean(builder, "MIMICUBE_MITOSIS_ENABLED", true, "Feeding a Mimicube Mimicream gives it a 20% chance to split into two, rising by 10% after every failed attempt");
        this.MIMICREAM_COPIES_ENABLED = buildBoolean(builder, "MIMICREAM_COPIES_ENABLED", true, "Items copied with Mimicream come out at full durability but with half the maximum, and a copy cannot be copied again");
        builder.pop();
        builder.push("Murmur");
        this.MURMUR_REGROW_ENABLED = buildBoolean(builder, "MURMUR_REGROW_ENABLED", true, "Murmurs can regrow their head and its health is seperated from the main body");
        this.TENDON_GRAB_ENABLED = buildBoolean(builder, "TENDON_GRAB_ENABLED", true, "Tendon Whip can pickup items and xp as it moves for its owner, with the new 'Stretchy Accumulation' enchantment, lashing out at items and xp when no mob is in reach");
        this.UNSETTLING_BACKFIRE_ENABLED = buildBoolean(builder, "UNSETTLING_BACKFIRE_ENABLED", true, "Unsettling Kimono will cause mobs that attack monsters to attack its wearer");

        builder.pop();
        builder.push("Orca");
        this.MIGHT_UPGRADE_ENABLED = buildBoolean(builder, "MIGHT_UPGRADE_ENABLED", true, "Orca's Might can provide temporary neutrality with skelewags");
        builder.pop();
        builder.push("Potoo");
        this.VISIONARY_ENABLED = buildBoolean(builder, "VISIONARY_ENABLED", true, "Potoo give their holder temporary night vision sight when dark enough, without the Night Vision effect");
        this.WEATHER_FORECAST_ENABLED = buildBoolean(builder, "WEATHER_FORECAST_ENABLED", true, "Awake Potoo occasionally call out a sign of incoming rain or thunder");
        builder.pop();
        builder.push("Rain Frog");
        this.BURROW_AWAY_ENABLED = buildBoolean(builder, "BURROW_AWAY_ENABLED", true, "Rainfrogs burrow away when threatened");
        builder.pop();
        builder.push("Rocky Roller");
        this.ROLLING_THUNDER_ENABLED = buildBoolean(builder, "ROLLING_THUNDER_ENABLED", true, "Rolling Thunder allows the player to roll in liquid with the new enchantment 'Rolling Thunder'");
        builder.pop();
        builder.push("Seagull");
        this.SNATCH_INTERACTION_ENABLED = buildBoolean(builder, "SNATCH_INTERACTION_ENABLED", true, "New seagull interaction for stealing food from you");
        builder.comment("--Snatch Interaction--");
        this.HELD_FOOD_ENABLED = buildBoolean(builder,"HELD_FOOD_ENABLED", false, "Seagulls will only snatch food from your main or off hand");
        builder.pop();
        builder.push("Skelewag");
        this.WITHERED_SKELEWAG_ENABLED = buildBoolean(builder, "WITHERED_SKELEWAG_ENABLED", true, "Withered Variant of Skelewag that can spawn within the nether");
        builder.pop();
        builder.push("Skreecher");
        this.SKREECHER_WARD_ENABLED = buildBoolean(builder, "SKREECHER_WARD_ENABLED", true, "Skreecher souls can be used on a Screacher block to allow it to spawn wardens");
        this.SKREECH_YOUR_LAST_ENABLED = buildBoolean(builder, "SKREECH_YOUR_LAST_ENABLED", true, "New potion effect that spawns a Warden on the player's position when it is about to ware off");
        builder.pop();
        builder.push("Snow Leopard");
        this.SNOW_LUCK_ENABLED = buildBoolean(builder, "SNOW_LUCK_ENABLED", true, "Snow Leopard can cause certain animals to drop certain items related to the prey");
        this.LEOPARD_DESIRES_ENABLED = buildBoolean(builder, "LEOPARD_DESIRES_ENABLED", true, "Snow Leopard will hunt weaker moose, but will also mistakenly hunt players with moose headgear");

        builder.pop();
        builder.push("Soul Vulture");
        this.SOUL_STEAL_ENABLED = buildBoolean(builder, "SOUL_STEAL_ENABLED", true, "Soul Vultures no matter what, when attacking a mob will cause its soul level to go up");
        builder.pop();
        builder.push("Straddler");
        this.STRADDLER_SHOTS_AMOUNT = buildInt(builder, "STRADDLER_SHOTS_AMOUNT", 8, 0, Integer.MAX_VALUE, "Straddlers have ammo,once exhausted it requires time to reload (O Disables this feature)");
        this.STRADDLE_SCAVENGE_ENABLED = buildBoolean(builder, "STRADDLE_SCAVENGE_ENABLED", true, "Straddleboards lost to the void give half of their material cost back to their last rider");
        builder.pop();
        builder.push("Sunbird");
        this.JUDGEMENTAL_RETURNS_ENABLED = buildBoolean(builder, "JUDGEMENTAL_RETURNS_ENABLED", true, "Sun Bird effects given to players are changed for the better or the worst");
        builder.pop();
        builder.push("Terrapin");
        this.TERRAPIN_STOMP_ENABLED = buildBoolean(builder, "TERRAPIN_STOMP_ENABLED", true, "Terrapins take damage when a player jumps on them");
        builder.pop();
        builder.push("Tusklin");
        this.ZOGLINNED_ENABLED = buildBoolean(builder, "ZOGLINNED_ENABLED", true, "Tusklin struck by lightning will be converted to zoglins");
        builder.pop();
        builder.push("Void Worm");
        this.VOID_WORM_REWORK_ENABLED = buildBoolean(builder, "VOID_WORM_REWORK_ENABLED", true, "Reworks the Void Worm boss: longer and tougher, eased idle shots, portal charges, portal geysers, crystal encirclements, a split barrage below half health with rejoining splitters, and crystals that can be shot down");
        this.DIMENSIONAL_LODESTONE_ENABLED = buildBoolean(builder, "DIMENSIONAL_LODESTONE_ENABLED", true, "Dimensional Carver can be used to make a portal to a linked lodestone when holding the compass off-hand");
        builder.comment("--Dimensional Lodestone--");
        this.CONSUME_COMPASS_ENABLED = buildBoolean(builder, "CONSUME_COMPASS_ENABLED", true, "The compass linked to a lodestone will be consumed when used to make a portal");
        builder.pop();
        this.HASTY_CARVING_ENABLED = buildBoolean(builder, "HASTY_CARVING_ENABLED", true, "Dimensional Carver speeds up with haste");

        builder.pop();
        builder.push("Easter eggs");
        this.FREDDYABLE_ENABLED = buildBoolean(builder, "FREDDYABLE_ENABLED", true, "Grizzlies will turn to Freddy Fazbear when named such");
        this.EMOTIONAL_REMEMEMBRANCE_ENABLED = buildBoolean(builder, "EMOTIONAL_REMEMEMBRANCE_ENABLED", true, "Crocodile has a halo when named 'Wally'");
        this.BLUE_SHELL_ENABLED = buildBoolean(builder, "BLUE_SHELL_ENABLED", true, "Blue Shell Terrapin");
        builder.pop();


    }

    private static final Set<String> APPLIES_ON_SPAWN = Set.of(
            "ANT_WAR_ENABLED", "ASMONGOLD_ENABLED", "BLEEDING_HUNGER_ENABLED", "BURROW_AWAY_ENABLED", "CROP_FARMING_ENABLED",
            "DAY_POLINATION_ENABLED", "EGG_ATTACK_ENABLED", "EMOTIONAL_REMEMEMBRANCE_ENABLED", "FLOWERING_ATTRACTION_ENABLED",
            "HEMOGENICISM_ENABLED", "HONEYLESS_HUNTING_ENABLED", "INFECT_INTERACTION_ENABLED", "LEOPARD_DESIRES_ENABLED",
            "LIGHT_FEAR_ENABLED", "MIGHT_UPGRADE_ENABLED", "MURMUR_REGROW_ENABLED", "RANGED_AGGRO_ENABLED",
            "SCENTED_INTERACTION_ENABLED", "SNAPPING_DORMANCY_ENABLED", "SNATCH_INTERACTION_ENABLED", "TAMED_FRIENDLIES_ENABLED",
            "UNSETTLING_BACKFIRE_ENABLED", "VOID_WORM_REWORK_ENABLED");

    private static ForgeConfigSpec.BooleanValue buildBoolean(ForgeConfigSpec.Builder builder, String name, boolean defaultValue, String comment){
        builder.comment(comment).translation(name);
        if (APPLIES_ON_SPAWN.contains(name))
            builder.worldRestart();
        return builder.define(name, defaultValue);
    }

    private static ForgeConfigSpec.IntValue buildInt(ForgeConfigSpec.Builder builder, String name, int defaultValue, int min, int max, String comment){
        return builder.comment(comment).translation(name).defineInRange(name, defaultValue, min, max);
    }

    private static ForgeConfigSpec.DoubleValue buildDouble(ForgeConfigSpec.Builder builder, String name, double defaultValue, double min, double max, String comment){
        return builder.comment(comment).translation(name).defineInRange(name, defaultValue, min, max);
    }
}
