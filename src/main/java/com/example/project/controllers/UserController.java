package com.example.project.controllers;

import com.example.project.models.User;
import com.example.project.repositories.UserRepository;
import com.example.project.services.UserService;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
public class UserController {

    @Autowired
    private UserService userService;

    @Autowired
    private UserRepository userRepository; // THÊM REPOSITORY ĐỂ LƯU CẬP NHẬT

    // HIỂN THỊ TRANG ĐĂNG NHẬP
    @GetMapping("/login")
    public String showLoginPage() {
        return "login"; // Trả về file login.html
    }

    // XỬ LÝ KHI NGƯỜI DÙNG BẤM NÚT "ĐĂNG NHẬP"
    @PostMapping("/login")
    public String processLogin(@RequestParam("username") String username,
                               @RequestParam("password") String password,
                               HttpSession session,
                               Model model) {
        User user = userService.login(username, password);

        if (user != null) {
            session.setAttribute("loggedInUser", user);
            if ("ADMIN".equals(user.getRole())) {
                return "redirect:/";
            } else {
                return "redirect:/";
            }
        } else {
            model.addAttribute("error", "Sai tên đăng nhập hoặc mật khẩu!");
            return "login";
        }
    }

    // HIỂN THỊ TRANG ĐĂNG KÝ
    @GetMapping("/register")
    public String showRegisterPage() {
        return "register";
    }

    // XỬ LÝ KHI NGƯỜI DÙNG BẤM NÚT "ĐĂNG KÝ"
    @PostMapping("/register")
    public String processRegister(@ModelAttribute User user, Model model) {
        try {
            userService.register(user);
            return "redirect:/login";
        } catch (RuntimeException e) {
            model.addAttribute("error", e.getMessage());
            return "register";
        }
    }

    // XỬ LÝ ĐĂNG XUẤT
    @GetMapping("/logout")
    public String logout(HttpSession session) {
        session.removeAttribute("loggedInUser");
        session.invalidate();
        return "redirect:/";
    }

    // HIỂN THỊ TRANG THÔNG TIN CÁ NHÂN
    @GetMapping("/profile")
    public String showProfilePage(HttpSession session, Model model) {
        User loggedInUser = (User) session.getAttribute("loggedInUser");
        if (loggedInUser == null) {
            return "redirect:/login";
        }
        model.addAttribute("user", loggedInUser);
        return "profile";
    }

    // XỬ LÝ CẬP NHẬT THÔNG TIN CÁ NHÂN
    @PostMapping("/profile/update")
    public String updateProfile(
            @RequestParam("fullName") String fullName,
            @RequestParam("email") String email,
            @RequestParam("phone") String phone,
            HttpSession session,
            Model model) {

        try {
            User loggedInUser = (User) session.getAttribute("loggedInUser");
            if (loggedInUser == null) {
                return "redirect:/login";
            }

            // Cập nhật thông tin mới
            loggedInUser.setFullName(fullName);
            loggedInUser.setEmail(email);
            loggedInUser.setPhone(phone);

            // Lưu đè xuống Database
            userRepository.save(loggedInUser);

            // Cập nhật lại thông tin mới vào Session
            session.setAttribute("loggedInUser", loggedInUser);

            model.addAttribute("message", "✅ Cập nhật thông tin cá nhân thành công!");
            model.addAttribute("user", loggedInUser);
            return "profile";

        } catch (Exception e) {
            model.addAttribute("error", "Lỗi khi cập nhật: " + e.getMessage());
            return "profile";
        }
    }
}