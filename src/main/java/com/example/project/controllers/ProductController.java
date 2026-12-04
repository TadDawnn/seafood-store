package com.example.project.controllers;

import com.example.project.models.Product;
import com.example.project.repositories.CategoryRepository;
import com.example.project.services.ProductService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.UUID;

@Controller
public class ProductController {

    @Autowired
    private ProductService productService;

    @Autowired
    private CategoryRepository categoryRepository;

    // ==========================================
    // 1. DÀNH CHO KHÁCH HÀNG (Hiển thị giao diện)
    // ==========================================

    @GetMapping("/shop")
    public String showShopPage(
            @RequestParam(value = "keyword", required = false) String keyword,
            @RequestParam(value = "category", required = false) String category,
            @RequestParam(value = "pageNo", defaultValue = "1") int pageNo,
            @RequestParam(value = "sortField", defaultValue = "price") String sortField,
            @RequestParam(value = "sortDir", defaultValue = "asc") String sortDir,
            Model model) {

        int pageSize = 6;
        Page<Product> page = productService.getProductsWithPaginationAndSearch(keyword, category, pageNo, pageSize, sortField, sortDir);

        model.addAttribute("products", page.getContent());
        model.addAttribute("currentPage", pageNo);
        model.addAttribute("totalPages", page.getTotalPages());
        model.addAttribute("totalItems", page.getTotalElements());

        model.addAttribute("keyword", keyword);
        model.addAttribute("category", category);
        model.addAttribute("sortField", sortField);
        model.addAttribute("sortDir", sortDir);

        model.addAttribute("categories", categoryRepository.findAll());

        return "shop";
    }

    @GetMapping("/shop-detail/{id}")
    public String showProductDetail(@PathVariable Integer id, Model model) {
        Product product = productService.getProductById(id);
        model.addAttribute("product", product);
        return "shop-detail";
    }

    // ==========================================
    // 2. DÀNH CHO ADMIN (Quản lý sản phẩm)
    // ==========================================

    @GetMapping("/admin/products")
    public String listProductsForAdmin(
            @RequestParam(value = "pageNo", defaultValue = "1") int pageNo,
            @RequestParam(value = "pageSize", defaultValue = "20") int pageSize,
            Model model) {

        Page<Product> page = productService.getProductsWithPaginationAndSearch(null, null, pageNo, pageSize, "id", "asc");

        model.addAttribute("products", page.getContent());
        model.addAttribute("currentPage", pageNo);
        model.addAttribute("totalPages", page.getTotalPages());
        model.addAttribute("totalItems", page.getTotalElements());
        model.addAttribute("pageSize", pageSize);

        int startItem = (pageNo - 1) * pageSize + 1;
        long endItem = Math.min((long) pageNo * pageSize, page.getTotalElements());
        model.addAttribute("startItem", page.getTotalElements() == 0 ? 0 : startItem);
        model.addAttribute("endItem", endItem);

        return "admin/product-list";
    }

    @GetMapping("/admin/products/add")
    public String showAddProductForm(Model model) {
        model.addAttribute("product", new Product());
        model.addAttribute("categories", categoryRepository.findAll());
        return "admin/product-form";
    }

    @PostMapping("/admin/products/add")
    public String addProduct(@ModelAttribute("product") Product product,
                             @RequestParam("imageFile") MultipartFile imageFile) throws IOException {

        // NẾU CÓ TẢI FILE TỪ MÁY TÍNH LÊN
        if (!imageFile.isEmpty()) {
            String originalName = StringUtils.cleanPath(imageFile.getOriginalFilename());
            String shortId = UUID.randomUUID().toString().substring(0, 4); // Mã 4 ký tự
            String fileName = shortId + "-" + originalName;

            // 1. Lưu vào thư mục nguồn src/main/resources/static/img/ để backup
            Path srcPath = Paths.get("src/main/resources/static/img/");
            if (!Files.exists(srcPath)) Files.createDirectories(srcPath);
            try (InputStream inputStream = imageFile.getInputStream()) {
                Files.copy(inputStream, srcPath.resolve(fileName), StandardCopyOption.REPLACE_EXISTING);
            }

            // 2. Lưu vào thư mục build target/classes/static/img/ để hiển thị ngay lập tức
            Path targetPath = Paths.get("target/classes/static/img/");
            if (!Files.exists(targetPath)) Files.createDirectories(targetPath);
            try (InputStream inputStream = imageFile.getInputStream()) {
                Files.copy(inputStream, targetPath.resolve(fileName), StandardCopyOption.REPLACE_EXISTING);
            }

            product.setImageUrl(fileName); // Ghi đè tên file tải lên
        }
        // NẾU KHÔNG TẢI FILE, MÀ CŨNG KHÔNG NHẬP ĐƯỜNG DẪN THÌ CHO ẢNH MẶC ĐỊNH
        else if (product.getImageUrl() == null || product.getImageUrl().trim().isEmpty()) {
            product.setImageUrl("default-seafood.jpg");
        }

        productService.crateProduct(product);
        return "redirect:/admin/products";
    }

    @GetMapping("/admin/products/edit/{id}")
    public String showEditProductForm(@PathVariable Integer id, Model model) {
        Product product = productService.getProductById(id);
        model.addAttribute("product", product);
        model.addAttribute("categories", categoryRepository.findAll());
        return "admin/product-form";
    }

    @PostMapping("/admin/products/edit/{id}")
    public String updateProduct(@PathVariable Integer id,
                                @ModelAttribute("product") Product productDetails,
                                @RequestParam("imageFile") MultipartFile imageFile) throws IOException {

        // NẾU CÓ TẢI FILE MỚI TỪ MÁY TÍNH LÊN
        if (!imageFile.isEmpty()) {
            String originalName = StringUtils.cleanPath(imageFile.getOriginalFilename());
            String shortId = UUID.randomUUID().toString().substring(0, 4); // Mã 4 ký tự chống lỗi Windows
            String fileName = shortId + "-" + originalName;

            // 1. Lưu vào thư mục nguồn src/main/resources/static/img/ để backup
            Path srcPath = Paths.get("src/main/resources/static/img/");
            if (!Files.exists(srcPath)) Files.createDirectories(srcPath);
            try (InputStream inputStream = imageFile.getInputStream()) {
                Files.copy(inputStream, srcPath.resolve(fileName), StandardCopyOption.REPLACE_EXISTING);
            }

            // 2. Lưu vào thư mục build target/classes/static/img/ để hiển thị ngay lập tức
            Path targetPath = Paths.get("target/classes/static/img/");
            if (!Files.exists(targetPath)) Files.createDirectories(targetPath);
            try (InputStream inputStream = imageFile.getInputStream()) {
                Files.copy(inputStream, targetPath.resolve(fileName), StandardCopyOption.REPLACE_EXISTING);
            }

            productDetails.setImageUrl(fileName); // Lấy tên file mới upload
        }
        // Ghi chú: Nếu không upload file, Spring Boot tự lấy URL ở ô nhập text để lưu!

        productService.updateProduct(id, productDetails);
        return "redirect:/admin/products";
    }

    @GetMapping("/admin/products/delete/{id}")
    public String deleteProduct(@PathVariable Integer id) {
        productService.deleteProduct(id);
        return "redirect:/admin/products";
    }
}