package com.mst.alerthub.user.repository;

import java.util.Optional;

import com.mst.alerthub.user.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;

public interface UserRepository extends JpaRepository<User, Long> {


    boolean existsByUsername(String username);

    Optional<User> findByUsername(String username);
}
