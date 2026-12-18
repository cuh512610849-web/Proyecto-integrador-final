package com.bossrush;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.bossrush.boss.Boss;
import com.bossrush.core.GameConfig;
import com.bossrush.core.InputState;
import com.bossrush.core.RunResult;
import com.bossrush.events.GameEvent;
import com.bossrush.game.World;
import com.bossrush.model.Projectile;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;

class WorldFlowTest {
    private static final double DT = 1.0 / 60;

    private static void runFor(World w, InputState in, double seconds) {
        for (int i = 0; i < seconds * 60; i++) {
            w.update(DT, in);
        }
    }

    private static World fighting() {
        World w = new World(3);
        w.startRun("Tester");
        runFor(w, new InputState(), GameConfig.INTRO_SECONDS + 0.1);
        assertEquals(World.State.FIGHT, w.state);
        return w;
    }

    @Test
    void invalidNameBlocksStartAndShowsMessage() {
        World w = new World(1);
        w.nameBuffer = "ab";
        InputState in = new InputState();
        in.startPressed = true;
        w.update(DT, in);
        assertEquals(World.State.MENU, w.state);
        assertEquals("Minimo 3 caracteres", w.menuMessage);
    }

    @Test
    void validNameStartsRunWithIntroThenFight() {
        World w = new World(1);
        w.nameBuffer = "Ember";
        InputState in = new InputState();
        in.startPressed = true;
        w.update(DT, in);
        assertEquals(World.State.INTRO, w.state);
        runFor(w, new InputState(), 2.2);
        assertEquals(World.State.FIGHT, w.state);
    }

    @Test
    void typingIsLimitedAndFiltered() {
        World w = new World(1);
        for (char c : "Hola;<>mundo123456".toCharArray()) {
            w.typeChar(c);
        }
        assertEquals(12, w.nameBuffer.length());
        assertFalse(w.nameBuffer.contains(";"));
        w.backspace();
        assertEquals(11, w.nameBuffer.length());
    }

    @Test
    void pauseFreezesSimulation() {
        World w = fighting();
        InputState in = new InputState();
        in.pausePressed = true;
        w.update(DT, in);
        assertEquals(World.State.PAUSED, w.state);
        double t = w.runTime;
        runFor(w, new InputState(), 1);
        assertEquals(t, w.runTime);
        in.pausePressed = true;
        w.update(DT, in);
        assertEquals(World.State.FIGHT, w.state);
    }

    @Test
    void swordDamagesBossInSlimeFormAndPublishesEvent() {
        World w = new World(5);
        List<GameEvent> events = new ArrayList<>();
        w.events.subscribe((e, d) -> events.add(e));
        w.bossIndex = 1;
        w.startRun("Tester");
        w.bossIndex = 1;
        w.boss = w.roster.create(1);
        w.state = World.State.FIGHT;
        w.boss.x = 160;
        w.boss.y = 100;
        w.player.x = 160;
        w.player.y = 120;
        w.player.facingX = 0;
        w.player.facingY = -1;
        InputState in = new InputState();
        in.attackPressed = true;
        double before = w.boss.hp;
        w.update(DT, in);
        assertEquals(before - GameConfig.SWORD_DAMAGE, w.boss.hp, 1e-9);
        assertTrue(events.contains(GameEvent.BOSS_HIT));
    }

    @Test
    void swordDeflectsProjectiles() {
        World w = fighting();
        w.projectiles.clear();
        w.player.x = 100;
        w.player.y = 140;
        w.player.facingX = 1;
        w.player.facingY = 0;
        w.projectiles.add(new Projectile(w.player.swordX(), w.player.swordY(), 0, 0));
        InputState in = new InputState();
        in.attackPressed = true;
        w.update(DT, in);
        assertTrue(w.projectiles.stream().noneMatch(p -> Math.hypot(p.x - w.player.swordX(), p.y - w.player.swordY()) < 5));
    }

    @Test
    void projectileHurtsPlayerOnceThenInvulnerability() {
        World w = fighting();
        w.projectiles.clear();
        w.boss.x = 40;
        w.boss.y = 50;
        w.player.x = 250;
        w.player.y = 140;
        w.projectiles.add(new Projectile(250, 140, 0, 0));
        w.projectiles.add(new Projectile(250, 140, 0, 0));
        w.update(DT, new InputState());
        assertEquals(GameConfig.PLAYER_MAX_HP - 1, w.player.hp);
        assertEquals(1, w.hitsTaken);
    }

    @Test
    void playerDeathEndsRunWithGameOverAndResult() {
        World w = fighting();
        List<GameEvent> events = new ArrayList<>();
        w.events.subscribe((e, d) -> events.add(e));
        w.player.hp = 1;
        w.player.x = w.boss.x;
        w.player.y = w.boss.y;
        w.update(DT, new InputState());
        assertEquals(World.State.GAME_OVER, w.state);
        assertNotNull(w.lastResult);
        assertFalse(w.lastResult.victory());
        assertTrue(events.contains(GameEvent.PLAYER_DEAD));
        assertTrue(events.contains(GameEvent.RUN_ENDED));
    }

    @Test
    void defeatingBossHealsAndAdvancesToNextBoss() {
        World w = fighting();
        w.player.hp = 2;
        w.boss.hp = 0;
        w.update(DT, new InputState());
        assertEquals(World.State.BOSS_DOWN, w.state);
        runFor(w, new InputState(), GameConfig.BOSS_DOWN_SECONDS + 0.1);
        assertEquals(World.State.INTRO, w.state);
        assertEquals(1, w.bossIndex);
        assertEquals(4, w.player.hp);
    }

    @Test
    void completeRunAgainstFiveBossesEndsInVictory() {
        World w = new World(42);
        List<RunResult> results = new ArrayList<>();
        w.events.subscribe((e, d) -> {
            if (e == GameEvent.RUN_ENDED) {
                results.add((RunResult) d);
            }
        });
        w.startRun("Integra");
        InputState in = new InputState();
        int guard = 0;
        while (w.state != World.State.WIN && guard++ < 60 * 60 * 20) {
            Boss b = w.boss;
            if (w.state == World.State.FIGHT) {
                w.player.hp = 3;
                w.player.x = b.x;
                w.player.y = b.y + 16;
                w.player.facingX = 0;
                w.player.facingY = -1;
                in.attackPressed = true;
            }
            w.update(DT, in);
        }
        assertEquals(World.State.WIN, w.state);
        assertEquals(1, results.size());
        assertTrue(results.get(0).victory());
        assertEquals(5, results.get(0).bossesDefeated());
        assertTrue(results.get(0).score() > 0);
    }
}
