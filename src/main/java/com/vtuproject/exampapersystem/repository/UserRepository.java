package com.vtuproject.exampapersystem.repository;

import com.vtuproject.exampapersystem.model.Role;
import com.vtuproject.exampapersystem.model.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Long> {

    Optional<User> findByEmail(String email);

    boolean existsByEmail(String email);

    List<User> findByRoleOrderByFullNameAsc(Role role);
}