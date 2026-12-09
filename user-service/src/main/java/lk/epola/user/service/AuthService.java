package lk.epola.user.service;

import lk.epola.user.dto.AuthResponse;
import lk.epola.user.dto.LoginRequest;
import lk.epola.user.dto.RegisterRequest;

/** Sign-up and sign-in. */
public interface AuthService {

    /** Creates an account (and a seller profile for sellers) and signs the user in. */
    AuthResponse register(RegisterRequest request);

    /** Checks the email and password and returns a token. */
    AuthResponse login(LoginRequest request);
}