package lk.epola.user.service;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import lk.epola.user.dto.ChangePasswordRequest;
import lk.epola.user.dto.UpdateMeRequest;
import lk.epola.user.dto.UserResponse;
import lk.epola.user.exception.ApiException;
import lk.epola.user.model.User;
import lk.epola.user.repository.UserRepository;

@Service
public class AccountServiceImpl implements AccountService {

    private final UserRepository users;
    private final PasswordEncoder encoder;

    public AccountServiceImpl(UserRepository users, PasswordEncoder encoder) {
        this.users = users;
        this.encoder = encoder;
    }

    @Override
    @Transactional(readOnly = true)
    public UserResponse getMe(Long userId) {
        return UserResponse.from(find(userId));
    }

    @Override
    @Transactional
    public UserResponse updateMe(Long userId, UpdateMeRequest request) {
        User user = find(userId);

        // Only check for a clash when the value actually changes.
        String email = request.email().toLowerCase();
        if (!email.equals(user.getEmail()) && users.existsByEmail(email)) {
            throw ApiException.conflict("That email is already registered");
        }
        if (!request.phone().equals(user.getPhone()) && users.existsByPhone(request.phone())) {
            throw ApiException.conflict("That phone number is already registered");
        }

        user.updateDetails(request.fullName(), email, request.phone(), request.businessName());
        return UserResponse.from(user);
    }

    @Override
    @Transactional
    public void changePassword(Long userId, ChangePasswordRequest request) {
        User user = find(userId);
        user.changePassword(request.oldPassword(), request.newPassword(), encoder);
    }

    private User find(Long userId) {
        return users.findById(userId)
                .orElseThrow(() -> ApiException.notFound("User " + userId + " was not found"));
    }
}