package com.example.project.controllers;

import com.example.project.models.User;
import com.example.project.services.OrderService;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@Controller
public class OrderController {

    @Autowired
    private OrderService orderService;

    // ==========================================
    // 1. DÀNH CHO KHÁCH HÀNG (Đặt hàng)
    // ==========================================

    @GetMapping("/checkout")
    public String showCheckoutPage(HttpSession session, Model model) {
        User loggedInUser = (User) session.getAttribute("loggedInUser");
        if (loggedInUser == null) {
            return "redirect:/login"; // Ép buộc đăng nhập
        }
        return "checkout";
    }

    @PostMapping("/checkout")
    public String processOrder(
            @RequestParam("fullName") String fullName,
            @RequestParam("address") String address,
            @RequestParam("phone") String phone,
            @RequestParam("note") String note,
            HttpSession session,
            Model model) {

        try {
            User user = (User) session.getAttribute("loggedInUser");

            Map<Integer, Integer> cart = (Map<Integer, Integer>) session.getAttribute("cart");

            if (cart == null || cart.isEmpty()) {
                model.addAttribute("error", "Giỏ hàng của bạn đang trống!");
                return "checkout";
            }


            orderService.placeOrder(user, cart, fullName, address, phone, note);


            session.removeAttribute("cart");

            return "redirect:/";

        } catch (Exception e) {
            model.addAttribute("error", "Lỗi khi đặt hàng: " + e.getMessage());
            return "checkout";
        }
    }
}