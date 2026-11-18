package com.hapticdamage;



import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;

public final class MinecraftDamageValues {
    private MinecraftDamageValues() {}

    public static final class IntensityLevel {
        public static final int LOW = 1;
        public static final int MEDIUM = 2;
        public static final int HIGH = 3;

        private IntensityLevel() {}
    }

    public static final class DurationLevel {
        public static final int LOW = 1;
        public static final int MEDIUM = 2;
        public static final int HIGH = 3;

        private DurationLevel() {}
    }

    public static final float LOW_INTENSITY = 1.0f;
    public static final float MEDIUM_INTENSITY = 2.5f;
    public static final float HIGH_INTENSITY = 4.0f;

    public static final int LOW_DURATION_MS = 100;
    public static final int MEDIUM_DURATION_MS = 200;
    public static final int HIGH_DURATION_MS = 300;

    public static class HapticEffect {
        private final int intensityLevel;
        private final int durationLevel;
        private final float intensity;
        private final int durationMs;

        public HapticEffect(int intensityLevel, int durationLevel, float intensity, int durationMs) {
            this.intensityLevel = intensityLevel;
            this.durationLevel = durationLevel;
            this.intensity = intensity;
            this.durationMs = durationMs;
        }

        public int intensityLevel() {
            return intensityLevel;
        }

        public int durationLevel() {
            return durationLevel;
        }

        public float intensity() {
            return intensity;
        }

        public int durationMs() {
            return durationMs;
        }
    }

    private static final Map<String, HapticEffect> DAMAGE_EVENTS;

    static {
        Map<String, HapticEffect> events = new LinkedHashMap<>();
        add(events, "wind_charge", IntensityLevel.LOW, DurationLevel.LOW);
        add(events, "cactus", IntensityLevel.LOW, DurationLevel.LOW);
        add(events, "sweet_berry_bush", IntensityLevel.LOW, DurationLevel.LOW);
        add(events, "hot_floor", IntensityLevel.LOW, DurationLevel.LOW);
        add(events, "campfire", IntensityLevel.LOW, DurationLevel.LOW);
        add(events, "starve", IntensityLevel.LOW, DurationLevel.LOW);
        add(events, "freeze", IntensityLevel.LOW, DurationLevel.LOW);
        add(events, "ender_pearl", IntensityLevel.MEDIUM, DurationLevel.LOW);
        add(events, "sting", IntensityLevel.LOW, DurationLevel.LOW);
        add(events, "thorns", IntensityLevel.LOW, DurationLevel.LOW);
        add(events, "drown", IntensityLevel.MEDIUM, DurationLevel.MEDIUM);

        add(events, "fall", IntensityLevel.HIGH, DurationLevel.LOW);
        add(events, "in_fire", IntensityLevel.MEDIUM, DurationLevel.HIGH);
        add(events, "on_fire", IntensityLevel.MEDIUM, DurationLevel.MEDIUM);
        add(events, "in_wall", IntensityLevel.MEDIUM, DurationLevel.HIGH);
        add(events, "cramming", IntensityLevel.MEDIUM, DurationLevel.MEDIUM);
        add(events, "arrow", IntensityLevel.MEDIUM, DurationLevel.LOW);
        add(events, "mob_attack", IntensityLevel.MEDIUM, DurationLevel.MEDIUM);
        add(events, "mob_projectile", IntensityLevel.MEDIUM, DurationLevel.LOW);
        add(events, "player_attack", IntensityLevel.MEDIUM, DurationLevel.MEDIUM);
        add(events, "trident", IntensityLevel.HIGH, DurationLevel.LOW);
        add(events, "magic", IntensityLevel.MEDIUM, DurationLevel.MEDIUM);
        add(events, "indirect_magic", IntensityLevel.MEDIUM, DurationLevel.MEDIUM);
        add(events, "wither", IntensityLevel.MEDIUM, DurationLevel.HIGH);
        add(events, "dragon_breath", IntensityLevel.HIGH, DurationLevel.HIGH);
        add(events, "falling_block", IntensityLevel.MEDIUM, DurationLevel.MEDIUM);
        add(events, "stalagmite", IntensityLevel.MEDIUM, DurationLevel.LOW);
        add(events, "outside_border", IntensityLevel.LOW, DurationLevel.LOW);

        add(events, "lava", IntensityLevel.HIGH, DurationLevel.HIGH);
        add(events, "explosion", IntensityLevel.HIGH, DurationLevel.HIGH);
        add(events, "player_explosion", IntensityLevel.HIGH, DurationLevel.HIGH);
        add(events, "bad_respawn_point", IntensityLevel.HIGH, DurationLevel.HIGH);
        add(events, "lightning_bolt", IntensityLevel.HIGH, DurationLevel.MEDIUM);
        add(events, "sonic_boom", IntensityLevel.HIGH, DurationLevel.HIGH);
        add(events, "fireball", IntensityLevel.HIGH, DurationLevel.MEDIUM);
        add(events, "wither_skull", IntensityLevel.HIGH, DurationLevel.MEDIUM);
        add(events, "mace_smash", IntensityLevel.HIGH, DurationLevel.HIGH);
        add(events, "falling_anvil", IntensityLevel.HIGH, DurationLevel.LOW);
        add(events, "falling_stalactite", IntensityLevel.HIGH, DurationLevel.MEDIUM);
        add(events, "fly_into_wall", IntensityLevel.HIGH, DurationLevel.MEDIUM);
        add(events, "fireworks", IntensityLevel.HIGH, DurationLevel.MEDIUM);
        add(events, "out_of_world", IntensityLevel.HIGH, DurationLevel.HIGH);

        DAMAGE_EVENTS = Collections.unmodifiableMap(events);
    }

    private static float intensityFor(int level) {
        return switch (level) {
            case IntensityLevel.LOW -> LOW_INTENSITY;
            case IntensityLevel.MEDIUM -> MEDIUM_INTENSITY;
            case IntensityLevel.HIGH -> HIGH_INTENSITY;
            default -> throw new IllegalArgumentException("Unknown intensity level: " + level);
        };
    }

    private static int durationFor(int level) {
        return switch (level) {
            case DurationLevel.LOW -> LOW_DURATION_MS;
            case DurationLevel.MEDIUM -> MEDIUM_DURATION_MS;
            case DurationLevel.HIGH -> HIGH_DURATION_MS;
            default -> throw new IllegalArgumentException("Unknown duration level: " + level);
        };
    }

    private static void add(Map<String, HapticEffect> events, String damageType,
                            int intensityLevel, int durationLevel) {
        String id = "minecraft:" + damageType;
        HapticEffect effect = new HapticEffect(intensityLevel, durationLevel, intensityFor(intensityLevel), durationFor(durationLevel));

        if (events.putIfAbsent(id, effect) != null) {
            throw new IllegalArgumentException("Duplicate damage event: " + id);
        }
    }

    public static HapticEffect getEffect(String damageType) {
        if (damageType == null) return null;
        String normalized = damageType.trim().toLowerCase(Locale.ROOT);
        String id = normalized.startsWith("minecraft:") ? normalized : "minecraft:" + normalized;
        return DAMAGE_EVENTS.get(id);
    }

    public static Map<String, HapticEffect> getDamageEvents() {
        return DAMAGE_EVENTS;
    }

    public static void main(String[] args) {
        DAMAGE_EVENTS.forEach((id, effect) -> System.out.printf("%s -> intensity %s (%.2f), duration %s (%d ms)%n", id, effect.intensityLevel(), effect.intensity(), effect.durationLevel(), effect.durationMs()));

        System.out.println("Configured events: " + DAMAGE_EVENTS.size());
    }
}