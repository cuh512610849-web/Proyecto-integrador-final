package com.bossrush.ui;

import com.bossrush.boss.Boss;
import com.bossrush.core.InputState;
import com.bossrush.events.EventLog;
import com.bossrush.game.World;
import com.bossrush.render.Renderer;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import javax.imageio.ImageIO;

/** Genera capturas PNG reales del juego con el mismo renderizador de la versión final (para el manual). */
public final class Screenshots {
    private Screenshots() { }

    public static void generate(String dir) throws IOException {
        new File(dir).mkdirs();
        Renderer r = new Renderer();
        EventLog log = new EventLog();
        World w = new World(7);
        w.events.subscribe(log);
        InputState in = new InputState();
        save(r, w, log, dir, "01_menu.png");
        w.nameBuffer = "Ember";
        w.menuMessage = "";
        save(r, w, log, dir, "02_menu_nombre.png");
        w.nameBuffer = "ab";
        in.startPressed = true;
        w.update(1.0 / 60, in);
        save(r, w, log, dir, "03_error_nombre.png");
        w.nameBuffer = "Ember";
        in.startPressed = true;
        w.update(1.0 / 60, in);
        save(r, w, log, dir, "04_intro_jefe1.png");
        for (int boss = 0; boss < w.roster.size(); boss++) {
            w.bossIndex = boss;
            w.startRun("Ember");
            w.bossIndex = boss;
            w.state = World.State.FIGHT;
            w.boss = w.roster.create(boss);
            w.boss.x = 160;
            w.boss.y = 70;
            for (int i = 0; i < 60 * 5; i++) {
                keepAlive(w, in, i);
                w.update(1.0 / 60, in);
            }
            save(r, w, log, dir, "05_jefe" + (boss + 1) + "_" + w.boss.formKind().name().toLowerCase() + ".png");
            Boss b = w.boss;
            b.hp = b.maxHp * 0.4;
            for (int i = 0; i < 60 * 3; i++) {
                keepAlive(w, in, i);
                w.update(1.0 / 60, in);
            }
            if (b.formKind() != com.bossrush.core.FormKind.SLIME) {
                for (int i = 0; i < 60 * 8 && b.formKind() != com.bossrush.core.FormKind.SLIME; i++) {
                    keepAlive(w, in, i);
                    w.update(1.0 / 60, in);
                }
            }
            save(r, w, log, dir, "06_jefe" + (boss + 1) + "_" + b.formKind().name().toLowerCase() + ".png");
        }
        w.state = World.State.PAUSED;
        save(r, w, log, dir, "07_pausa.png");
        w.state = World.State.FIGHT;
        w.player.hp = 0;
        w.update(1.0 / 60, in);
        save(r, w, log, dir, "08_game_over.png");
    }

    private static void keepAlive(World w, InputState in, int i) {
        if (w.state == World.State.FIGHT) {
            w.player.hp = 5;
            w.player.x = 160 + Math.cos(i / 40.0) * 70;
            w.player.y = 135 + Math.sin(i / 30.0) * 20;
            w.player.moving = true;
        }
    }

    private static void save(Renderer r, World w, EventLog log, String dir, String name) throws IOException {
        BufferedImage img = new BufferedImage(320, 180, BufferedImage.TYPE_INT_ARGB);
        r.render(w, null, log, img);
        BufferedImage big = new BufferedImage(960, 540, BufferedImage.TYPE_INT_ARGB);
        java.awt.Graphics2D g = big.createGraphics();
        g.drawImage(img.getScaledInstance(960, 540, java.awt.Image.SCALE_REPLICATE), 0, 0, null);
        g.dispose();
        ImageIO.write(big, "png", new File(dir, name));
    }
}
