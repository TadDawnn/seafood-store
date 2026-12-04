package com.example.project.services;

import com.example.project.models.Order;
import com.example.project.models.OrderDetail;
import com.example.project.models.Product;
import com.example.project.models.User;
import com.example.project.repositories.OrderRepository;
import com.example.project.repositories.ProductRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Map;

@Service
public class OrderService {

    @Autowired
    private OrderRepository orderRepository;

    @Autowired
    private ProductRepository productRepository;

    // Lấy danh sách tất cả đơn hàng (Cho Admin)
    public List<Order> getAllOrders() {
        return orderRepository.findAll();
    }

    @Transactional
    public Order placeOrder(User user, Map<Integer, Integer> cart, String fullName, String address, String phone, String note) {
        Order order = new Order();


        order.setFullName(fullName);
        order.setAddress(address);
        order.setPhone(phone);
        order.setNote(note);
        order.setStatus("PENDING");


        order.setOrderDate(new Date());

        List<OrderDetail> detailsList = new ArrayList<>();


        Double totalPrice = 0.0;


        for (Map.Entry<Integer, Integer> entry : cart.entrySet()) {
            Product product = productRepository.findById(entry.getKey())
                    .orElseThrow(() -> new RuntimeException("Lỗi: Không tìm thấy sản phẩm có ID " + entry.getKey()));

            int quantityToBuy = entry.getValue();
            if (product.getStockQuantity() < quantityToBuy) {
                throw new RuntimeException("Sản phẩm '" + product.getName() + "' không đủ số lượng trong kho! (Còn lại: " + product.getStockQuantity() + ")");
            }

            // Trừ số lượng tồn kho và cập nhật sản phẩm
            product.setStockQuantity(product.getStockQuantity() - quantityToBuy);
            productRepository.save(product);

            OrderDetail detail = new OrderDetail();
            detail.setOrder(order);
            detail.setProduct(product);
            detail.setQuantity(quantityToBuy);


            double priceAsDouble = product.getPrice().doubleValue();
            detail.setPrice(priceAsDouble);

            detailsList.add(detail);

            // Tính tổng tiền món = Giá * Số lượng
            totalPrice += (priceAsDouble * quantityToBuy);
        }

        order.setOrderDetails(detailsList);

        order.setTotalPrice(totalPrice);

        return orderRepository.save(order);
    }
}