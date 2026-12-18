package com.bossrush.game;

import com.bossrush.boss.Boss;
import com.bossrush.boss.BossContext;
import com.bossrush.boss.BossRoster;
import com.bossrush.core.GameConfig;
import com.bossrush.core.InputState;
import com.bossrush.core.NameValidator;
import com.bossrush.core.RunResult;
import com.bossrush.core.ScoreCalculator;
import com.bossrush.events.EventBus;
import com.bossrush.events.GameEvent;
import com.bossrush.model.Entity;
import com.bossrush.model.Minion;
import com.bossrush.model.Player;
import com.bossrush.model.Projectile;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Optional;
import java.util.Random;

/** Mundo de juego: máquina de estados de la partida y simulación (sin dependencias de Swing). */
public class World implements BossContext {
    /** Estados de la partida. */
    public enum State { MENU, INTRO, FIGHT, BOSS_DOWN, PAUSED, GAME_OVER, WIN }

    public State state = State.MENU;
    public Player player;
    public Boss boss;
    public final List<Projectile> projectiles = new ArrayList<>();
    public final List<Minion> minions = new ArrayList<>();
    public final EventBus events = new EventBus();
    public final Random rng;
    public final BossRoster roster = new BossRoster();

    public int bossIndex;
    public double stateTimer;
    public double runTime;
    public double clock;
    public int hitsTaken;
    public int bossesDefeated;
    public String nameBuffer = "";
    public String menuMessage = "";
    public RunResult lastResult;

    public World(long seed) {
        this.rng = new Random(seed);
    }

    // ---------- menú ----------

    public void typeChar(char c) {
        if (state == State.MENU && nameBuffer.length() < 12 && (Character.isLetterOrDigit(c) || c == ' ')) {
            nameBuffer += c;
            menuMessage = "";
        }
    }

    public void backspace() {
        if (state == State.MENU && !nameBuffer.isEmpty()) {
            nameBuffer = nameBuffer.substring(0, nameBuffer.length() - 1);
        }
    }

    /** Valida el nombre y comienza la partida; devuelve false si el nombre es inválido (RF-02). */
    public boolean startRun() {
        Optional<String> error = NameValidator.error(nameBuffer);
        if (error.isPresent()) {
            menuMessage = error.get();
            return false;
        }
        startRun(nameBuffer);
        return true;
    }

    public void startRun(String name) {
        player = new Player(name, 160, 140);
        projectiles.clear();
        minions.clear();
        bossIndex = 0;
        runTime = 0;
        hitsTaken = 0;
        bossesDefeated = 0;
        lastResult = null;
        events.publish(GameEvent.RUN_STARTED, name);
        beginIntro();
    }

    private void beginIntro() {
        boss = roster.create(bossIndex);
        boss.x = 160;
        boss.y = 70;
        player.x = 160;
        player.y = 140;
        projectiles.clear();
        minions.clear();
        state = State.INTRO;
        stateTimer = GameConfig.INTRO_SECONDS;
        events.publish(GameEvent.BOSS_SPAWNED, boss.name);
    }

    // ---------- bucle ----------

    public void update(double dt, InputState in) {
        clock += dt;
        switch (state) {
            case MENU -> {
                if (in.startPressed) {
                    startRun();
                }
            }
            case INTRO -> {
                stateTimer -= dt;
                player.update(dt, noActions(in));
                if (stateTimer <= 0) {
                    state = State.FIGHT;
                }
            }
            case FIGHT -> {
                if (in.pausePressed) {
                    state = State.PAUSED;
                } else {
                    stepFight(dt, in);
                }
            }
            case PAUSED -> {
                if (in.pausePressed) {
                    state = State.FIGHT;
                }
            }
            case BOSS_DOWN -> {
                stateTimer -= dt;
                if (stateTimer <= 0) {
                    bossIndex++;
                    if (bossIndex >= roster.size()) {
                        endRun(true);
                    } else {
                        player.heal(GameConfig.HEAL_BETWEEN_BOSSES);
                        beginIntro();
                    }
                }
            }
            case GAME_OVER, WIN -> {
                if (in.startPressed) {
                    state = State.MENU;
                    menuMessage = "";
                }
            }
            default -> { }
        }
        in.clearEdges();
    }

