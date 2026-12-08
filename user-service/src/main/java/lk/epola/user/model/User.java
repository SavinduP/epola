package lk.epola.user.model;

import org.springframework.security.crypto.password.PasswordEncoder;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Table;
import lk.epola.user.exception.ApiException;

@Entity
@Table(name = "users")
public class User extends BaseEntity {

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Role role;

    @Column(nullable = false)
    private String fullName;

    @Column(nullable = false, unique = true)
    private String email;

    @Column(nullable = false, unique = true)
    private String phone;

    @Column(nullable = false)
    private String passwordHash;

    private String businessName;

    protected User() {
        // required by JPA
    }

    public User(Role role, String fullName, String email, String phone,
                String passwordHash, String businessName) {
        this.role = role;
        this.fullName = fullName;
        this.email = email.toLowerCase();
        this.phone = phone;
        this.passwordHash = passwordHash;
        this.businessName = businessName;
    }

    /** Changes the editable details. The role and the password are not touched here. */
    public void updateDetails(String fullName, String email, String phone, String businessName) {
        this.fullName = fullName;
        this.email = email.toLowerCase();
        this.phone = phone;
        this.businessName = businessName;
    }

    /**
     * Replaces the password after checking the old one. The encoder hashes the new
     * password, so the plain text is never stored.
     */
    public void changePassword(String oldPassword, String newPassword, PasswordEncoder encoder) {
        if (!encoder.matches(oldPassword, passwordHash)) {
            throw ApiException.field("oldPassword", "Your current password is not correct");
        }
        if (encoder.matches(newPassword, passwordHash)) {
            throw ApiException.field("newPassword", "Choose a password you have not used just now");
        }
        this.passwordHash = encoder.encode(newPassword);
    }

    public Role getRole() { return role; }

    public String getFullName() { return fullName; }

    public String getEmail() { return email; }

    public String getPhone() { return phone; }

    public String getPasswordHash() { return passwordHash; }

    public String getBusinessName() { return businessName; }
}