package lk.epola.user.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import lk.epola.user.model.User;

public interface UserRepository extends JpaRepository<User, Long> {

    Optional<User> findByEmail(String email);

    boolean existsByEmail(String email);

    boolean existsByPhone(String phone);
}