    private InputState noActions(InputState in) {
        InputState copy = new InputState();
        copy.up = in.up;
        copy.down = in.down;
        copy.left = in.left;
        copy.right = in.right;
        return copy;
    }

    private void stepFight(double dt, InputState in) {
        runTime += dt;
        player.update(dt, in);
        if (player.consumeSwing()) {
            resolveSwing();
        }
        boss.update(this, dt);
        for (Minion m : minions) {
            m.update(dt, player);
        }
        for (Projectile p : projectiles) {
            p.update(dt);
        }
        resolveCollisions();
        projectiles.removeIf(Projectile::isExpired);
        minions.removeIf(Minion::isDead);

        if (player.isDead()) {
            events.publish(GameEvent.PLAYER_DEAD, player.name);
            endRun(false);
        } else if (boss.isDead()) {
            bossesDefeated++;
            projectiles.clear();
            minions.clear();
            state = State.BOSS_DOWN;
            stateTimer = GameConfig.BOSS_DOWN_SECONDS;
            events.publish(GameEvent.BOSS_DEFEATED, boss.name);
        }
    }

    private void resolveSwing() {
        double sx = player.swordX();
        double sy = player.swordY();
        if (Math.hypot(boss.x - sx, boss.y - sy) < boss.radius + Player.SWORD_RADIUS && boss.damage(GameConfig.SWORD_DAMAGE)) {
            events.publish(GameEvent.BOSS_HIT, boss.name);
        }
        for (Minion m : minions) {
            if (Math.hypot(m.x - sx, m.y - sy) < m.radius + Player.SWORD_RADIUS) {
                m.damage(GameConfig.SWORD_DAMAGE);
            }
        }
        Iterator<Projectile> it = projectiles.iterator();
        while (it.hasNext()) {
            Projectile p = it.next();
            if (Math.hypot(p.x - sx, p.y - sy) < p.radius + Player.SWORD_RADIUS) {
                it.remove();
            }
        }
    }

    private void resolveCollisions() {
        Iterator<Projectile> it = projectiles.iterator();
        while (it.hasNext()) {
            Projectile p = it.next();
            if (p.overlaps(player) && hurtPlayer(p.damage)) {
                it.remove();
            }
        }
        if (boss.overlaps(player)) {
            hurtPlayer(1);
        }
        for (Minion m : minions) {
            if (m.overlaps(player)) {
                hurtPlayer(1);
            }
        }
    }

    private boolean hurtPlayer(int amount) {
        if (player.takeDamage(amount)) {
            hitsTaken++;
            events.publish(GameEvent.PLAYER_HIT, amount);
            return true;
        }
        return false;
    }

    private void endRun(boolean victory) {
        state = victory ? State.WIN : State.GAME_OVER;
        int score = ScoreCalculator.compute(bossesDefeated, hitsTaken, runTime, victory);
        lastResult = new RunResult(player.name, victory, bossesDefeated, hitsTaken, runTime, score);
        events.publish(GameEvent.RUN_ENDED, lastResult);
    }

    // ---------- servicios para los jefes ----------

    @Override
    public Entity target() {
        return player;
    }

    @Override
    public Random random() {
        return rng;
    }

    @Override
    public void announce(GameEvent event, Object data) {
        events.publish(event, data);
    }

    @Override
    public void spawnProjectile(double x, double y, double angle, double speed) {
        projectiles.add(new Projectile(x, y, angle, speed));
    }

    @Override
    public void spawnMinion(double x, double y) {
        if (minions.size() < GameConfig.MAX_MINIONS) {
            minions.add(new Minion(x, y));
        }
    }
}
