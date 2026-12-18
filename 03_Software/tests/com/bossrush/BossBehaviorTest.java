package com.bossrush;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.bossrush.boss.Boss;
import com.bossrush.core.FormKind;
import com.bossrush.core.GameConfig;
import com.bossrush.game.World;
import java.util.HashSet;
import java.util.Set;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

class BossBehaviorTest {
    private static final double DT = 1.0 / 60;

    private static World world() {
        World w = new World(1);
        w.startRun("Tester");
        return w;
    }

    @Test
    void rosterHasFiveDistinctBossesWithGrowingHealth() {
        World w = world();
        assertEquals(5, w.roster.size());
        Set<String> names = new HashSet<>();
        double previous = 0;
        for (int i = 0; i < 5; i++) {
            Boss b = w.roster.create(i);
            names.add(b.name);
            assertTrue(b.maxHp > previous, "la vida debe aumentar");
            previous = b.maxHp;
            assertEquals(b.maxHp, b.hp);
        }
        assertEquals(5, names.size());
    }

    @Test
    void invalidBossIndexIsRejected() {
        World w = world();
        assertThrows(RuntimeException.class, () -> w.roster.create(9));
    }

    @Test
    void startingFormsMatchDesign() {
        World w = world();
        assertEquals(FormKind.SOMBRA, w.roster.create(0).formKind());
        assertEquals(FormKind.SLIME, w.roster.create(1).formKind());
    }

    @ParameterizedTest
    @ValueSource(ints = {0, 1, 2, 3})
    void changesFormWhenHealthDropsBelowThreshold(int index) {
        World w = world();
        Boss b = w.roster.create(index);
        FormKind initial = b.formKind();
        b.hp = b.maxHp * 0.3;
        b.update(w, DT);
        assertNotEquals(initial, b.formKind());
        FormKind mutated = b.formKind();
        for (int i = 0; i < 600; i++) {
            b.update(w, DT);
        }
        assertEquals(mutated, b.formKind(), "los jefes comunes mutan una sola vez");
    }

    @Test
    void finalBossMorphsPeriodically() {
        World w = world();
        Boss b = w.roster.create(4);
        FormKind initial = b.formKind();
        for (int i = 0; i < 60 * 8; i++) {
            b.update(w, DT);
        }
        assertNotEquals(initial, b.formKind());
        for (int i = 0; i < 60 * 8; i++) {
            b.update(w, DT);
        }
        assertEquals(initial, b.formKind());
    }

    @Test
    void shadowFormBecomesIntangibleAndIgnoresDamage() {
        World w = world();
        Boss b = w.roster.create(0);
        boolean seen = false;
        for (int i = 0; i < 60 * 4 && !seen; i++) {
            b.update(w, DT);
            seen = b.isIntangible();
        }
        assertTrue(seen, "la sombra debe volverse intangible cada ciclo");
        double before = b.hp;
        assertFalse(b.damage(2));
        assertEquals(before, b.hp);
    }

    @Test
    void slimeFormCanBeDamagedAndDies() {
        World w = world();
        Boss b = w.roster.create(1);
        assertTrue(b.damage(2));
        assertEquals(b.maxHp - 2, b.hp);
        b.hp = 1;
        assertTrue(b.damage(2));
        assertTrue(b.isDead());
        assertEquals(0, b.hp);
    }

    @ParameterizedTest
    @ValueSource(ints = {0, 1, 2, 3, 4})
    void everyBossAttacksWithinTwelveSeconds(int index) {
        World w = world();
        Boss b = w.roster.create(index);
        boolean attacked = false;
        for (int i = 0; i < 60 * 12 && !attacked; i++) {
            b.update(w, DT);
            attacked = !w.projectiles.isEmpty() || !w.minions.isEmpty();
        }
        assertTrue(attacked);
    }

    @ParameterizedTest
    @ValueSource(ints = {0, 1, 2, 3, 4})
    void bossNeverLeavesArena(int index) {
        World w = world();
        Boss b = w.roster.create(index);
        for (int i = 0; i < 60 * 60; i++) {
            b.update(w, DT);
            w.projectiles.clear();
            assertTrue(b.x >= GameConfig.ARENA_LEFT && b.x <= GameConfig.ARENA_RIGHT, "x fuera: " + b.x);
            assertTrue(b.y >= GameConfig.ARENA_TOP && b.y <= GameConfig.ARENA_BOTTOM, "y fuera: " + b.y);
        }
    }

    @Test
    void minionCountIsCapped() {
        World w = world();
        for (int i = 0; i < 50; i++) {
            w.spawnMinion(100, 100);
        }
        assertEquals(GameConfig.MAX_MINIONS, w.minions.size());
    }
}
