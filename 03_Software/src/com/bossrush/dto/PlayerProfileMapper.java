package com.bossrush.dto;

import com.bossrush.persistence.PlayerProfile;

/** Mapeador explícito entidad -> DTO. */
public final class PlayerProfileMapper {
    private PlayerProfileMapper() { }

    public static PlayerProfileDTO toDto(PlayerProfile p) {
        return new PlayerProfileDTO(p.name, p.runs, p.victories, p.bestScore, p.bestTimeSeconds);
    }
}
