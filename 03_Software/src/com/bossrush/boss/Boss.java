package com.bossrush.boss;

import com.bossrush.core.FormKind;
import com.bossrush.core.GameConfig;
import com.bossrush.events.GameEvent;
import com.bossrush.model.Entity;

/**
 * Jefe del juego. Delegación: el comportamiento depende de su {@link BossForm} actual (State) y cada
 * forma ejecuta {@link AttackPattern} (Strategy). Se construye mediante un {@link BossCreator} (Factory Method).
 */
public class Boss extends Entity {
    private final int index;
    public final String name;
    public double hp;
    public final double maxHp;
    public double age;
    public double flash;

    private final double baseRadius;
    private final double switchRatio;
    private final double morphInterval;
    private final BossForm sombra;
    private final BossForm slime;
    private BossForm form;
    private boolean switched;
    private double formTimer;
    private double attackTimer = 1.5;
    private boolean intangible;
    private double dashTimer;
    private double dashVx;
    private double dashVy;

    Boss(int index, String name, double maxHp, double baseRadius, FormKind start, double switchRatio,
            double morphInterval, BossForm sombra, BossForm slime) {
        super(160, 70, baseRadius);
        this.index = index;
        this.name = name;
        this.maxHp = maxHp;
        this.hp = maxHp;
        this.baseRadius = baseRadius;
        this.switchRatio = switchRatio;
        this.morphInterval = morphInterval;
        this.sombra = sombra;
        this.slime = slime;
        applyForm(start == FormKind.SOMBRA ? sombra : slime);
    }

    public int index() {
        return index;
    }

    public FormKind formKind() {
        return form.kind();
    }

    public boolean isIntangible() {
        return intangible;
    }

    public void setIntangible(boolean value) {
        this.intangible = value;
    }

    public boolean isDead() {
        return hp <= 0;
    }

    public boolean damage(double amount) {
        if (intangible || hp <= 0) {
            return false;
        }
        hp = Math.max(0, hp - amount);
        flash = 0.12;
        return true;
    }

    /** Inicia una embestida: durante ella el movimiento de la forma queda suspendido. */
    public void startDash(double vx, double vy, double seconds) {
        dashVx = vx;
        dashVy = vy;
        dashTimer = seconds;
    }

    public void update(BossContext ctx, double dt) {
        age += dt;
        flash = Math.max(0, flash - dt);
        updateForm(ctx, dt);
        if (dashTimer > 0) {
            dashTimer -= dt;
            x += dashVx * dt;
            y += dashVy * dt;
        } else {
            form.update(this, ctx, dt);
        }
        x = Math.max(GameConfig.ARENA_LEFT + radius, Math.min(GameConfig.ARENA_RIGHT - radius, x));
        y = Math.max(GameConfig.ARENA_TOP + radius, Math.min(GameConfig.ARENA_BOTTOM - radius, y));
        attackTimer -= dt;
        if (attackTimer <= 0) {
            form.nextPattern().execute(this, ctx);
            attackTimer = form.attackInterval();
        }
    }

    private void updateForm(BossContext ctx, double dt) {
        if (morphInterval > 0) {
            formTimer += dt;
            if (formTimer >= morphInterval) {
                formTimer = 0;
                changeForm(ctx);
            }
        } else if (!switched && switchRatio > 0 && hp / maxHp <= switchRatio) {
            switched = true;
            changeForm(ctx);
        }
    }

    private void changeForm(BossContext ctx) {
        applyForm(form == sombra ? slime : sombra);
        ctx.announce(GameEvent.BOSS_FORM_CHANGED, form.kind().name());
    }

    private void applyForm(BossForm next) {
        form = next;
        radius = baseRadius * form.radiusScale();
        form.enter(this);
    }
}
