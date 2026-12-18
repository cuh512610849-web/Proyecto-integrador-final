package com.bossrush.ui;

import com.bossrush.core.GameConfig;
import com.bossrush.persistence.FileProfileRepository;
import com.bossrush.persistence.ProfileRepository;
import com.bossrush.persistence.ProfileUpdater;
import com.bossrush.game.World;
import javax.swing.JFrame;
import javax.swing.SwingUtilities;
import javax.swing.WindowConstants;

/** Punto de entrada. Sin argumentos abre el juego; --version, --selftest, --demo-data <dir> y --screenshots <dir> funcionan sin ventana. */
public final class Main {
    private Main() { }

    public static void main(String[] args) throws Exception {
        if (args.length > 0) {
            switch (args[0]) {
                case "--version" -> {
                    System.out.println(GameConfig.TITLE + " v" + GameConfig.VERSION);
                    return;
                }
                case "--selftest" -> {
                    System.exit(SelfTest.run() ? 0 : 1);
                    return;
                }
                case "--demo-data" -> {
                    DemoData.create(java.nio.file.Path.of(args.length > 1 ? args[1] : "datos_demo"));
                    return;
                }
                case "--screenshots" -> {
                    Screenshots.generate(args.length > 1 ? args[1] : "capturas");
                    return;
                }
                default -> {
                    System.err.println("Argumento desconocido: " + args[0]);
                    System.exit(2);
                    return;
                }
            }
        }
        ProfileRepository repo = new FileProfileRepository(FileProfileRepository.defaultDirectory());
        World world = new World(System.nanoTime());
        world.events.subscribe(new ProfileUpdater(repo));
        SwingUtilities.invokeLater(() -> {
            JFrame f = new JFrame(GameConfig.TITLE);
            f.setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);
            GamePanel panel = new GamePanel(world, repo);
            f.add(panel);
            f.pack();
            f.setResizable(false);
            f.setLocationRelativeTo(null);
            f.setVisible(true);
            panel.requestFocusInWindow();
        });
    }
}
