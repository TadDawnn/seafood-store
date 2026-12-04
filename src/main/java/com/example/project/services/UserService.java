package com.example.project.services;

import com.example.project.models.User;
import com.example.project.repositories.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class UserService {

    @Autowired
    private UserRepository userRepository;

    // Lấy danh sách tất cả người dùng (Dành cho Admin quản lý)
    public List<User> getAllUsers() {
        return userRepository.findAll();
    }

    // Luồng ĐĂNG KÝ
    public User register(User user) {
        if (userRepository.existsByUsername(user.getUsername())) {
            throw new RuntimeException("Tên đăng nhập này đã tồn tại. Vui lòng chọn tên khác!");
        }


        return userRepository.save(user);
    }


    public User login(String username, String password) {
        User user = userRepository.findByUsername(username);

        if (user != null && user.getPassword().equals(password)) {
            return user;
        }

        return null;
    }
}