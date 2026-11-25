package com.crimsoncrips.alexsmobsinteraction.server.event;

import net.minecraft.world.entity.Entity;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.entity.EntityEvent;

public abstract class AMIEntityTickEvent extends EntityEvent {

    protected AMIEntityTickEvent(Entity entity) {
        super(entity);
    }

    public static void firePre(Entity entity) {
        MinecraftForge.EVENT_BUS.post(new Pre(entity));
    }

    public static void firePost(Entity entity) {
        MinecraftForge.EVENT_BUS.post(new Post(entity));
    }

    public static class Pre extends AMIEntityTickEvent {
        public Pre(Entity entity) {
            super(entity);
        }
    }

    public static class Post extends AMIEntityTickEvent {
        public Post(Entity entity) {
            super(entity);
        }
    }
}
