package com.bossrush.ui;

import com.bossrush.boss.Boss;
import com.bossrush.core.InputState;
import com.bossrush.game.World;
import com.bossrush.render.Renderer;
import java.awt.image.BufferedImage;

/**
 * Verificación de operación (smoke test) para la versión liberada: ejecuta la simulación completa sin
 * ventana, con un bot que derrota a los cinco jefes, y comprueba que el renderizado produce imagen.
 */
public final class SelfTest {
    private SelfTest() { }

    public static boolean run() {
        World w = new World(42);
        w.startRun("Autotest");
        InputState in = new InputState();
        int guard = 0;
        while (w.state != World.State.WIN && w.state != World.State.GAME_OVER && guard++ < 60 * 60 * 30) {
            Boss b = w.boss;
            if (w.state == World.State.FIGHT && b != null) {
                w.player.hp = Math.max(w.player.hp, 3);
                w.player.x = b.x;
                w.player.y = b.y + 14;
                w.player.facingX = 0;
                w.player.facingY = -1;
                in.attackPressed = true;
            }
            w.update(1.0 / 60, in);
        }
        boolean victory = w.state == World.State.WIN && w.bossesDefeated == w.roster.size();
        BufferedImage img = new BufferedImage(320, 180, BufferedImage.TYPE_INT_ARGB);
        new Renderer().render(w, null, null, img);
        boolean drawn = img.getRGB(160, 90) != 0;
        System.out.println("SELFTEST victoria=" + victory + " jefes=" + w.bossesDefeated + " render=" + drawn);
        return victory && drawn;
    }
}
