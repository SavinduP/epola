package lk.epola.user.service;

import java.util.LinkedHashMap;
import java.util.Map;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import feign.FeignException;
import lk.epola.user.client.SellerClient;
import lk.epola.user.dto.AuthResponse;
import lk.epola.user.dto.LoginRequest;
import lk.epola.user.dto.RegisterRequest;
import lk.epola.user.exception.ApiException;
import lk.epola.user.model.Role;
import lk.epola.user.model.User;
import lk.epola.user.repository.UserRepository;

@Service
public class AuthServiceImpl implements AuthService {

    private final UserRepository users;
    private final PasswordEncoder encoder;
    private final JwtService jwt;
    private final SellerClient sellers;

    public AuthServiceImpl(UserRepository users, PasswordEncoder encoder, JwtService jwt, SellerClient sellers) {
        this.users = users;
        this.encoder = encoder;
        this.jwt = jwt;
        this.sellers = sellers;
    }

    /**
     * One transaction: if the seller profile cannot be created, the exception rolls
     * back the user row too, so we never keep a seller account without a profile.
     */
    @Override
    @Transactional
    public AuthResponse register(RegisterRequest request) {
        String email = request.email().toLowerCase();
        if (users.existsByEmail(email)) {
            throw ApiException.conflict("That email is already registered");
        }
        if (users.existsByPhone(request.phone())) {
            throw ApiException.conflict("That phone number is already registered");
        }
        if (request.role() == Role.SELLER) {
            checkSellerFields(request);
        }

        User user = users.save(new User(request.role(), request.fullName(), email, request.phone(),
                encoder.encode(request.password()), request.businessName()));

        if (user.getRole() == Role.SELLER) {
            createSellerProfile(user, request);
        }
        return toResponse(user);
    }

    @Override
    @Transactional(readOnly = true)
    public AuthResponse login(LoginRequest request) {
        // The same message for both failures, so nobody can tell which emails exist.
        User user = users.findByEmail(request.email().toLowerCase())
                .orElseThrow(() -> ApiException.unauthorized("Wrong email or password"));
        if (!encoder.matches(request.password(), user.getPasswordHash())) {
            throw ApiException.unauthorized("Wrong email or password");
        }
        return toResponse(user);
    }

    // A seller must send the fields that match their seller type.
    private void checkSellerFields(RegisterRequest request) {
        Map<String, String> errors = new LinkedHashMap<>();
        if (isBlank(request.sellerType())) {
            errors.put("sellerType", "Please choose Farmer or Stallholder");
        } else if ("STALLHOLDER".equals(request.sellerType())) {
            if (isBlank(request.stallCode())) {
                errors.put("stallCode", "Please enter your stall number");
            }
            if (isBlank(request.zone())) {
                errors.put("zone", "Please choose your zone");
            }
        } else if (isBlank(request.farmLocation())) {
            errors.put("farmLocation", "Please enter your farm location");
        }
        if (!errors.isEmpty()) {
            throw ApiException.fields(errors);
        }
    }

    private void createSellerProfile(User user, RegisterRequest request) {
        boolean stallholder = "STALLHOLDER".equals(request.sellerType());
        String displayName = isBlank(request.businessName()) ? user.getFullName() : request.businessName();

        SellerClient.NewSeller profile = new SellerClient.NewSeller(
                user.getId(),
                request.sellerType(),
                displayName,
                user.getPhone(),
                stallholder ? request.stallCode().toUpperCase() : null,
                stallholder ? request.zone().toUpperCase() : null,
                stallholder ? null : request.farmLocation(),
                stallholder ? null : request.farmSize());
        try {
            sellers.create(profile);
        } catch (FeignException e) {
            // seller-service is down or too slow. An ApiException from the error
            // decoder is not a FeignException, so it passes through unchanged.
            throw ApiException.unavailable("We could not create your seller profile. Please try again");
        }
    }

    private AuthResponse toResponse(User user) {
        return new AuthResponse(jwt.createToken(user), user.getId(), user.getRole(), user.getFullName());
    }

    private static boolean isBlank(String value) {
        return value == null || value.isBlank();
    }
}