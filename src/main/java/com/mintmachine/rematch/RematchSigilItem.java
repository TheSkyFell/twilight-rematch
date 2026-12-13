package com.mintmachine.rematch;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.structure.StructureStart;
import net.minecraft.world.phys.AABB;

import java.util.List;
import java.util.Optional;

/** Used on a block inside a conquered Twilight Forest boss lair: puts the boss's spawner back. */
public class RematchSigilItem extends Item {
    public RematchSigilItem(Properties properties) {
        super(properties);
    }

    public enum Outcome { SUCCESS, NOT_IN_LAIR, NOT_CONQUERED, BOSS_ALIVE, ALREADY_BACK, BLOCKED, UNKNOWN_SPAWNER }

    public record Result(Outcome outcome, Component message) {}

    @Override
    public InteractionResult useOn(UseOnContext context) {
        if (!(context.getLevel() instanceof ServerLevel level)) return InteractionResult.SUCCESS;
        Player player = context.getPlayer();
        Result result = rematch(level, context.getClickedPos(), context.getClickedFace());
        if (player != null) player.displayClientMessage(result.message(), true);
        if (result.outcome() != Outcome.SUCCESS) return InteractionResult.FAIL;
        if (player == null || !player.getAbilities().instabuild) context.getItemInHand().shrink(1);
        return InteractionResult.CONSUME;
    }

    /**
     * Finds the boss lair around {@code clicked} and, if its boss is dead, puts the boss spawner back: where the boss
     * first appeared if that was recorded when it died, otherwise on the clicked face.
     */
    public static Result rematch(ServerLevel level, BlockPos clicked, Direction face) {
        for (RematchBosses.Boss boss : RematchBosses.INSTANCE.all()) {
            Optional<StructureStart> found = TwilightLairs.lairAt(level, boss.structure(), clicked);
            if (found.isEmpty()) continue;
            StructureStart lair = found.get();
            Optional<EntityType<?>> type = BuiltInRegistries.ENTITY_TYPE.getOptional(boss.entity());
            Optional<Block> spawner = BuiltInRegistries.BLOCK.getOptional(boss.spawner());
            if (type.isEmpty() || spawner.isEmpty()) return fail(Outcome.UNKNOWN_SPAWNER, "unknown", Component.literal(boss.entity().toString()));
            Component name = type.get().getDescription();

            if (TwilightLairs.isConquered(lair).orElse(true) == Boolean.FALSE)
                return fail(Outcome.NOT_CONQUERED, "not_conquered", name);
            AABB area = AABB.of(lair.getBoundingBox()).inflate(16);
            // Body parts (the Naga's segments) share the boss's type, and a boss in its death animation
            // is still in the world for a moment, so only count a whole boss that is not dying.
            if (!level.getEntities(type.get(), area, e -> e instanceof LivingEntity living && living.isAlive() && !living.isDeadOrDying()).isEmpty())
                return fail(Outcome.BOSS_ALIVE, "boss_alive", name);

            String key = LairRecords.key(level, boss.structure(), lair.getChunkPos());
            LairRecords records = LairRecords.get(level.getServer());
            BlockPos target = records.find(key).map(LairRecords.Lair::spawnerPos).orElse(clicked.relative(face));
            BlockState there = level.getBlockState(target);
            if (there.is(spawner.get())) return fail(Outcome.ALREADY_BACK, "already", name);
            if (!there.canBeReplaced())
                return fail(Outcome.BLOCKED, "blocked", Component.literal(target.getX() + " " + target.getY() + " " + target.getZ()));

            level.setBlockAndUpdate(target, spawner.get().defaultBlockState());
            TwilightLairs.setConquered(lair, false, level);
            records.put(key, new LairRecords.Lair(boss.entity(), target));
            level.playSound(null, target, SoundEvents.EVOKER_PREPARE_SUMMON, SoundSource.BLOCKS, 1.0F, 0.8F);
            level.sendParticles(ParticleTypes.REVERSE_PORTAL, target.getX() + 0.5, target.getY() + 0.5, target.getZ() + 0.5, 60, 0.6, 0.6, 0.6, 0.05);
            return new Result(Outcome.SUCCESS, Component.translatable("message.twilight_rematch.success", name).withStyle(ChatFormatting.LIGHT_PURPLE));
        }
        return fail(Outcome.NOT_IN_LAIR, "not_in_lair");
    }

    private static Result fail(Outcome outcome, String key, Object... args) {
        return new Result(outcome, Component.translatable("message.twilight_rematch." + key, args).withStyle(ChatFormatting.GRAY));
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable("item.twilight_rematch.rematch_sigil.tooltip").withStyle(ChatFormatting.GRAY));
    }
}
