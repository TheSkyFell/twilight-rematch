package com.mintmachine.rematch;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.mojang.logging.LogUtils;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.SimpleJsonResourceReloadListener;
import net.minecraft.util.GsonHelper;
import net.minecraft.util.profiling.ProfilerFiller;
import org.slf4j.Logger;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * Which bosses can be brought back, read from {@code data/<namespace>/rematch_bosses/*.json}:
 * <pre>{"entity": "twilightforest:naga", "spawner": "twilightforest:naga_boss_spawner", "structure": "twilightforest:naga_courtyard"}</pre>
 * Entries whose entity, spawner block or structure doesn't exist are ignored when used, so packs can list
 * bosses from mods that may not be installed.
 */
public final class RematchBosses extends SimpleJsonResourceReloadListener {
    private static final Logger LOGGER = LogUtils.getLogger();
    private static final Gson GSON = new GsonBuilder().create();
    public static final RematchBosses INSTANCE = new RematchBosses();

    public record Boss(ResourceLocation entity, ResourceLocation spawner, ResourceLocation structure) {}

    private volatile List<Boss> bosses = List.of();
    private volatile Map<ResourceLocation, Boss> byEntity = Map.of();

    private RematchBosses() {
        super(GSON, "rematch_bosses");
    }

    @Override
    protected void apply(Map<ResourceLocation, JsonElement> files, ResourceManager manager, ProfilerFiller profiler) {
        List<Boss> list = new ArrayList<>();
        Map<ResourceLocation, Boss> map = new HashMap<>();
        files.forEach((id, json) -> {
            try {
                JsonObject o = GsonHelper.convertToJsonObject(json, "rematch boss");
                Boss boss = new Boss(
                        ResourceLocation.parse(GsonHelper.getAsString(o, "entity")),
                        ResourceLocation.parse(GsonHelper.getAsString(o, "spawner")),
                        ResourceLocation.parse(GsonHelper.getAsString(o, "structure")));
                list.add(boss);
                map.put(boss.entity(), boss);
            } catch (RuntimeException e) {
                LOGGER.error("[Twilight Rematch] Skipping rematch boss {}: {}", id, e.getMessage());
            }
        });
        bosses = List.copyOf(list);
        byEntity = Map.copyOf(map);
        LOGGER.info("[Twilight Rematch] {} bosses can be fought again", list.size());
    }

    public List<Boss> all() {
        return bosses;
    }

    public Optional<Boss> forEntity(ResourceLocation entity) {
        return Optional.ofNullable(byEntity.get(entity));
    }
}
