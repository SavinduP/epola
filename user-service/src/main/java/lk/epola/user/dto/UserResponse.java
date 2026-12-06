package lk.epola.user.dto;

import lk.epola.user.model.Role;
import lk.epola.user.model.User;

public record UserResponse(
        Long id,
        Role role,
        String fullName,
        String email,
        String phone,
        String businessName) {

    public static UserResponse from(User user) {
        return new UserResponse(
                user.getId(),
                user.getRole(),
                user.getFullName(),
                user.getEmail(),
                user.getPhone(),
                user.getBusinessName());
    }
}