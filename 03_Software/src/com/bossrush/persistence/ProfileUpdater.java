package com.bossrush.persistence;

import com.bossrush.core.RunResult;
import com.bossrush.events.GameEvent;
import com.bossrush.events.GameListener;

/** Observador: al terminar una partida actualiza y guarda el perfil del jugador. */
public class ProfileUpdater implements GameListener {
    private final ProfileRepository repository;

    public ProfileUpdater(ProfileRepository repository) {
        this.repository = repository;
    }

    @Override
    public void onEvent(GameEvent event, Object data) {
        if (event != GameEvent.RUN_ENDED || !(data instanceof RunResult r)) {
            return;
        }
        PlayerProfile p = repository.find(r.playerName()).orElseGet(() -> new PlayerProfile(r.playerName()));
        p.runs++;
        if (r.victory()) {
            p.victories++;
            if (p.bestTimeSeconds == 0 || r.seconds() < p.bestTimeSeconds) {
                p.bestTimeSeconds = r.seconds();
            }
        }
        p.bestScore = Math.max(p.bestScore, r.score());
        repository.save(p);
    }
}
