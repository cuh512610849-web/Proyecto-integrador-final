package com.bossrush;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.bossrush.boss.AttackPatterns;
import com.bossrush.boss.Boss;
import com.bossrush.boss.BossContext;
import com.bossrush.boss.BossCreators;
import com.bossrush.core.FormKind;
import com.bossrush.core.GameConfig;
import com.bossrush.events.EventBus;
import com.bossrush.events.EventLog;
import com.bossrush.events.GameEvent;
import com.bossrush.model.Entity;
import com.bossrush.model.Player;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import org.junit.jupiter.api.Test;

/** Pruebas de las estrategias de ataque aisladas del mundo mediante un contexto falso (acoplamiento bajo). */
class AttackPatternsTest {
    static final class FakeContext implements BossContext {
        final Player player = new Player("Fake", 160, 150);
        final List<double[]> shots = new ArrayList<>();
        final List<GameEvent> events = new ArrayList<>();
        int minions;

        @Override
        public Entity target() {
            return player;
        }

        @Override
        public Random random() {
            return new Random(1);
        }

        @Override
        public void spawnProjectile(double x, double y, double angle, double speed) {
            shots.add(new double[] {x, y, angle, speed});
        }

        @Override
        public void spawnMinion(double x, double y) {
            minions++;
        }

        @Override
        public void announce(GameEvent event, Object data) {
            events.add(event);
        }
    }

    private static Boss boss() {
        Boss b = new BossCreators.SombraErrante().create();
        b.x = 160;
        b.y = 60;
        return b;
    }

    @Test
    void aimedFansAreCenteredOnThePlayer() {
        FakeContext c = new FakeContext();
        AttackPatterns.aimed(3, 0.3, 80).execute(boss(), c);
        assertEquals(3, c.shots.size());
        assertEquals(Math.PI / 2, c.shots.get(1)[2], 1e-9);
        assertEquals(c.shots.get(0)[2] + 0.3, c.shots.get(1)[2], 1e-9);
    }

    @Test
    void radialSpacesProjectilesEvenly() {
        FakeContext c = new FakeContext();
        AttackPatterns.radial(8, 60).execute(boss(), c);
        assertEquals(8, c.shots.size());
        assertEquals(Math.PI / 4, c.shots.get(1)[2] - c.shots.get(0)[2], 1e-9);
    }

    @Test
    void spiralRotatesBetweenExecutions() {
        FakeContext c = new FakeContext();
        var spiral = AttackPatterns.spiral(4, 60);
        Boss b = boss();
        spiral.execute(b, c);
        spiral.execute(b, c);
        assertTrue(Math.abs(c.shots.get(4)[2] - c.shots.get(0)[2]) > 0.1);
    }

    @Test
    void teleportKeepsDistanceFromPlayerAndInsideArena() {
        FakeContext c = new FakeContext();
        Boss b = boss();
        AttackPatterns.teleportShot(1, 0, 80).execute(b, c);
        assertTrue(Math.hypot(b.x - c.player.x, b.y - c.player.y) >= 60);
        assertTrue(b.x > GameConfig.ARENA_LEFT && b.x < GameConfig.ARENA_RIGHT);
        assertEquals(1, c.shots.size());
    }

    @Test
    void summonAsksContextForMinions() {
        FakeContext c = new FakeContext();
        AttackPatterns.summon(2).execute(boss(), c);
        assertEquals(2, c.minions);
    }

    @Test
    void bossAnnouncesFormChangeThroughContext() {
        FakeContext c = new FakeContext();
        Boss b = boss();
        b.hp = b.maxHp * 0.2;
        b.update(c, 1.0 / 60);
        assertEquals(FormKind.SLIME, b.formKind());
        assertTrue(c.events.contains(GameEvent.BOSS_FORM_CHANGED));
        assertTrue(b.radius > 14, "la forma slime es mas grande");
    }

    @Test
    void dashMovesBossTowardPlayer() {
        FakeContext c = new FakeContext();
        Boss b = boss();
        double before = Math.hypot(b.x - c.player.x, b.y - c.player.y);
        AttackPatterns.dash(150, 0.45).execute(b, c);
        for (int i = 0; i < 20; i++) {
            b.update(c, 1.0 / 60);
        }
        assertTrue(Math.hypot(b.x - c.player.x, b.y - c.player.y) < before - 20);
    }

    @Test
    void eventBusAndLogKeepOnlyRecentMessages() {
        EventBus bus = new EventBus();
        EventLog log = new EventLog();
        bus.subscribe(log);
        for (int i = 0; i < 10; i++) {
            bus.publish(GameEvent.PLAYER_HIT, i);
        }
        bus.publish(GameEvent.BOSS_SPAWNED, "Jefe");
        assertEquals(1, bus.listenerCount());
        assertEquals(4, log.lines().length);
        assertEquals("Aparece Jefe", log.lines()[3]);
    }
}
