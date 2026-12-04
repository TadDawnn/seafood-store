package com.example.project.repositories;

import com.example.project.models.Product;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface ProductRepository extends JpaRepository<Product, Integer> {

    // Tìm kiếm theo tên có phân trang
    Page<Product> findByNameContainingIgnoreCase(String name, Pageable pageable);

    // Tìm kiếm theo tên Danh mục
    Page<Product> findByCategory_Name(String categoryName, Pageable pageable);

    // Tìm kết hợp cả Danh mục và Tên sản phẩm
    Page<Product> findByCategory_NameAndNameContainingIgnoreCase(String categoryName, String name, Pageable pageable);
}