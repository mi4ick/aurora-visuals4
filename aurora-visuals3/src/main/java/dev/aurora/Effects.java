package dev.aurora;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.entity.LivingEntity;
import net.minecraft.particle.DustParticleEffect;
import net.minecraft.particle.ParticleTypes;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public final class Effects {
    private static final Random RANDOM = new Random();
    private static final List<Ring> RINGS = new ArrayList<>();

    public static LivingEntity target;
    public static int targetTicks;
    public static int hitTicks;

    private static boolean wasOnGround = true;
    private static int age;

    private static final class Ring {
        final double x, y, z;
        int age;

        Ring(double x, double y, double z) {
            this.x = x;
            this.y = y;
            this.z = z;
        }
    }

    public static void onHit(LivingEntity entity) {
        target = entity;
        targetTicks = 80;
        hitTicks = 8;
        ClientWorld world = MinecraftClient.getInstance().world;
        if (world == null || !Config.on(Module.HIT_PARTICLES)) return;
        for (int i = 0; i < 20; i++) {
            world.addParticleClient(dust(RANDOM.nextFloat(), 1.0f),
                    entity.getX() + (RANDOM.nextDouble() - 0.5) * 1.2,
                    entity.getY() + RANDOM.nextDouble() * entity.getHeight(),
                    entity.getZ() + (RANDOM.nextDouble() - 0.5) * 1.2,
                    0, 0, 0);
        }
    }

    public static void tick(MinecraftClient client) {
        ClientPlayerEntity player = client.player;
        ClientWorld world = client.world;
        if (player == null || world == null) {
            RINGS.clear();
            target = null;
            return;
        }
        if (client.isPaused()) return;
        age++;
        if (hitTicks > 0) hitTicks--;
        if (targetTicks > 0) targetTicks--;
        if (target != null && (targetTicks == 0 || !target.isAlive())) target = null;

        boolean onGround = player.isOnGround();
        if (Config.on(Module.JUMP_CIRCLE) && wasOnGround && !onGround && player.getVelocity().y > 0) {
            RINGS.add(new Ring(player.getX(), player.getY() + 0.05, player.getZ()));
        }
        wasOnGround = onGround;

        RINGS.removeIf(ring -> ++ring.age > 8);
        for (Ring ring : RINGS) {
            double radius = 0.3 + ring.age * 0.18;
            for (int i = 0; i < 32; i++) {
                double a = Math.PI * 2 * i / 32;
                world.addParticleClient(dust(i / 32f, 0.6f),
                        ring.x + Math.cos(a) * radius, ring.y, ring.z + Math.sin(a) * radius, 0, 0, 0);
            }
        }

        // Парящая аура вокруг игрока: частицы движутся по орбитам
        // с заметным зазором от модели и не обводят её контур.
        if (Config.on(Module.PLAYER_AURA)) {
            double baseRadius = Math.max(0.82, player.getWidth() * 1.15);
            double phase = age * 0.055;
            double bodyHeight = player.getHeight();
            for (int ring = 0; ring < 3; ring++) {
                double yBase = player.getY() + bodyHeight * (0.22 + ring * 0.27);
                double radius = baseRadius + (ring == 1 ? 0.12 : 0.0);
                for (int i = 0; i < 10; i++) {
                    double angle = phase + ring * (Math.PI * 2 / 3) + i * (Math.PI * 2 / 10);
                    double bob = Math.sin(phase * 1.7 + i * 0.8 + ring) * 0.07;
                    double x = player.getX() + Math.cos(angle) * radius;
                    double y = yBase + bob;
                    double z = player.getZ() + Math.sin(angle) * radius;
                    world.addParticleClient(dust((i / 10f + ring / 3f) % 1f, 0.85f),
                            x, y, z, 0, 0.008, 0);
                }
            }
        }

        // След виден только от третьего лица, чтобы не мешать обзору
        boolean moving = player.getVelocity().horizontalLengthSquared() > 0.005;
        if (Config.on(Module.TRAIL) && moving && !client.options.getPerspective().isFirstPerson()) {
            world.addParticleClient(dust((age % 40) / 40f, 1.0f), player.getX(), player.getY() + 0.2, player.getZ(), 0, 0, 0);
        }

        if (Config.on(Module.TARGET_RING) && target != null) {
            double radius = target.getWidth() * 0.9;
            double y = target.getY() + target.getHeight() * (0.5 + 0.5 * Math.sin(age * 0.2));
            for (int i = 0; i < 16; i++) {
                double a = Math.PI * 2 * i / 16 + age * 0.1;
                world.addParticleClient(dust(i / 16f, 0.5f),
                        target.getX() + Math.cos(a) * radius, y, target.getZ() + Math.sin(a) * radius, 0, 0, 0);
            }
        }

        if (Config.on(Module.AMBIENT) && age % 3 == 0) {
            world.addParticleClient(ParticleTypes.END_ROD,
                    player.getX() + (RANDOM.nextDouble() - 0.5) * 16,
                    player.getY() + RANDOM.nextDouble() * 6,
                    player.getZ() + (RANDOM.nextDouble() - 0.5) * 16,
                    0, 0.01, 0);
        }
    }

    private static DustParticleEffect dust(float t, float size) {
        return new DustParticleEffect(Config.color(t), size);
    }
}
