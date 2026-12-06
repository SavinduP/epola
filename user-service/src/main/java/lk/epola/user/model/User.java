package lk.epola.user.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "users")
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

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

    public Long getId() { return id; }

    public Role getRole() { return role; }

    public String getFullName() { return fullName; }

    public String getEmail() { return email; }

    public String getPhone() { return phone; }

    public String getPasswordHash() { return passwordHash; }

    public String getBusinessName() { return businessName; }

    // No setter for passwordHash on purpose (encapsulation).
    // changePassword(old, new, encoder) comes tomorrow, once the encoder class exists.
}