package com.Ecommerce.pack.ECommerce.Repository;

import com.Ecommerce.pack.ECommerce.Model.Category;
import com.Ecommerce.pack.ECommerce.Model.Product;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import  java.util.*;

@Repository
public interface ProductRepository extends JpaRepository<Product,Long> {
    List<Product> findByCategoryOrderByPriceAsc(Category category);

    List<Product> findByProductNameLikeIgnoreCase(String keyword);

    Page<Product> findByProductNameLikeIgnoreCase(String s, Pageable pagedetails);

    Page<Product> findByCategoryOrderByPriceAsc(Category category, Pageable pagedetails);
}
