package com.bossrush.render;

import com.bossrush.boss.Boss;
import com.bossrush.core.FormKind;
import com.bossrush.core.GameConfig;
import com.bossrush.dto.PlayerProfileDTO;
import com.bossrush.events.EventLog;
import com.bossrush.game.World;
import com.bossrush.model.Minion;
import com.bossrush.model.Player;
import com.bossrush.model.Projectile;
import java.awt.Color;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;

/** Dibuja el mundo en un lienzo interno de 320x180 (pixel art, sin suavizado). */
public class Renderer {
    private static final int[] SOMBRA_EYE = {0x7DF9FF, 0xFF6BD6, 0xFFE066, 0x8CFF7A, 0xFFFFFF};
    private static final int[] SLIME_BODY = {0x4FD18B, 0x8B5CF6, 0x38BDF8, 0x2DD4BF, 0xF472B6};
    private static final int[] SHADOW_EDGE = {0x3A2A5A, 0x4A2A5A, 0x2A3A5A, 0x2A4A4A, 0x5A2A3A};

    private final SpriteFactory sprites = new SpriteFactory();
    private final BufferedImage background = buildBackground();
    private final Font font = new Font(Font.SANS_SERIF, Font.BOLD, 9);
    private final Font big = new Font(Font.SANS_SERIF, Font.BOLD, 16);

    public SpriteFactory sprites() {
        return sprites;
    }

