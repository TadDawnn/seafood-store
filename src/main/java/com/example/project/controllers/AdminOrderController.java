package com.example.project.controllers;

import com.example.project.models.Order;
import com.example.project.repositories.OrderRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/admin/orders")
public class AdminOrderController {

    @Autowired
    private OrderRepository orderRepository;

    // 1. Xem danh sách đơn hàng (Sắp xếp mới nhất lên đầu)
    @GetMapping
    public String listOrders(Model model) {
        model.addAttribute("orders", orderRepository.findAll(Sort.by(Sort.Direction.DESC, "orderDate")));
        return "admin/order-list";
    }

    // 2. Cập nhật trạng thái đơn hàng
    @GetMapping("/update-status/{id}")
    public String updateOrderStatus(@PathVariable("id") Integer id, @RequestParam("status") String status) {
        Order order = orderRepository.findById(id).orElse(null);
        if (order != null) {
            order.setStatus(status);
            orderRepository.save(order);
        }
        return "redirect:/admin/orders";
    }


    @GetMapping("/view/{id}")
    public String viewOrderDetails(@PathVariable("id") Integer id, Model model) {
        Order order = orderRepository.findById(id).orElse(null);
        model.addAttribute("order", order);
        return "admin/order-detail";
    }
}