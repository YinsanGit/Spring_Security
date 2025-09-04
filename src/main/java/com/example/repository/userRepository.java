package com.example.repository;

import com.example.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
public interface userRepository extends JpaRepository<User, Long> {

    // And is condition if username and status both true then return user
    Optional<User> findAllByUsernameAndStatus(String username, String status);

    //  Or it mean if one of Username or email is true then return user
    Optional<User> findAllByUsernameOrEmail(String username,String email);

}