    public void render(World w, PlayerProfileDTO profile, EventLog log, BufferedImage target) {
        Graphics2D g = target.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_OFF);
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_OFF);
        g.setFont(font);
        g.drawImage(background, 0, 0, null);
        drawTorches(g, w.clock);

        if (w.state == World.State.MENU) {
            drawMenu(g, w, profile);
        } else {
            drawArena(g, w);
            drawHud(g, w, log);
            drawOverlay(g, w);
        }
        g.dispose();
    }

    // ---------- fondo ----------

    private static BufferedImage buildBackground() {
        BufferedImage bg = new BufferedImage(GameConfig.WIDTH, GameConfig.HEIGHT, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = bg.createGraphics();
        g.setColor(new Color(0x0E0A18));
        g.fillRect(0, 0, GameConfig.WIDTH, GameConfig.HEIGHT);
        for (int ty = 0; ty < GameConfig.HEIGHT; ty += 16) {
            for (int tx = 0; tx < GameConfig.WIDTH; tx += 16) {
                int shade = ((tx / 16 + ty / 16) % 2 == 0) ? 0x2A2440 : 0x251F3A;
                g.setColor(new Color(shade));
                g.fillRect(tx, ty, 16, 16);
                int h = (tx * 31 + ty * 17) % 7;
                if (h == 0) {
                    g.setColor(new Color(0x1B1630));
                    g.fillRect(tx + 4, ty + 6, 6, 1);
                    g.fillRect(tx + 9, ty + 7, 1, 4);
                }
            }
        }
        g.setColor(new Color(0x0E0A18));
        g.fillRect(0, 0, GameConfig.WIDTH, (int) GameConfig.ARENA_TOP);
        g.fillRect(0, 0, (int) GameConfig.ARENA_LEFT, GameConfig.HEIGHT);
        g.fillRect((int) GameConfig.ARENA_RIGHT, 0, GameConfig.WIDTH, GameConfig.HEIGHT);
        g.fillRect(0, (int) GameConfig.ARENA_BOTTOM, GameConfig.WIDTH, GameConfig.HEIGHT);
        g.setColor(new Color(0x6A5ACD));
        g.drawRect((int) GameConfig.ARENA_LEFT - 1, (int) GameConfig.ARENA_TOP - 1,
                (int) (GameConfig.ARENA_RIGHT - GameConfig.ARENA_LEFT) + 1, (int) (GameConfig.ARENA_BOTTOM - GameConfig.ARENA_TOP) + 1);
        g.dispose();
        return bg;
    }

    private void drawTorches(Graphics2D g, double t) {
        int[][] pos = {{14, 34}, {305, 34}, {14, 165}, {305, 165}};
        for (int[] p : pos) {
            g.setColor(new Color(0x4A2E1A));
            g.fillRect(p[0], p[1], 2, 5);
            int f = (int) (t * 8 + p[0]) % 3;
            g.setColor(new Color(f == 0 ? 0xFFB347 : 0xFF7A1A));
            g.fillRect(p[0] - 1, p[1] - 3 - f % 2, 4, 3 + f % 2);
            g.setColor(new Color(0xFFE08A));
            g.fillRect(p[0], p[1] - 2, 2, 2);
        }
    }

    // ---------- arena ----------

    private void drawArena(Graphics2D g, World w) {
        Boss boss = w.boss;
        for (Minion m : w.minions) {
            drawMiniSlime(g, m, w.clock);
        }
        if (boss != null && !boss.isDead()) {
            drawBoss(g, boss);
        }
        drawPlayer(g, w);
        for (Projectile p : w.projectiles) {
            boolean slime = boss != null && boss.formKind() == FormKind.SLIME;
            int idx = boss == null ? 0 : boss.index();
            int core = slime ? SLIME_BODY[idx] : SOMBRA_EYE[idx];
            g.setColor(new Color(slime ? 0x1B4A3A : 0x2A1A4A));
            g.fillOval((int) (p.x - 3), (int) (p.y - 3), 6, 6);
            g.setColor(new Color(core));
            g.fillOval((int) (p.x - 1.5), (int) (p.y - 1.5), 3, 3);
        }
    }

    private void drawPlayer(Graphics2D g, World w) {
        Player p = w.player;
        if (p == null || p.isBlinking()) {
            return;
        }
        int facing = Math.abs(p.facingX) > Math.abs(p.facingY) ? (p.facingX < 0 ? 2 : 3) : (p.facingY < 0 ? 1 : 0);
        int frame = p.moving ? 1 + ((int) (w.clock * 8) % 2) : 0;
        int px = (int) Math.round(p.x) - SpriteFactory.PRINCE_W / 2;
        int py = (int) Math.round(p.y) - SpriteFactory.PRINCE_H + 6;
        g.setColor(new Color(0, 0, 0, 90));
        g.fillOval(px + 2, py + SpriteFactory.PRINCE_H - 4, 12, 4);
        if (p.isDashing()) {
            g.setComposite(java.awt.AlphaComposite.getInstance(java.awt.AlphaComposite.SRC_OVER, 0.35f));
            g.drawImage(sprites.prince(frame, facing), px - (int) Math.signum(p.facingX) * 6, py - (int) Math.signum(p.facingY) * 4, null);
            g.setComposite(java.awt.AlphaComposite.SrcOver);
        }
        g.drawImage(sprites.prince(frame, facing), px, py, null);
        if (p.isAttacking()) {
            drawSwing(g, p);
        }
    }

    private void drawSwing(Graphics2D g, Player p) {
        double base = Math.atan2(p.facingY, p.facingX);
        double prog = p.attackProgress();
        for (int i = 0; i < 14; i++) {
            double a = base - 1.0 + 2.0 * (i / 13.0) * Math.min(1.0, prog + 0.3);
            double r = 15 + (i % 2);
            int sx = (int) (p.x + Math.cos(a) * r);
            int sy = (int) (p.y - 6 + Math.sin(a) * r);
            g.setColor(i > 9 ? new Color(0xFFFFFF) : new Color(0xCFD8E3));
            g.fillRect(sx, sy, 2, 2);
        }
    }

    private void drawMiniSlime(Graphics2D g, Minion m, double t) {
        double sq = 1 + 0.15 * Math.sin(t * 8 + m.x);
        int w = (int) (10 * sq);
        int h = (int) (8 / sq);
        g.setColor(new Color(0x1B4A3A));
        g.fillOval((int) m.x - w / 2 - 1, (int) m.y - h / 2 - 1, w + 2, h + 2);
        g.setColor(new Color(0x5BE39B));
        g.fillOval((int) m.x - w / 2, (int) m.y - h / 2, w, h);
        g.setColor(Color.WHITE);
        g.fillRect((int) m.x - 2, (int) m.y - 1, 1, 2);
        g.fillRect((int) m.x + 1, (int) m.y - 1, 1, 2);
    }

    // ---------- jefes ----------

    private void drawBoss(Graphics2D g, Boss b) {
        int idx = b.index();
        if (b.formKind() == FormKind.SOMBRA) {
            drawShadow(g, b, idx);
        } else {
            drawSlime(g, b, idx);
        }
        if (idx == 3) {
            for (int i = 0; i < 3; i++) {
                double a = b.age * 1.8 + i * 2.094;
                g.setColor(new Color(SOMBRA_EYE[3]));
                g.fillRect((int) (b.x + Math.cos(a) * (b.radius + 8)), (int) (b.y + Math.sin(a) * (b.radius + 8)) - 1, 3, 3);
            }
        }
        if (idx == 4) {
            g.setColor(new Color(0xF5C542));
            int top = (int) (b.y - b.radius * 1.2) - 4;
            for (int i = -1; i <= 1; i++) {
                g.fillRect((int) b.x + i * 5 - 1, top + (i == 0 ? -2 : 0), 2, 5);
            }
        }
    }

    private static int hash(int x, int y, int t) {
        int h = x * 374761393 + y * 668265263 + t * 1274126177;
        h = (h ^ (h >>> 13)) * 1103515245;
        return (h ^ (h >>> 16)) & 0xFF;
    }

    /** Sombra: nube de humo oscuro sin contorno definido, solo dos ojos brillantes. */
    private void drawShadow(Graphics2D g, Boss b, int idx) {
        int r = (int) Math.ceil(b.radius * 1.7);
        int step = (int) (b.age * 7);
        boolean ghost = b.isIntangible();
        int alphaBody = ghost ? 70 : 215;
        for (int dy = -r; dy <= r; dy++) {
            for (int dx = -r; dx <= r; dx++) {
                double d = Math.hypot(dx, dy * 0.9);
                double n = hash(dx, dy, step) / 255.0;
                double lim = b.radius * (0.7 + 0.45 * n) + (dy < 0 ? -dy * 0.15 * n : 0);
                if (d < lim) {
                    boolean edge = d > lim - 2.2;
                    int c = edge ? SHADOW_EDGE[idx] : (n > 0.8 ? 0x1A1030 : 0x0A0612);
                    g.setColor(new Color((alphaBody << 24) | c, true));
                    g.fillRect((int) b.x + dx, (int) b.y + dy, 1, 1);
                }
            }
        }
        int ey = (int) (b.y - b.radius * 0.15);
        int ex = (int) (b.radius * 0.35);
        g.setColor(new Color(b.flash > 0 ? 0xFFFFFF : SOMBRA_EYE[idx]));
        g.fillRect((int) b.x - ex - 1, ey, 3, 2);
        g.fillRect((int) b.x + ex - 1, ey, 3, 2);
    }

    /** Slime: masa gelatinosa translúcida con brillo, burbujas y squash & stretch. */
    private void drawSlime(Graphics2D g, Boss b, int idx) {
        double sy = 1 + 0.14 * Math.sin(b.age * 6);
        double sx = 1 / sy;
        int rx = (int) Math.ceil(b.radius * sx);
        int ry = (int) Math.ceil(b.radius * sy * 0.85);
        int body = SLIME_BODY[idx];
        for (int dy = -ry; dy <= ry; dy++) {
            for (int dx = -rx; dx <= rx; dx++) {
                double d = Math.sqrt((double) dx * dx / (rx * rx) + (double) dy * dy / (ry * ry));
                if (d <= 1.0) {
                    int c;
                    if (d > 0.82) {
                        c = darker(body, 0.55);
                    } else if (dx < -rx / 3 && dy < -ry / 3 && d < 0.6) {
                        c = lighter(body, 0.6);
                    } else if (hash(dx, dy, 3) > 245) {
                        c = lighter(body, 0.4);
                    } else {
                        c = body;
                    }
                    g.setColor(new Color((0xDC << 24) | c, true));
                    g.fillRect((int) b.x + dx, (int) b.y + dy, 1, 1);
                }
            }
        }
        int bubble = (int) ((b.age * 10) % 8);
        g.setColor(new Color(lighter(body, 0.7)));
        g.fillRect((int) b.x + rx / 3, (int) b.y + ry / 3 - bubble / 4, 2, 2);
        g.setColor(b.flash > 0 ? new Color(0xFF9090) : Color.WHITE);
        g.fillRect((int) b.x - rx / 3 - 1, (int) b.y - ry / 4, 3, 4);
        g.fillRect((int) b.x + rx / 3 - 1, (int) b.y - ry / 4, 3, 4);
        g.setColor(new Color(0x201030));
        g.fillRect((int) b.x - rx / 3, (int) b.y - ry / 4 + 2, 1, 2);
        g.fillRect((int) b.x + rx / 3, (int) b.y - ry / 4 + 2, 1, 2);
    }

    private static int lighter(int rgb, double f) {
        int r = (rgb >> 16) & 0xFF;
        int gg = (rgb >> 8) & 0xFF;
        int bl = rgb & 0xFF;
        return ((int) (r + (255 - r) * f) << 16) | ((int) (gg + (255 - gg) * f) << 8) | (int) (bl + (255 - bl) * f);
    }

    private static int darker(int rgb, double f) {
        int r = (int) (((rgb >> 16) & 0xFF) * f);
        int gg = (int) (((rgb >> 8) & 0xFF) * f);
        int bl = (int) ((rgb & 0xFF) * f);
        return (r << 16) | (gg << 8) | bl;
    }

    // ---------- HUD y pantallas ----------

    private void drawHud(Graphics2D g, World w, EventLog log) {
        for (int i = 0; i < GameConfig.PLAYER_MAX_HP; i++) {
            g.drawImage(sprites.heart(w.player != null && i < w.player.hp), 6 + i * 9, 9, null);
        }
        Boss b = w.boss;
        if (b != null) {
            text(g, b.name, 160 - g.getFontMetrics().stringWidth(b.name) / 2, 10, Color.WHITE);
            int bw = 160;
            int bx = 80;
            g.setColor(new Color(0x1A1220));
            g.fillRect(bx - 1, 13, bw + 2, 8);
            double ratio = Math.max(0, b.hp / b.maxHp);
            g.setColor(b.formKind() == FormKind.SLIME ? new Color(SLIME_BODY[b.index()]) : new Color(0x8A5CF6));
            g.fillRect(bx, 14, (int) (bw * ratio), 6);
            g.setColor(new Color(0xFFFFFF, false));
            g.fillRect(bx, 14, (int) (bw * ratio), 1);
        }
        text(g, "JEFE " + Math.min(w.bossIndex + 1, w.roster.size()) + "/" + w.roster.size(), 250, 10, new Color(0xC9B8FF));
        text(g, String.format("%d:%02d", (int) w.runTime / 60, (int) w.runTime % 60), 285, 22, Color.WHITE);
        if (log != null) {
            String[] lines = log.lines();
            if (lines.length > 0) {
                text(g, lines[lines.length - 1], 8, 178, new Color(0x9A8FC0));
            }
        }
    }

    private void drawOverlay(Graphics2D g, World w) {
        switch (w.state) {
            case INTRO -> {
                shade(g, 90);
                g.setFont(big);
                center(g, w.boss.name.toUpperCase(), 90, new Color(0xFFE066));
                g.setFont(font);
                center(g, "Jefe " + (w.bossIndex + 1) + " de " + w.roster.size(), 105, Color.WHITE);
            }
            case BOSS_DOWN -> {
                shade(g, 60);
                g.setFont(big);
                center(g, "JEFE DERROTADO", 90, new Color(0x8CFF7A));
                g.setFont(font);
            }
            case PAUSED -> {
                shade(g, 120);
                g.setFont(big);
                center(g, "PAUSA", 90, Color.WHITE);
                g.setFont(font);
                center(g, "P para continuar", 106, new Color(0xC9B8FF));
            }
            case GAME_OVER -> endScreen(g, w, "LA SOMBRA TE CONSUMIO", new Color(0xFF6B6B));
            case WIN -> endScreen(g, w, "VICTORIA: EL ALBA REGRESA", new Color(0xFFE066));
            default -> { }
        }
    }

    private void endScreen(Graphics2D g, World w, String title, Color color) {
        shade(g, 160);
        g.setFont(big);
        center(g, title, 70, color);
        g.setFont(font);
        if (w.lastResult != null) {
            center(g, "Jefes derrotados: " + w.lastResult.bossesDefeated() + "/" + w.roster.size(), 92, Color.WHITE);
            center(g, "Golpes recibidos: " + w.lastResult.hitsTaken(), 104, Color.WHITE);
            center(g, "Puntaje: " + w.lastResult.score(), 116, new Color(0xFFE066));
        }
        center(g, "ENTER para volver al menu", 140, new Color(0xC9B8FF));
    }

    private void drawMenu(Graphics2D g, World w, PlayerProfileDTO profile) {
        g.setFont(big);
        center(g, "EMBER", 36, new Color(0xFF8A3D));
        center(g, "BOSS RUSH DE SOMBRAS", 54, new Color(0xC9B8FF));
        g.setFont(font);
        BufferedImage prince = sprites.prince(((int) (w.clock * 2)) % 2, 0);
        g.drawImage(prince, 160 - 16, 62, 32, 48, null);
        boolean cursor = ((int) (w.clock * 2)) % 2 == 0;
        center(g, "NOMBRE: " + w.nameBuffer + (cursor ? "_" : " "), 124, Color.WHITE);
        if (!w.menuMessage.isEmpty()) {
            center(g, w.menuMessage, 136, new Color(0xFF6B6B));
        } else if (profile != null) {
            center(g, profile.name() + " | Partidas " + profile.runs() + " | Victorias " + profile.victories()
                    + " | Mejor " + profile.bestScore(), 136, new Color(0x8CFF7A));
        } else {
            center(g, "ENTER para comenzar", 136, new Color(0xFFE066));
        }
        center(g, "Flechas/WASD mover  J atacar  K esquivar  P pausa", 160, new Color(0x9A8FC0));
        center(g, "v" + GameConfig.VERSION, 174, new Color(0x6A5ACD));
    }

    private void shade(Graphics2D g, int alpha) {
        g.setColor(new Color(0, 0, 0, alpha));
        g.fillRect(0, 0, GameConfig.WIDTH, GameConfig.HEIGHT);
    }

    private void center(Graphics2D g, String s, int y, Color c) {
        FontMetrics fm = g.getFontMetrics();
        text(g, s, GameConfig.WIDTH / 2 - fm.stringWidth(s) / 2, y, c);
    }

    private void text(Graphics2D g, String s, int x, int y, Color c) {
        g.setColor(new Color(0x0A0612));
        g.drawString(s, x + 1, y + 1);
        g.setColor(c);
        g.drawString(s, x, y);
    }
}
