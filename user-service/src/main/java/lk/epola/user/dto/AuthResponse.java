package lk.epola.user.dto;

import lk.epola.user.model.Role;

public record AuthResponse(
        String token,
        Long userId,
        Role role,
        String name) {
}