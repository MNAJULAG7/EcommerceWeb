package com.Ecommerce.pack.ECommerce.Service;

import com.Ecommerce.pack.ECommerce.Model.Category;
import com.Ecommerce.pack.ECommerce.Payload.CategoryDTO;
import com.Ecommerce.pack.ECommerce.Payload.CategoryResponse;

import java.util.List;


public interface CategoryService {

    CategoryResponse getCategoryDetails(Integer pageNumber,Integer PageSize,String sortBy,String sortOrder);
    CategoryDTO addCategory(CategoryDTO categoryDTO);

    CategoryDTO updateDetails(CategoryDTO categoryDTO);

    CategoryDTO deleteById(Long id);
}
