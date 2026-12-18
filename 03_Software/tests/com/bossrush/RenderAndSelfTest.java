package com.bossrush;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.bossrush.core.FormKind;
import com.bossrush.game.World;
import com.bossrush.render.Renderer;
import com.bossrush.render.SpriteFactory;
import com.bossrush.ui.SelfTest;
import java.awt.image.BufferedImage;
import org.junit.jupiter.api.Test;

class RenderAndSelfTest {
    private static int distinctColors(BufferedImage img) {
        return (int) java.util.stream.IntStream.range(0, img.getWidth() * img.getHeight())
                .map(i -> img.getRGB(i % img.getWidth(), i / img.getWidth())).distinct().count();
    }

    @Test
    void princeSpriteHasExpectedSizeAndOrangeHair() {
        SpriteFactory f = new SpriteFactory();
        BufferedImage s = f.prince(0, 0);
        assertEquals(SpriteFactory.PRINCE_W, s.getWidth());
        assertEquals(SpriteFactory.PRINCE_H, s.getHeight());
        boolean orange = false;
        for (int y = 0; y < s.getHeight(); y++) {
            for (int x = 0; x < s.getWidth(); x++) {
                orange |= s.getRGB(x, y) == (0xFF000000 | 0xE8541C);
            }
        }
        assertTrue(orange, "el cabello debe ser naranja rojizo");
        assertNotEquals(f.prince(0, 0).getRGB(6, 6), f.prince(0, 1).getRGB(6, 6), "la espalda no muestra la cara");
    }

    @Test
    void rendersEveryStateWithoutErrors() {
        Renderer r = new Renderer();
        World w = new World(9);
        BufferedImage img = new BufferedImage(320, 180, BufferedImage.TYPE_INT_ARGB);
        r.render(w, null, null, img);
        assertTrue(distinctColors(img) > 8, "menu");
        w.startRun("Ember");
        for (World.State s : World.State.values()) {
            if (s == World.State.MENU) {
                continue;
            }
            w.state = s;
            r.render(w, null, null, img);
            assertTrue(distinctColors(img) > 8, s.name());
        }
    }

    @Test
    void rendersBothFormsOfEveryBoss() {
        Renderer r = new Renderer();
        World w = new World(9);
        w.startRun("Ember");
        w.state = World.State.FIGHT;
        BufferedImage img = new BufferedImage(320, 180, BufferedImage.TYPE_INT_ARGB);
        for (int i = 0; i < w.roster.size(); i++) {
            w.boss = w.roster.create(i);
            w.boss.x = 160;
            w.boss.y = 90;
            java.util.Set<FormKind> seen = new java.util.HashSet<>();
            seen.add(w.boss.formKind());
            r.render(w, null, null, img);
            assertTrue(distinctColors(img) > 10);
            w.boss.hp = w.boss.maxHp * 0.3;
            for (int t = 0; t < 60 * 9 && seen.size() < 2; t++) {
                w.projectiles.clear();
                w.boss.update(w, 1.0 / 60);
                seen.add(w.boss.formKind());
            }
            r.render(w, null, null, img);
            assertTrue(distinctColors(img) > 10);
            assertEquals(2, seen.size(), "cada jefe debe mostrar sombra y slime: " + w.boss.name);
        }
    }

    @Test
    void selfTestPassesHeadless() {
        assertTrue(SelfTest.run());
    }
}
