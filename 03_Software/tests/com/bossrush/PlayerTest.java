package com.bossrush;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.bossrush.core.GameConfig;
import com.bossrush.core.InputState;
import com.bossrush.model.Player;
import org.junit.jupiter.api.Test;

class PlayerTest {
    private static final double DT = 1.0 / 60;

    @Test
    void movesAtConstantSpeedAndNormalizesDiagonals() {
        Player p = new Player("Ember", 160, 100);
        InputState in = new InputState();
        in.right = true;
        for (int i = 0; i < 60; i++) {
            p.update(DT, in);
        }
        assertEquals(160 + Player.SPEED, p.x, 0.5);
        Player d = new Player("Ember", 160, 100);
        in.right = true;
        in.down = true;
        for (int i = 0; i < 60; i++) {
            d.update(DT, in);
        }
        assertEquals(Player.SPEED, Math.hypot(d.x - 160, d.y - 100), 0.5);
    }

    @Test
    void staysInsideArena() {
        Player p = new Player("Ember", 20, 40);
        InputState in = new InputState();
        in.left = true;
        in.up = true;
        for (int i = 0; i < 600; i++) {
            p.update(DT, in);
        }
        assertEquals(GameConfig.ARENA_LEFT + p.radius, p.x, 1e-9);
        assertEquals(GameConfig.ARENA_TOP + p.radius, p.y, 1e-9);
    }

    @Test
    void dashGrantsInvulnerabilityAndHasCooldown() {
        Player p = new Player("Ember", 160, 100);
        InputState in = new InputState();
        in.right = true;
        in.dashPressed = true;
        p.update(DT, in);
        in.clearEdges();
        assertTrue(p.isDashing());
        assertFalse(p.takeDamage(1));
        for (int i = 0; i < 20; i++) {
            p.update(DT, in);
        }
        assertFalse(p.isDashing());
        double after = p.x;
        in.dashPressed = true;
        p.update(DT, in);
        assertFalse(p.isDashing(), "no debe esquivar de nuevo durante el enfriamiento");
        assertTrue(after > 160 + 20);
    }

    @Test
    void damageGrantsTemporaryInvulnerability() {
        Player p = new Player("Ember", 160, 100);
        assertTrue(p.takeDamage(1));
        assertEquals(GameConfig.PLAYER_MAX_HP - 1, p.hp);
        assertFalse(p.takeDamage(1));
        InputState in = new InputState();
        for (int i = 0; i < 70; i++) {
            p.update(DT, in);
        }
        assertTrue(p.takeDamage(1));
        assertEquals(GameConfig.PLAYER_MAX_HP - 2, p.hp);
    }

    @Test
    void swordSwingIsConsumedOnceAndHasCooldown() {
        Player p = new Player("Ember", 160, 100);
        InputState in = new InputState();
        in.attackPressed = true;
        p.update(DT, in);
        in.clearEdges();
        assertTrue(p.isAttacking());
        assertTrue(p.consumeSwing());
        assertFalse(p.consumeSwing());
        for (int i = 0; i < 12; i++) {
            p.update(DT, in);
        }
        in.attackPressed = true;
        p.update(DT, in);
        assertFalse(p.isAttacking(), "el enfriamiento impide atacar de inmediato");
    }

    @Test
    void healDoesNotExceedMaximum() {
        Player p = new Player("Ember", 160, 100);
        p.hp = 4;
        p.heal(5);
        assertEquals(GameConfig.PLAYER_MAX_HP, p.hp);
    }
}
