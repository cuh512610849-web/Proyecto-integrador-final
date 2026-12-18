package com.bossrush;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.bossrush.core.GameConfig;
import com.bossrush.game.World;
import com.bossrush.core.InputState;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import org.junit.jupiter.api.Test;

/** Reglas de arquitectura (RNF-03, RNF-10), resolución (RNF-09) y rendimiento (RNF-01) verificables. */
class ArchitectureAndQualityTest {
    private static final Path SRC = Path.of("src/com/bossrush");

    private static List<String> importsOf(String pkg) throws IOException {
        try (Stream<Path> files = Files.walk(SRC.resolve(pkg))) {
            return files.filter(p -> p.toString().endsWith(".java")).flatMap(p -> {
                try {
                    return Files.readAllLines(p).stream();
                } catch (IOException e) {
                    throw new IllegalStateException(e);
                }
            }).filter(l -> l.startsWith("import ")).collect(Collectors.toList());
        }
    }

    @Test
    void bossPackageDoesNotDependOnWorldRenderOrUi() throws IOException {
        for (String line : importsOf("boss")) {
            assertFalse(line.contains("com.bossrush.game") || line.contains("com.bossrush.render") || line.contains("com.bossrush.ui"), line);
        }
    }

    @Test
    void corePackageIsALeaf() throws IOException {
        for (String line : importsOf("core")) {
            assertFalse(line.contains("com.bossrush."), line);
        }
    }

    @Test
    void gameLogicNeverUsesNetworkOrSwing() throws IOException {
        for (String pkg : List.of("core", "model", "boss", "game", "events", "persistence", "dto")) {
            for (String line : importsOf(pkg)) {
                assertFalse(line.contains("java.net") || line.contains("javax.swing") || line.contains("java.awt"), pkg + ": " + line);
            }
        }
    }

    @Test
    void internalResolutionAndScaleAreFixed() {
        assertEquals(320, GameConfig.WIDTH);
        assertEquals(180, GameConfig.HEIGHT);
        assertEquals(3, GameConfig.SCALE);
        assertEquals(960, GameConfig.WIDTH * GameConfig.SCALE);
    }

    @Test
    void fullRunSimulationFinishesUnderTenSeconds() {
        long start = System.nanoTime();
        World w = new World(42);
        w.startRun("Rendim");
        InputState in = new InputState();
        int guard = 0;
        while (w.state != World.State.WIN && guard++ < 60 * 60 * 20) {
            if (w.state == World.State.FIGHT) {
                w.player.hp = 3;
                w.player.x = w.boss.x;
                w.player.y = w.boss.y + 16;
                w.player.facingX = 0;
                w.player.facingY = -1;
                in.attackPressed = true;
            }
            w.update(1.0 / 60, in);
        }
        double seconds = (System.nanoTime() - start) / 1e9;
        assertTrue(w.state == World.State.WIN);
        assertTrue(seconds < 10, "duracion: " + seconds);
    }
}
