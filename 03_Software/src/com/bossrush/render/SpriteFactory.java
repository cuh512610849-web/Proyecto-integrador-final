package com.bossrush.render;

import java.awt.image.BufferedImage;
import java.util.HashMap;
import java.util.Map;

/** Genera y almacena en caché los sprites del príncipe Ember (cabello naranja rojizo, atuendo real). */
public final class SpriteFactory {
    public static final int PRINCE_W = 16;
    public static final int PRINCE_H = 24;

    private static final Map<Character, Integer> PALETTE = new HashMap<>();
    static {
        PALETTE.put('o', PixelArt.argb(0x1A1220));
        PALETTE.put('h', PixelArt.argb(0xE8541C));
        PALETTE.put('H', PixelArt.argb(0xFF8A3D));
        PALETTE.put('s', PixelArt.argb(0xF2C9A0));
        PALETTE.put('S', PixelArt.argb(0xD39A74));
        PALETTE.put('e', PixelArt.argb(0x2A1A3A));
        PALETTE.put('c', PixelArt.argb(0xF5C542));
        PALETTE.put('C', PixelArt.argb(0xB8860B));
        PALETTE.put('b', PixelArt.argb(0x2B4C9B));
        PALETTE.put('B', PixelArt.argb(0x1C3270));
        PALETTE.put('w', PixelArt.argb(0xF4F1E8));
        PALETTE.put('r', PixelArt.argb(0xA3202E));
        PALETTE.put('p', PixelArt.argb(0x2A2A44));
        PALETTE.put('k', PixelArt.argb(0x4A2E1A));
        PALETTE.put('y', PixelArt.argb(0xCFD8E3));
    }

    private static final String[] UPPER = {
        ".....c.cc.c.....",
        ".....cccccc.....",
        "...ohHhhHhhHo...",
        "..ohhhHhhhhHho..",
        "..ohhhhhhhhhho..",
        "..ohhsssssshho..",
        "..ohsessssesho..",
        "..ohsssSSsssho..",
        "...ohssssssho...",
        "....oossssoo....",
        "...obbwwwwbbo...",
        "..orbbbwcwbbro..",
        ".sorbbbcbbbros..",
        ".sorbbbcbbbros..",
        ".soCbbbBBbbbCos.",
        "...obbbBBbbbo...",
        "...orrbBBbrro...",
        "...orrccccrro...",
    };
    private static final String[][] LEGS = {
        {
            "....oppppppo....",
            "....oppoppo.....",
            "....okkookko....",
            "....okkookko....",
            "................",
            "................",
        },
        {
            "....oppppppo....",
            "....opppoppo....",
            "....okko.okko...",
            "....okko.okko...",
            "................",
            "................",
        },
        {
            "....oppppppo....",
            "...oppo.oppo....",
            "...okko..okko...",
            "...okko..okko...",
            "................",
            "................",
        },
    };

    private final Map<String, BufferedImage> cache = new HashMap<>();

    /** @param frame 0 = quieto, 1 y 2 = pasos. @param facing 0 = frente, 1 = espalda, 2 = izquierda, 3 = derecha */
    public BufferedImage prince(int frame, int facing) {
        String key = frame + ":" + facing;
        return cache.computeIfAbsent(key, k -> buildPrince(frame, facing));
    }

    private BufferedImage buildPrince(int frame, int facing) {
        String[] rows = new String[PRINCE_H];
        for (int i = 0; i < UPPER.length; i++) {
            String r = UPPER[i];
            if (facing == 1 && i >= 5 && i <= 9) {
                r = r.replace('s', 'h').replace('S', 'h').replace('e', 'h');
            }
            if (facing >= 2 && i >= 5 && i <= 7) {
                r = r.replace('e', 's');
            }
            rows[i] = r;
        }
        String[] legs = LEGS[frame % 3];
        for (int i = 0; i < legs.length; i++) {
            rows[UPPER.length + i] = legs[i];
        }
        BufferedImage img = PixelArt.fromRows(rows, PALETTE);
        return facing == 2 ? PixelArt.flipHorizontal(img) : img;
    }

    /** Corazón 7x6 para el HUD; lleno o vacío. */
    public BufferedImage heart(boolean full) {
        String[] rows = {
            ".oo.oo.",
            "orrorro",
            "orrrrro",
            ".orrro.",
            "..oro..",
            "...o...",
        };
        Map<Character, Integer> pal = new HashMap<>();
        pal.put('o', PixelArt.argb(0x1A1220));
        pal.put('r', full ? PixelArt.argb(0xE0334C) : PixelArt.argb(0x3A2E48));
        return cache.computeIfAbsent("heart" + full, k -> PixelArt.fromRows(rows, pal));
    }
}
