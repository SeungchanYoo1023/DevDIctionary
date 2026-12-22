package com.personal.devDictionary.repository;

import com.personal.devDictionary.entity.Users;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<Users, Long> {

    Optional<Users> findByEmail(String email);

    Optional<Users> findByGoogle_sub(String google_sub);

    boolean existsByEmail(String email);
}
