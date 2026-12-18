package com.bossrush;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.bossrush.core.RunResult;
import com.bossrush.core.ScoreCalculator;
import com.bossrush.dto.PlayerProfileDTO;
import com.bossrush.dto.PlayerProfileMapper;
import com.bossrush.events.GameEvent;
import com.bossrush.persistence.FileProfileRepository;
import com.bossrush.persistence.PlayerProfile;
import com.bossrush.persistence.ProfileUpdater;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class PersistenceAndDtoTest {
    @TempDir
    Path dir;

    @Test
    void roundTripsProfiles() {
        FileProfileRepository repo = new FileProfileRepository(dir);
        PlayerProfile p = new PlayerProfile("Ember");
        p.runs = 3;
        p.victories = 1;
        p.bestScore = 4200;
        p.bestTimeSeconds = 301.5;
        repo.save(p);
        PlayerProfile loaded = repo.find("ember").orElseThrow();
        assertEquals(3, loaded.runs);
        assertEquals(4200, loaded.bestScore);
        assertEquals(301.5, loaded.bestTimeSeconds, 0.01);
    }

    @Test
    void rejectsTamperedRows() throws IOException {
        FileProfileRepository repo = new FileProfileRepository(dir);
        PlayerProfile p = new PlayerProfile("Ember");
        p.bestScore = 100;
        repo.save(p);
        Path file = dir.resolve("perfiles.csv");
        String text = Files.readString(file, StandardCharsets.UTF_8).replace(";100;", ";999999;");
        Files.writeString(file, text, StandardCharsets.UTF_8);
        assertTrue(repo.find("Ember").isEmpty(), "la fila alterada debe descartarse");
    }

    @Test
    void refusesToSaveInvalidNames() {
        FileProfileRepository repo = new FileProfileRepository(dir);
        assertThrows(IllegalArgumentException.class, () -> repo.save(new PlayerProfile("../etc")));
    }

    @Test
    void updaterAccumulatesRunsAndKeepsBest() {
        FileProfileRepository repo = new FileProfileRepository(dir);
        ProfileUpdater u = new ProfileUpdater(repo);
        u.onEvent(GameEvent.RUN_ENDED, new RunResult("Ember", false, 2, 4, 120, 1700));
        u.onEvent(GameEvent.RUN_ENDED, new RunResult("Ember", true, 5, 1, 400, 7000));
        u.onEvent(GameEvent.RUN_ENDED, new RunResult("Ember", false, 1, 6, 60, 550));
        u.onEvent(GameEvent.PLAYER_HIT, 1);
        PlayerProfile p = repo.find("Ember").orElseThrow();
        assertEquals(3, p.runs);
        assertEquals(1, p.victories);
        assertEquals(7000, p.bestScore);
        assertEquals(400, p.bestTimeSeconds, 0.01);
    }

    @Test
    void dtoDoesNotExposeIntegrityField() {
        assertFalse(Arrays.stream(PlayerProfileDTO.class.getRecordComponents()).anyMatch(c -> c.getName().toLowerCase().contains("integr")));
        PlayerProfile p = new PlayerProfile("Ember");
        p.integrity = "secreto";
        p.runs = 2;
        PlayerProfileDTO dto = PlayerProfileMapper.toDto(p);
        assertEquals("Ember", dto.name());
        assertEquals(2, dto.runs());
        assertFalse(dto.toString().contains("secreto"));
    }

    @Test
    void scoreCalculatorHandlesBoundaries() {
        assertEquals(0, ScoreCalculator.compute(0, 0, 0, false));
        assertEquals(0, ScoreCalculator.compute(0, 50, 10, false), "nunca negativo");
        assertEquals(2000 - 150, ScoreCalculator.compute(2, 2, 100, false));
        assertEquals(5000 - 75 + 1500 + (900 - 300) * 2, ScoreCalculator.compute(5, 1, 300, true));
        assertEquals(5000 + 1500, ScoreCalculator.compute(5, 0, 5000, true), "sin bonus de tiempo tras 900 s");
    }
}
