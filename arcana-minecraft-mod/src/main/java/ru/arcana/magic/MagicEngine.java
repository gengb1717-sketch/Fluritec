package ru.arcana.magic;

import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.particle.ParticleEffect;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.text.Text;
import net.minecraft.util.math.Vec3d;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/** Server-authoritative utility magic. No spell damages or targets other entities. */
public final class MagicEngine {
    private static final Map<UUID, ArcanaSpell> SELECTED = new HashMap<>();
    private static final Map<UUID, Map<String, Long>> COOLDOWNS = new HashMap<>();

    private MagicEngine() {}

    public static void select(ServerPlayerEntity player, ArcanaSpell spell) {
        SELECTED.put(player.getUuid(), spell);
    }

    public static ArcanaSpell selected(ServerPlayerEntity player) {
        return SELECTED.getOrDefault(player.getUuid(), ArcanaSpell.ALL.getFirst());
    }

    public static void castSelected(ServerPlayerEntity player) {
        ArcanaSpell spell = selected(player);
        ServerWorld world = player.getServerWorld();
        long now = world.getTime();
        Map<String, Long> playerCooldowns = COOLDOWNS.computeIfAbsent(player.getUuid(), ignored -> new HashMap<>());
        long readyAt = playerCooldowns.getOrDefault(spell.id(), 0L);
        if (now < readyAt) {
            long remaining = Math.max(1, (readyAt - now + 19) / 20);
            player.sendMessage(Text.literal("§7" + spell.name() + " перезарядится через " + remaining + " сек."), true);
            return;
        }

        applyUtilityEffect(player, world, spell);
        playerCooldowns.put(spell.id(), now + spell.cooldownSeconds() * 20L);
        player.sendMessage(Text.literal("§b✧ §f" + spell.name() + " §7— сотворено"), true);
    }

    private static void applyUtilityEffect(ServerPlayerEntity player, ServerWorld world, ArcanaSpell spell) {
        switch (spell.id()) {
            case "frost_cloud" -> {
                player.addStatusEffect(new StatusEffectInstance(StatusEffects.FIRE_RESISTANCE, 20 * 10, 0));
                player.addStatusEffect(new StatusEffectInstance(StatusEffects.SLOW_FALLING, 20 * 7, 0));
                ring(world, player.getPos().add(0, 0.25, 0), ParticleTypes.SNOWFLAKE, 52, 1.8, 0.25);
                spiral(world, player.getPos(), ParticleTypes.SNOWFLAKE, 48, 1.35, 2.2);
            }
            case "gravity_harmony" -> {
                player.addStatusEffect(new StatusEffectInstance(StatusEffects.SLOW_FALLING, 20 * 14, 0));
                player.addStatusEffect(new StatusEffectInstance(StatusEffects.JUMP_BOOST, 20 * 10, 1));
                ring(world, player.getPos().add(0, 0.15, 0), ParticleTypes.PORTAL, 64, 2.1, 0.15);
                spiral(world, player.getPos(), ParticleTypes.PORTAL, 58, 1.55, 2.8);
            }
            case "verdant_chorus" -> {
                player.getHungerManager().add(5, 0.8F);
                player.addStatusEffect(new StatusEffectInstance(StatusEffects.HASTE, 20 * 14, 0));
                ring(world, player.getPos().add(0, 0.2, 0), ParticleTypes.HAPPY_VILLAGER, 44, 1.75, 0.2);
                spiral(world, player.getPos(), ParticleTypes.COMPOSTER, 42, 1.25, 2.0);
            }
            case "astral_sight" -> {
                player.addStatusEffect(new StatusEffectInstance(StatusEffects.NIGHT_VISION, 20 * 35, 0, false, false, true));
                ring(world, player.getPos().add(0, 0.3, 0), ParticleTypes.END_ROD, 42, 2.0, 0.3);
                spiral(world, player.getPos(), ParticleTypes.ENCHANT, 56, 1.4, 2.6);
            }
            case "wind_walk" -> {
                player.addStatusEffect(new StatusEffectInstance(StatusEffects.SPEED, 20 * 12, 1));
                player.addStatusEffect(new StatusEffectInstance(StatusEffects.JUMP_BOOST, 20 * 8, 0));
                ring(world, player.getPos().add(0, 0.15, 0), ParticleTypes.CLOUD, 40, 1.6, 0.15);
                spiral(world, player.getPos(), ParticleTypes.CLOUD, 52, 1.3, 2.3);
            }
            default -> { }
        }
    }

    /** Deterministic circular particle placement; phase is derived from world time. */
    private static void ring(ServerWorld world, Vec3d center, ParticleEffect particle, int count, double radius, double yOffset) {
        double phase = world.getTime() * 0.035;
        for (int i = 0; i < count; i++) {
            double angle = (Math.PI * 2.0 * i / count) + phase;
            double wobble = Math.sin(angle * 5.0 + phase * 1.7) * 0.12;
            double r = radius + wobble;
            double x = center.x + Math.cos(angle) * r;
            double z = center.z + Math.sin(angle) * r;
            double y = center.y + yOffset + Math.sin(angle * 3.0 + phase) * 0.22;
            world.spawnParticles(particle, x, y, z, 1, 0.015, 0.02, 0.015, 0.005);
        }
    }

    /** A pair of rising helices forms the spell's procedural rune column. */
    private static void spiral(ServerWorld world, Vec3d center, ParticleEffect particle, int count, double radius, double height) {
        double phase = world.getTime() * 0.045;
        for (int i = 0; i < count; i++) {
            double t = i / (double) count;
            double angle = t * Math.PI * 8.0 + phase;
            double r = radius * (0.72 + 0.28 * Math.sin(t * Math.PI));
            double x = center.x + Math.cos(angle) * r;
            double z = center.z + Math.sin(angle) * r;
            double y = center.y + 0.15 + t * height;
            world.spawnParticles(particle, x, y, z, 1, 0.01, 0.015, 0.01, 0.002);
            if (i % 3 == 0) {
                double opposite = angle + Math.PI;
                world.spawnParticles(particle,
                        center.x + Math.cos(opposite) * r,
                        y,
                        center.z + Math.sin(opposite) * r,
                        1, 0.01, 0.015, 0.01, 0.002);
            }
        }
    }
}
