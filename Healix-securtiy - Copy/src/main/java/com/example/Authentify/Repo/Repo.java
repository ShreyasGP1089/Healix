package com.example.Authentify.Repo;

import com.example.Authentify.Model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface Repo extends JpaRepository<User, Long> {

    Optional<User> findByEmail(String email);
    Optional<User> findByName(String name);  // Add this method
    boolean existsByEmail(String email);
    boolean existsByName(String name);       // Add this method
    Optional<User> findByUserId(String userId);
    @Query("SELECT u.name FROM User u WHERE u.email = :email")
    String findNameByEmail(@Param("email") String email);

}
