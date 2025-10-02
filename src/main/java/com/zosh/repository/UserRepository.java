package com.zosh.repository;


import org.springframework.data.jpa.repository.JpaRepository;

import com.zosh.model.User;
import org.springframework.data.jpa.repository.Query;

import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Long> {
	
	public User findByEmail(String email);
@Query("select u from User u where u.email=:email")
    Optional<User> findByEmailId(String email);
}
