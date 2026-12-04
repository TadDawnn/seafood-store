package com.example.project.controllers;

import com.example.project.models.Product;
import com.example.project.services.ProductService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
public class HomeController {

    @Autowired
    private ProductService productService;

    @GetMapping({"/", "/index", "/home"})
    public String homePage(
            @RequestParam(value = "pageNo", defaultValue = "1") int pageNo,
            Model model) {

        int pageSize = 8;


        Page<Product> page = productService.getProductsWithPaginationAndSearch(null, null, pageNo, pageSize, "id", "desc");


        model.addAttribute("products", page.getContent());
        model.addAttribute("currentPage", pageNo);
        model.addAttribute("totalPages", page.getTotalPages());

        return "index";
    }

    // Trang liên hệ
    @GetMapping("/contact")
    public String contactPage() {
        return "contact";
    }
}