package com.crimsoncrips.alexsmobsinteraction.client;

import com.crimsoncrips.alexsmobsinteraction.networking.EagleBombPacket;
import com.github.alexthe666.alexsmobs.entity.EntityBaldEagle;
import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.client.event.RegisterKeyMappingsEvent;
import net.minecraftforge.client.settings.KeyConflictContext;
import com.crimsoncrips.alexsmobsinteraction.networking.AMIPacketHandler;


public class AMIKeyMappings {

    public static final KeyMapping DROP_BOMB = new KeyMapping(
            "key.alexsmobsinteraction.drop_bomb",
            KeyConflictContext.IN_GAME,
            InputConstants.Type.KEYSYM,
            InputConstants.KEY_I,
            "key.categories.alexsmobsinteraction"
    );


    public static void register(RegisterKeyMappingsEvent event) {
        event.register(DROP_BOMB);
    }

    public static void onClientTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) {
            return;
        }
        while (DROP_BOMB.consumeClick()) {
            if (Minecraft.getInstance().getCameraEntity() instanceof EntityBaldEagle eagle) {
                AMIPacketHandler.sendToServer(new EagleBombPacket(eagle.getId()));
            }
        }

    }

}
