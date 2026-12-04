package com.example.project.controllers;

import com.example.project.models.Category;
import com.example.project.services.CategoryService;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/admin/categories")
public class CategoryController {

    @Autowired
    private CategoryService categoryService;

    // 1. HIỂN THỊ DANH SÁCH DANH MỤC
    @GetMapping
    public String listCategories(Model model, HttpSession session) {

        model.addAttribute("categories", categoryService.getAllCategories());
        return "admin/category-list";
    }

    // 2. HIỂN THỊ FORM THÊM MỚI
    @GetMapping("/add")
    public String showAddForm(Model model) {
        model.addAttribute("category", new Category());
        return "admin/category-form";
    }

    // 3. LƯU DANH MỤC MỚI VÀO DB
    @PostMapping("/add")
    public String addCategory(@ModelAttribute("category") Category category) {
        categoryService.addCategory(category);
        return "redirect:/admin/categories";
    }

    // 4. HIỂN THỊ FORM CẬP NHẬT
    @GetMapping("/edit/{id}")
    public String showEditForm(@PathVariable Integer id, Model model) {
        Category category = categoryService.getCategoryById(id);
        if (category != null) {
            model.addAttribute("category", category);
            return "admin/category-form";
        }
        return "redirect:/admin/categories";
    }

    // 5. LƯU CẬP NHẬT VÀO DB
    @PostMapping("/edit/{id}")
    public String updateCategory(@PathVariable Integer id, @ModelAttribute("category") Category categoryDetails) {
        categoryService.updateCategory(id, categoryDetails);
        return "redirect:/admin/categories";
    }

    // 6. XÓA DANH MỤC
    @GetMapping("/delete/{id}")
    public String deleteCategory(@PathVariable Integer id) {
        categoryService.deleteCategory(id);
        return "redirect:/admin/categories";
    }
}