package com.bossrush.boss;

import com.bossrush.core.FormKind;
import com.bossrush.model.Entity;
import java.util.List;

/** Forma de sombra: nube sin cuerpo definido que deriva hacia el jugador y se vuelve intangible cíclicamente. */
public class SombraForm extends AbstractForm {
    public static final double CYCLE = 3.0;
    public static final double INTANGIBLE_FROM = 2.5;

    public SombraForm(double interval, List<AttackPattern> patterns) {
        super(interval, patterns);
    }

    @Override
    public FormKind kind() {
        return FormKind.SOMBRA;
    }

    @Override
    public void update(Boss boss, BossContext ctx, double dt) {
        Entity t = ctx.target();
        double dx = t.x - boss.x;
        double dy = t.y - boss.y;
        double d = Math.max(1, Math.hypot(dx, dy));
        double wobble = Math.sin(boss.age * 2.2) * 18;
        boss.x += (dx / d * 30 - dy / d * wobble * 0.4) * dt;
        boss.y += (dy / d * 30 + dx / d * wobble * 0.4) * dt;
        boss.setIntangible((boss.age % CYCLE) > INTANGIBLE_FROM);
    }

    @Override
    public double radiusScale() {
        return 1.0;
    }
}
