package com.example.project.services;

import com.example.project.models.Product;
import com.example.project.repositories.ProductRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ProductService {

    @Autowired
    private ProductRepository productRepository;

    public List<Product> getAllProducts() {
        return productRepository.findAll();
    }

    public Product crateProduct(Product product) {
        return productRepository.save(product);
    }

    public Product getProductById(Integer id) {
        return productRepository.findById(id).orElse(null);
    }

    public Product updateProduct(Integer id, Product productDetails) {
        Product existingProduct = productRepository.findById(id).orElse(null);

        if (existingProduct != null) {
            // KHÔNG set lại ID vì ID là khóa chính (Primary Key)
            existingProduct.setName(productDetails.getName());
            existingProduct.setStockQuantity(productDetails.getStockQuantity());
            existingProduct.setPrice(productDetails.getPrice());
            // Chỉ cập nhật ảnh mới nếu có truyền lên, tránh làm mất ảnh cũ
            if (productDetails.getImageUrl() != null && !productDetails.getImageUrl().trim().isEmpty()) {
                existingProduct.setImageUrl(productDetails.getImageUrl());
            }
            existingProduct.setCategory(productDetails.getCategory());
            existingProduct.setDescription(productDetails.getDescription());

            return productRepository.save(existingProduct);
        }
        return null;
    }

    public void deleteProduct(Integer id) {
        productRepository.deleteById(id);
    }

    // ==============================================================
    // HÀM XỬ LÝ PHÂN TRANG, TÌM KIẾM THEO TÊN VÀ LỌC THEO DANH MỤC
    // ==============================================================
    public Page<Product> getProductsWithPaginationAndSearch(String keyword, String category, int pageNo, int pageSize,
            String sortField, String sortDir) {

        // 1. Cấu hình chiều sắp xếp
        Sort sort = sortDir.equalsIgnoreCase(Sort.Direction.ASC.name()) ? Sort.by(sortField).ascending()
                : Sort.by(sortField).descending();

        // 2. Cấu hình phân trang (Spring Boot đếm trang từ 0 nên phải -1)
        Pageable pageable = PageRequest.of(pageNo - 1, pageSize, sort);

        boolean hasKeyword = keyword != null && !keyword.isEmpty();
        boolean hasCategory = category != null && !category.isEmpty();

        // 3. Xử lý các điều kiện lọc
        if (hasCategory && hasKeyword) {
            return productRepository.findByCategory_NameAndNameContainingIgnoreCase(category, keyword, pageable);
        } else if (hasCategory) {
            return productRepository.findByCategory_Name(category, pageable);
        } else if (hasKeyword) {
            return productRepository.findByNameContainingIgnoreCase(keyword, pageable);
        }

        // 4. Nếu không lọc gì thì trả về tất cả
        return productRepository.findAll(pageable);
    }
}