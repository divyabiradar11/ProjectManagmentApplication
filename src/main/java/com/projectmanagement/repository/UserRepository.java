package com.projectmanagement.repository;
import com.projectmanagement.Modal.User;
import org.apache.el.stream.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface UserRepository extends JpaRepository<User,Long> {

    static Optional findByID(Long userId) {
        return null;
    }

    User findByEmail(String email);
}
