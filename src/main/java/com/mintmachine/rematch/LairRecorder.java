package com.mintmachine.rematch;

import net.minecraft.core.GlobalPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;

/** Records where a dying Twilight Forest boss came from, so its lair's spawner can be put back later. */
public final class LairRecorder {
    private LairRecorder() {}

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void onDeath(LivingDeathEvent event) {
        if (event.isCanceled()) return;
        LivingEntity entity = event.getEntity();
        if (!(entity.level() instanceof ServerLevel level)) return;
        ResourceLocation type = BuiltInRegistries.ENTITY_TYPE.getKey(entity.getType());
        RematchBosses.INSTANCE.forEntity(type).ifPresent(boss -> {
            GlobalPos home = TwilightLairs.homePoint(entity).orElse(null);
            if (home == null || !home.dimension().equals(level.dimension())) return;
            TwilightLairs.lairAt(level, boss.structure(), home.pos()).ifPresent(start ->
                    LairRecords.get(level.getServer()).put(
                            LairRecords.key(level, boss.structure(), start.getChunkPos()),
                            new LairRecords.Lair(boss.entity(), home.pos())));
        });
    }
}
