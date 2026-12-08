package lk.epola.user.service;

import lk.epola.user.dto.ChangePasswordRequest;
import lk.epola.user.dto.UpdateMeRequest;
import lk.epola.user.dto.UserResponse;

/** What a signed-in user can do with their own account. */
public interface AccountService {

    UserResponse getMe(Long userId);

    UserResponse updateMe(Long userId, UpdateMeRequest request);

    void changePassword(Long userId, ChangePasswordRequest request);
}