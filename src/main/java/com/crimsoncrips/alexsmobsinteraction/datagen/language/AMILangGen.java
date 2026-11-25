package com.crimsoncrips.alexsmobsinteraction.datagen.language;

import com.crimsoncrips.alexsmobsinteraction.AlexsMobsInteraction;
import com.crimsoncrips.alexsmobsinteraction.server.entity.AMIEntityRegistry;
import com.crimsoncrips.alexsmobsinteraction.server.item.AMIItemRegistry;
import net.minecraft.data.PackOutput;

public class AMILangGen extends AMILangProvider {

	public AMILangGen(PackOutput output) {
		super(output, AlexsMobsInteraction.MODID,"en_us");
	}


	@Override
	protected void addTranslations() {

		this.addAdvancementDesc("acclimate","Acclamation", "Make an inactive shreaker active with a skreecher soul");
		this.addAdvancementDesc("altered","§kEEERRORRR", "§k-§rGet altered by a farseer.§k-§r");
		this.addAdvancementDesc("asmongold","The Roach King", "Give 'The Roach Crown' to a cockroach");
		this.addAdvancementDesc("banana_shear","Banana Shearing", "Shear a banana slug for banana");
		this.addAdvancementDesc("bird_bomb","Bomber Birds", "Drop an explosive, and have a controlled falcon pick it up. Press the drop bomb key to drop it");
		this.addAdvancementDesc("blooded","Blood Stained Earth", "Be inflicted with Blooded effect");
		this.addAdvancementDesc("blue_shell","Shell Of Death", "Launch a volatile blue shell terrapin");
		this.addAdvancementDesc("brushed","Furryous Brushing", "Brush off some hair from a sated grizzly");
		this.addAdvancementDesc("burrow_away","Tactically Retreating", "Attack a rain frog and watch it burrow away to safety");
		this.addAdvancementDesc("combustible","Trials of Flames", "Pour oil in yourself and step into something hot");
		this.addAdvancementDesc("dart_effect","Laced Throwables", "Apply a potion effect onto a dart held by a capuchin monkey");
		this.addAdvancementDesc("day_of_judgement","It Is Day Of Judgement.", "Reach the end of the Skreeching effect, R U N.");
		this.addAdvancementDesc("dimensional_lodestone","Dimensional Lodestone", "Use a lodestone compass to make a portal to the held lodestone's position");
		this.addAdvancementDesc("egg_steal","Eggscape", "Aggro a mob while holding their eggs");
		this.addAdvancementDesc("elephant_trample","Stampeding Herd", "Ride an elephant, to trample smaller entities");
		this.addAdvancementDesc("flutter_shear","Blossoming Death", "Shear a flutter");
		this.addAdvancementDesc("fly_transform","Flying Atrocity", "Mutate a fly into a crimson mosquito with blood sac while blooded");
		this.addAdvancementDesc("gusting","Gusting Through", "Have the gusting effect, speeding you up and summoning mini tornadoes around you");
		this.addAdvancementDesc("heavy_carriage","Cosmawlogical Strength", "Inflict your cosmaw weakness, when carrying you due to heavy armors");
		this.addAdvancementDesc("interrupt_dormancy","Snapped", "Disturb a sleeping snapping turtle");
		this.addAdvancementDesc("light_warding","Average Gamer", "Ward off a cave centipede with light in your hands");
		this.addAdvancementDesc("lightweight","Sandbox Carry Weight", "Using the lightweight enchantment, have a cosmaw effortlessly carry you with heavy armor");
		this.addAdvancementDesc("maggot_fishing","Master Baiter", "Increase your luck by baiting your fishing rod with a maggot");
		this.addAdvancementDesc("mimickry","Mimickry", "Have a mimicube replicate your chat");
		this.addAdvancementDesc("moss_propagation","Moss Farming", "Use bonemeal to propagate a snapping turtle's moss accumulation");
		this.addAdvancementDesc("multidimensional_lodestone","Multi-Dimensional Lodestone", "Make a lodestone portal to go to a different dimension");
		this.addAdvancementDesc("mutate_frog","School Dissections", "Mutate frogs with weakness and warped funguses");
		this.addAdvancementDesc("mutate_mosquito","Geared Mosquito", "Mutate a crimson mosquito with warped muscles while weak");
		this.addAdvancementDesc("observe_dormancy","National Geographic", "Observe a sleeping snapping turtle with a spyglass");
		this.addAdvancementDesc("devil_fish","Devil's Fishing", "Fish up a Devil's Hole Pupfish within its chunk");
		this.addAdvancementDesc("hasty_carving","Hasty Carving", "Carve a portal while on the effects of haste");
		this.addAdvancementDesc("obsidian_extract","Obsidian Mining", "Extract obsidian on a solidified laviathan");
		this.addAdvancementDesc("potoo_vision","Visionary Bird", "Hold a potoo on your hand to give night vision in dark areas");
		this.addAdvancementDesc("ranged_aggro","Emu Strife", "Aggro an emu with a ranged weapon");
		this.addAdvancementDesc("rearming_kill","Reloading, Mistake", "Kill a rearming Straddler");
		this.addAdvancementDesc("reheaded","Re-Beheaded", "Behead a murmur to have its head respawn in a few seconds");
		this.addAdvancementDesc("repel","Mind Over Matter", "Repel the effects of mind altering attacks");
		this.addAdvancementDesc("rolling_thunder","Rolling Thunder!", "Roll through liquid with the 'Rolling Thunder' enchantment for your rocky chestplate");
		this.addAdvancementDesc("root","Alexs Mobs Interaction", "An Interactive Universe");
		this.addAdvancementDesc("sand_weaver","Sand Weaver", "Weave through a guster with the gusting effect");
		this.addAdvancementDesc("stomp","Koopa Projectiles", "Jump on a terrapin, causing damage");
		this.addAdvancementDesc("stretchy_accumulation","Stretchy Accumulation", "Pickup some xp/items with the enchantment 'Stretchy Accumulation' with a tendon whip");
		this.addAdvancementDesc("throw_pupi","Pupigation", "Throw a Leafcutter Pupi to place a new leafcutter colony");
		this.addAdvancementDesc("uncover_roach","Propagation Chambers", "Burst up a cockroach when breaking a leafcutter chamber");
		this.addAdvancementDesc("vassalized","The Chat", "Have Asmongold vassalize more than 20 cockroaches upon conversion");
		this.addAdvancementDesc("venomous_cat","Catbi§kt§rch", "Be inflicted with poison by a catfish");
		this.addAdvancementDesc("void_dweller","Void Dweller", "Ride a endergrade, protecting itself and its rider from the void");
		this.addAdvancementDesc("ender_boost","Ender Boost", "Using a chorus on a stick, propel yourself to victory");
		this.addAdvancementDesc("wally","Emotional Support Alligator", "Name an alligator 'Wally', pacifying it");
		this.addAdvancementDesc("weight_lifting","Weight Lifting", "Get lifted by a guster while weighed down by heavy armor");
		this.addAdvancementDesc("zoglinned","Undeadly Pork", "Convert a tusklin to a zoglin");
		this.addEffect("blooded","Blooded","Reduces Speed, Armor and Strength");
		this.addEffect("farseer_icon","§kERRORR$r","§k------------");
		this.addEffect("gusting","Gusting","Immune to affection with gusts and spawns gusts simultaniously around the player");
		this.addEffect("skreeching","Skreeching","Causes a Warden to spawn when the effect wares off");
		this.addEffectPotionMisc("gusting","Gusting");
		this.addEffectPotionMisc("health_boost","Health Boost");
		this.addEffectPotionMisc("long_gusting","Gusting");
		this.addEffectPotionMisc("skreeching","Skreeching");
		this.addEnchantmentDesc("lightweight","Lightweight", "Cosmaws suffer no penalty when carrying heavy players, and armor no longer weighs you down against a Guster's lift");
		this.addEnchantmentDesc("rolling_thunder","Rolling Thunder", " Roll-through liquids for the rocky chestplate");
		this.addEnchantmentDesc("stabilizer","Stabilizer", "Stabilizes the players mind from entities");
		this.addEnchantmentDesc("stretchy_accumulation","Stretchy Accumulation", "Pickups Item and XP as it hits entities");
		this.addMisc("feature_disabled", "Feature Disabled");
		this.addItem(AMIItemRegistry.ASMON_CROWN, "The Roach Crown");
		this.addItem(AMIItemRegistry.MUTATE_ITEMS, "Mutate Items");
		this.addItem(AMIItemRegistry.ASCENDER, "Ascender");
		this.addEntityType(AMIEntityRegistry.FARSEER_PORTAL, "Ascender");
		this.addEntityType(AMIEntityRegistry.LEAFCUTTER_PUPA, "Leafcutter Ant Pupa");
		this.addEntityType(AMIEntityRegistry.VOID_WORM_DUMMY, "Void Worm Dummy");
		this.add("key.alexsmobsinteraction.drop_bomb", "Falcon Drop Bomb");
		this.add("key.categories.alexsmobsinteraction", "Alexs Mobs Interaction");

		this.addMisc("welcome_toast_message", "Welcome to AMI, to see what is in store for AMI take a gander at the dictionary from Alex's Mobs");
		this.addMisc("warning_message", "WARNING, Do note this mod has some photosensitive visuals, You can disable this warning at the client config");
		this.addMisc("config_title", "Alex's Mobs Interaction Config");
		this.addMisc("config_tab_client", "Client");
		this.addMisc("config_tab_general", "General");
		this.addMisc("config_tab_targets", "Targets");
		this.addMisc("config_note_remote", "Connected to a server, these settings can only be changed on the server");
		this.addMisc("config_note_world", "These settings are saved per world, open a world to change them");
		this.addMisc("config_note_spawn", "* Changes take effect after rejoining the world");
		this.addMisc("animal_interaction", "Animal Interaction");
		this.addMisc("general_features", "General Features");
		this.addMisc("mimicked", "Mimicked");
		this.addMisc("maggot_baited", "Baited with Maggot Amount: %s");
		this.add("commands.alexsmobsinteraction.ursa.success", "Summoned Ursa");
		this.add("boss.alexsmobsinteraction.void_worm.state", "%s: %s");
		this.add("boss.alexsmobsinteraction.void_worm.idle", "Idle");
		this.add("boss.alexsmobsinteraction.void_worm.portal", "Portal Charge");
		this.add("boss.alexsmobsinteraction.void_worm.geyser", "Portal Geysers");
		this.add("boss.alexsmobsinteraction.void_worm.surround", "Void Encirclement");
		this.add("boss.alexsmobsinteraction.void_worm.barrage", "Split Barrage");
		this.add("boss.alexsmobsinteraction.void_worm.recombine", "Recombining");
		this.add("boss.alexsmobsinteraction.void_worm.shattering", "Shattering");
		this.add("commands.alexsmobsinteraction.spinning_seal.success", "Summoned a spinning seal");
		this.add("commands.alexsmobsinteraction.void_worm.success", "Made %s void worm(s) perform %s");
		this.add("commands.alexsmobsinteraction.void_worm.none", "No nearby void worms with a target can perform that ability");
		this.add("commands.alexsmobsinteraction.potoo_forecast.success", "Made %s potoo(s) forecast %s");
		this.add("commands.alexsmobsinteraction.potoo_forecast.none", "No potoos nearby");
		this.add("commands.alexsmobsinteraction.potoo_forecast.clear", "No rain or thunder is coming within the next %s minutes");
		this.add("commands.alexsmobsinteraction.potoo_forecast.unknown", "Unknown forecast: %s");
		this.add("commands.alexsmobsinteraction.potoo_forecast.disabled", "Potoo weather forecasts are disabled in the config");
		this.add("commands.alexsmobsinteraction.upcoming_weather.set", "Set %s to start in %s seconds");
		this.add("commands.alexsmobsinteraction.upcoming_weather.no_cycle", "The doWeatherCycle gamerule is off, so the weather would never change");
		this.add("commands.alexsmobsinteraction.upcoming_weather.query", "Raining: %s, Thundering: %s, rain switches in %ss, thunder switches in %ss, forced clear for %ss");
		this.add("commands.alexsmobsinteraction.void_worm.unknown", "Unknown void worm ability: %s");
		this.add("commands.alexsmobsinteraction.void_worm.disabled", "The void worm rework is disabled");
		this.addMisc("pupa_variant_red", "Colony: Red");
		this.addMisc("pupa_variant_black", "Colony: Black");
		this.addMisc("jade.eagle_carrying", "Carrying %s");
		this.addMisc("jade.bone_serpent_shielded", "Head shielded: %s more hits");
		this.addMisc("jade.bone_serpent_exposed", "Head exposed");
		this.addMisc("jade.holding", "Holding %s");
		this.addMisc("jade.mantis_breaking", "Breaking a block");
		this.addMisc("jade.mantis_cooldown", "Next break in %ss");
		this.addMisc("jade.mantis_ready", "Ready to break");
		this.addMisc("jade.capuchin_dart", "Dart: %s (%ss)");
		this.addMisc("jade.straddler_ammo", "Ammo: %s/%s");
		this.addMisc("jade.straddler_reloading", "Reloading: %ss");
		this.addMisc("jade.flutter_pollination", "Pollen shot in %ss");
		this.addMisc("jade.flutter_pollinating", "Looking for plants");
		this.add("config.jade.plugin_alexsmobsinteraction.mantis_mining", "Mantis Shrimp Mining");
		this.add("config.jade.plugin_alexsmobsinteraction.eagle_carrying", "Bald Eagle Cargo");
		this.add("config.jade.plugin_alexsmobsinteraction.bone_serpent_shield", "Bone Serpent Shield");
		this.add("config.jade.plugin_alexsmobsinteraction.capuchin_dart", "Capuchin Dart Effect");
		this.add("config.jade.plugin_alexsmobsinteraction.straddler_ammo", "Straddler Ammo");
		this.add("config.jade.plugin_alexsmobsinteraction.flutter_pollination", "Flutter Pollination");
		this.addMisc("ascender_disabled", "Ascender Feature is disabled in config");

	}
}
