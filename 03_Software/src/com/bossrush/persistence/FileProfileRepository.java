package com.bossrush.persistence;

import com.bossrush.core.NameValidator;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.ArrayList;
import java.util.HexFormat;
import java.util.List;
import java.util.Optional;

/**
 * Almacena perfiles en un CSV (separador ';'). Cada fila lleva una suma SHA-256 de integridad:
 * las filas alteradas manualmente se descartan al leer (RNF-06).
 */
public class FileProfileRepository implements ProfileRepository {
    private static final String HEADER = "nombre;partidas;victorias;mejor_puntaje;mejor_tiempo;integridad";
    private static final String SALT = "ember-boss-rush-v1";
    private final Path file;

    public FileProfileRepository(Path directory) {
        this.file = directory.resolve("perfiles.csv");
    }

    public static Path defaultDirectory() {
        String env = System.getenv("BOSSRUSH_HOME");
        if (env != null && !env.isBlank()) {
            return Path.of(env);
        }
        return Path.of(System.getProperty("user.home"), ".bossrush");
    }

    @Override
    public Optional<PlayerProfile> find(String name) {
        return readAll().stream().filter(p -> p.name.equalsIgnoreCase(name)).findFirst();
    }

    @Override
    public void save(PlayerProfile profile) {
        if (!NameValidator.isValid(profile.name)) {
            throw new IllegalArgumentException("Nombre de perfil invalido");
        }
        List<PlayerProfile> all = readAll();
        all.removeIf(p -> p.name.equalsIgnoreCase(profile.name));
        all.add(profile);
        List<String> lines = new ArrayList<>();
        lines.add(HEADER);
        for (PlayerProfile p : all) {
            lines.add(body(p) + ";" + checksum(p));
        }
        try {
            Files.createDirectories(file.getParent());
            Files.write(file, lines, StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    private List<PlayerProfile> readAll() {
        List<PlayerProfile> result = new ArrayList<>();
        if (!Files.exists(file)) {
            return result;
        }
        try {
            for (String line : Files.readAllLines(file, StandardCharsets.UTF_8)) {
                if (line.equals(HEADER) || line.isBlank()) {
                    continue;
                }
                parse(line).ifPresent(result::add);
            }
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
        return result;
    }

    private Optional<PlayerProfile> parse(String line) {
        String[] f = line.split(";");
        if (f.length != 6 || !NameValidator.isValid(f[0])) {
            return Optional.empty();
        }
        try {
            PlayerProfile p = new PlayerProfile(f[0]);
            p.runs = Integer.parseInt(f[1]);
            p.victories = Integer.parseInt(f[2]);
            p.bestScore = Integer.parseInt(f[3]);
            p.bestTimeSeconds = Double.parseDouble(f[4]);
            p.integrity = f[5];
            return checksum(p).equals(f[5]) ? Optional.of(p) : Optional.empty();
        } catch (NumberFormatException e) {
            return Optional.empty();
        }
    }

    private static String body(PlayerProfile p) {
        return p.name + ";" + p.runs + ";" + p.victories + ";" + p.bestScore + ";" + String.format(java.util.Locale.ROOT, "%.2f", p.bestTimeSeconds);
    }

    private static String checksum(PlayerProfile p) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] d = md.digest((SALT + body(p)).getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(d);
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException(e);
        }
    }
}
