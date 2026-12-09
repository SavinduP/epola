package lk.epola.user.controller;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import jakarta.validation.Valid;
import lk.epola.user.config.CurrentUser;
import lk.epola.user.dto.ChangePasswordRequest;
import lk.epola.user.dto.UpdateMeRequest;
import lk.epola.user.dto.UserResponse;
import lk.epola.user.service.AccountService;

/** The signed-in user's own account. The CurrentUser comes from the gateway's headers. */
@RestController
@RequestMapping("/api/users")
public class UserController {

    private final AccountService accountService;

    public UserController(AccountService accountService) {
        this.accountService = accountService;
    }

    @GetMapping("/me")
    public UserResponse me(CurrentUser user) {
        return accountService.me(user.id());
    }

    @PutMapping("/me")
    public UserResponse updateMe(CurrentUser user, @Valid @RequestBody UpdateMeRequest request) {
        return accountService.updateMe(user.id(), request);
    }

    @PutMapping("/me/password")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void changePassword(CurrentUser user, @Valid @RequestBody ChangePasswordRequest request) {
        accountService.changePassword(user.id(), request);
    }
}