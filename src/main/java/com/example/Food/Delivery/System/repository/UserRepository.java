package com.example.Food.Delivery.System.repository;

import com.example.Food.Delivery.System.entity.User;
import com.example.Food.Delivery.System.enums.Role;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface UserRepository extends JpaRepository<User,Long> {
    Optional<User> findByEmail(String email);
    boolean existsByEmail(String email);

    List<User> findByRole(Role role);
}
