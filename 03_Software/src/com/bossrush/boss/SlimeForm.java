package com.bossrush.boss;

import com.bossrush.core.FormKind;
import com.bossrush.model.Entity;
import java.util.List;

/** Forma de slime: masa gelatinosa más grande que avanza a saltos y libera una onda al aterrizar. */
public class SlimeForm extends AbstractForm {
    private double hopTimer;
    private double hopVx;
    private double hopVy;

    public SlimeForm(double interval, List<AttackPattern> patterns) {
        super(interval, patterns);
    }

    @Override
    public FormKind kind() {
        return FormKind.SLIME;
    }

    @Override
    public void enter(Boss boss) {
        super.enter(boss);
        hopTimer = 0;
    }

    @Override
    public void update(Boss boss, BossContext ctx, double dt) {
        boss.setIntangible(false);
        hopTimer -= dt;
        if (hopTimer <= -0.9) {
            Entity t = ctx.target();
            double dx = t.x - boss.x;
            double dy = t.y - boss.y;
            double d = Math.max(1, Math.hypot(dx, dy));
            hopVx = dx / d * 85;
            hopVy = dy / d * 85;
            hopTimer = 0.45;
        }
        if (hopTimer > 0) {
            boss.x += hopVx * dt;
            boss.y += hopVy * dt;
            if (hopTimer - dt <= 0) {
                for (int i = 0; i < 6; i++) {
                    ctx.spawnProjectile(boss.x, boss.y, i * Math.PI / 3, 55);
                }
            }
        }
    }

    @Override
    public double radiusScale() {
        return 1.3;
    }
}
