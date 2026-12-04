package com.example.project.repositories;

import com.example.project.models.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface UserRepository extends JpaRepository<User, Integer> {

    // Tìm tài khoản theo tên đăng nhập (Dùng cho lúc Login)
    User findByUsername(String username);

    // Kiểm tra xem tên đăng nhập đã có ai xài chưa (Dùng cho lúc Register)
    boolean existsByUsername(String username);
}