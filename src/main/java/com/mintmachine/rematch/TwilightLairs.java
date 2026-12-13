package com.mintmachine.rematch;

import com.mojang.logging.LogUtils;
import net.minecraft.core.BlockPos;
import net.minecraft.core.GlobalPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.StructureStart;
import org.slf4j.Logger;

import java.lang.reflect.Method;
import java.util.Optional;

/**
 * The Twilight Forest parts this mod touches, through their public methods so there is no compile-time dependency:
 * a boss's home point ({@code EnforcedHomePoint#getRestrictionPoint}, the spawner it came from) and a lair's
 * conquered flag ({@code TFStructureStart#isConquered} / {@code #setConquered(boolean, LevelAccessor)}).
 */
public final class TwilightLairs {
    private static final Logger LOGGER = LogUtils.getLogger();
    private TwilightLairs() {}

    /** The lair (structure start) of {@code structure} that contains {@code pos}, if any. */
    public static Optional<StructureStart> lairAt(ServerLevel level, ResourceLocation structure, BlockPos pos) {
        Structure s = level.registryAccess().registryOrThrow(Registries.STRUCTURE).get(structure);
        if (s == null) return Optional.empty();
        StructureStart start = level.structureManager().getStructureAt(pos, s);
        return start.isValid() ? Optional.of(start) : Optional.empty();
    }

    /** Where the boss came from, or empty if it isn't a Twilight Forest boss with a home point. */
    public static Optional<GlobalPos> homePoint(Entity boss) {
        try {
            Method m = boss.getClass().getMethod("getRestrictionPoint");
            Object point = m.invoke(boss);
            return point instanceof GlobalPos gp ? Optional.of(gp) : Optional.empty();
        } catch (ReflectiveOperationException e) {
            return Optional.empty();
        }
    }

    /** True or false for a Twilight Forest lair; empty if the structure start has no conquered flag. */
    public static Optional<Boolean> isConquered(StructureStart start) {
        try {
            return Optional.of((Boolean) start.getClass().getMethod("isConquered").invoke(start));
        } catch (ReflectiveOperationException | ClassCastException e) {
            return Optional.empty();
        }
    }

    public static boolean setConquered(StructureStart start, boolean conquered, LevelAccessor level) {
        try {
            start.getClass().getMethod("setConquered", boolean.class, LevelAccessor.class).invoke(start, conquered, level);
            return true;
        } catch (ReflectiveOperationException e) {
            LOGGER.warn("[Twilight Rematch] Couldn't change the conquered flag of {}: {}", start.getStructure(), e.toString());
            return false;
        }
    }
}
