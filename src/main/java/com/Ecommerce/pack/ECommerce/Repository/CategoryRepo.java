package com.Ecommerce.pack.ECommerce.Repository;

import com.Ecommerce.pack.ECommerce.Model.Category;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CategoryRepo extends JpaRepository<Category,Long> {
    Category findByCategoryName(String c); // handled by jpa
    // findBy followed by  variable name -> first leeter becomes capital;
}
