package com.project.cts.atinv.repository;

import com.project.cts.atinv.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface UserRepository extends JpaRepository<User,Integer> {
    Optional<User> findByEmail(String email);
    
    List<User> findAllByRole_Role(String role);
}
