package com.Ecommerce.pack.ECommerce.Service;

import com.Ecommerce.pack.ECommerce.ExceptionHandllingAlone.APIException;
import com.Ecommerce.pack.ECommerce.ExceptionHandllingAlone.ResourceNotFoundException;
import com.Ecommerce.pack.ECommerce.Model.Category;
import com.Ecommerce.pack.ECommerce.Payload.CategoryDTO;
import com.Ecommerce.pack.ECommerce.Payload.CategoryResponse;
import com.Ecommerce.pack.ECommerce.Repository.CategoryRepo;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.ArrayList;
import java.util.List;
@Service
public class CategoryServiceImple implements CategoryService{
//    List<Category> things = new ArrayList<>();
    @Autowired
    private CategoryRepo cr;

    @Autowired
    private ModelMapper modelMapper;

    @Override
    public CategoryResponse getCategoryDetails(Integer pageNumber, Integer pageSize,String sortBy, String sortOrder) {
        Sort sortByAndOrder;
        if(sortOrder.equalsIgnoreCase("desc"))
            sortByAndOrder= Sort.by(sortBy).descending();
        else
            sortByAndOrder= Sort.by(sortBy).ascending();

        Pageable pageDetails = PageRequest.of(pageNumber,pageSize,sortByAndOrder);
        Page<Category> categoryPage = cr.findAll(pageDetails);
        List<Category> categories = categoryPage.getContent();
       if(categories.isEmpty())
           throw new APIException("Category is empty");

       List<CategoryDTO> categoryDTOS = categories.stream()
               .map(category -> modelMapper.map(category,CategoryDTO.class))
               .toList();
       CategoryResponse categoryResponse = new CategoryResponse();
       categoryResponse.setContent(categoryDTOS);
       categoryResponse.setPageNumber(categoryPage.getNumber());// getNumber used to get the pagenumber in page interface
       categoryResponse.setPageSize(categoryPage.getSize());
       categoryResponse.setTotalElements(categoryPage.getTotalElements());
       categoryResponse.setTotalPages(categoryPage.getTotalPages());
       categoryResponse.setIsLastPage(categoryPage.isLast());
        return categoryResponse;
    }

    @Override
    public CategoryDTO addCategory(CategoryDTO categoryDTO)
    {   Category category = modelMapper.map(categoryDTO,Category.class);
        Category m = cr.findByCategoryName(categoryDTO.getCategoryName());
        if(m!=null)
            throw new APIException(String.format("%s already exist, give unique",category .getCategoryName()));
        Category savedCategory = cr.save(category);
        CategoryDTO savedCategoryDTO = modelMapper.map(savedCategory, CategoryDTO.class);
        return savedCategoryDTO;
    }

    @Override
    public CategoryDTO updateDetails(CategoryDTO categoryDTO) {

        Category category = modelMapper.map(categoryDTO, Category.class);
        if(cr.existsById(category.getCategoryId()))
            cr.save(category);
        else
            throw new ResourceNotFoundException("Categroy","CategoryId",category.getCategoryId());
       CategoryDTO c = modelMapper.map(category,CategoryDTO.class);
       return c;
    }

    @Override
    public CategoryDTO deleteById(Long id) {
        Category category = cr.findById(id)
                .orElseThrow(()-> new ResourceNotFoundException("Categroy","CategoryId",id));
        cr.delete(category);
        return modelMapper.map(category,CategoryDTO.class);

    }

}
