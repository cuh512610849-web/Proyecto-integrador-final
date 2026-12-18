package com.bossrush.ui;

import com.bossrush.persistence.FileProfileRepository;
import com.bossrush.persistence.PlayerProfile;
import java.nio.file.Path;

/** Crea perfiles ficticios válidos (con su suma de integridad) para probar el menú sin jugar. */
public final class DemoData {
    private DemoData() { }

    public static void create(Path dir) {
        FileProfileRepository repo = new FileProfileRepository(dir);
        String[][] rows = {{"Ember", "12", "3", "7420", "412.50"}, {"Aurelio", "5", "1", "6105", "538.20"}, {"Invitado", "2", "0", "1850", "0"}};
        for (String[] r : rows) {
            PlayerProfile p = new PlayerProfile(r[0]);
            p.runs = Integer.parseInt(r[1]);
            p.victories = Integer.parseInt(r[2]);
            p.bestScore = Integer.parseInt(r[3]);
            p.bestTimeSeconds = Double.parseDouble(r[4]);
            repo.save(p);
        }
        System.out.println("Datos ficticios creados en " + dir.toAbsolutePath());
    }
}
