package com.example.project.controllers;

import com.example.project.models.Order;
import com.example.project.models.OrderDetail;
import com.example.project.repositories.OrderDetailRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.time.LocalDate;
import java.time.ZoneId;
import java.util.List;

@Controller
public class AdminRevenueController {

    @Autowired
    private OrderDetailRepository orderDetailRepository;

    @GetMapping("/admin/revenue")
    public String showRevenueDashboard(@RequestParam(value = "date", required = false) String dateStr, Model model) {

        LocalDate selectedDate = (dateStr == null || dateStr.isEmpty()) ? LocalDate.now() : LocalDate.parse(dateStr);

        double dailyRevenue = 0;
        double monthlyRevenue = 0;
        double yearlyRevenue = 0;


        String[] chartLabels = new String[7];
        double[] chartData = new double[7];

        for (int i = 0; i < 7; i++) {
            chartLabels[i] = selectedDate.minusDays(6 - i).toString();
            chartData[i] = 0.0;
        }


        List<OrderDetail> allDetails = orderDetailRepository.findAll();

        for (OrderDetail od : allDetails) {
            Order order = od.getOrder();

            if (order == null || order.getOrderDate() == null || !"COMPLETED".equals(order.getStatus())) {
                continue;
            }

            LocalDate orderDate = order.getOrderDate().toInstant().atZone(ZoneId.systemDefault()).toLocalDate();
            double itemTotal = od.getPrice() * od.getQuantity();

            // Tính doanh thu Ngày được chọn
            if (orderDate.equals(selectedDate)) {
                dailyRevenue += itemTotal;
            }
            // Tính doanh thu Tháng được chọn
            if (orderDate.getMonth() == selectedDate.getMonth() && orderDate.getYear() == selectedDate.getYear()) {
                monthlyRevenue += itemTotal;
            }
            // Tính doanh thu Năm được chọn
            if (orderDate.getYear() == selectedDate.getYear()) {
                yearlyRevenue += itemTotal;
            }

            // Tính dữ liệu cho biểu đồ 7 ngày
            for (int i = 0; i < 7; i++) {
                if (orderDate.equals(selectedDate.minusDays(6 - i))) {
                    chartData[i] += itemTotal;
                }
            }
        }

        // Đẩy dữ liệu sang View
        model.addAttribute("selectedDate", selectedDate.toString());
        model.addAttribute("dailyRevenue", dailyRevenue);
        model.addAttribute("monthlyRevenue", monthlyRevenue);
        model.addAttribute("yearlyRevenue", yearlyRevenue);
        model.addAttribute("chartLabels", chartLabels);
        model.addAttribute("chartData", chartData);

        return "admin/dashboard";
    }
}