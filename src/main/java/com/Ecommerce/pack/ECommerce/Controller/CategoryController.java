package com.Ecommerce.pack.ECommerce.Controller;

import com.Ecommerce.pack.ECommerce.Configuration.AppConstants;
import com.Ecommerce.pack.ECommerce.ExceptionHandllingAlone.ResourceNotFoundException;
import com.Ecommerce.pack.ECommerce.Model.Category;
import com.Ecommerce.pack.ECommerce.Payload.CategoryDTO;
import com.Ecommerce.pack.ECommerce.Payload.CategoryResponse;
import com.Ecommerce.pack.ECommerce.Service.CategoryService;
import com.Ecommerce.pack.ECommerce.Service.CategoryServiceImple;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.lang.module.ResolutionException;
import java.util.List;

@RestController
public class CategoryController {
    @Autowired
    CategoryService c;
    @GetMapping("/details")
    public ResponseEntity<CategoryResponse> getCategoryDetails
            (@RequestParam(name="pageNumber" ,defaultValue= AppConstants.PAGE_NUMBER, required=false) Integer pageNumber,
             @RequestParam(name="pageSize",defaultValue = AppConstants.PAGE_SIZE,required=false)Integer pageSize,
             @RequestParam(name="sortBy",defaultValue = AppConstants.SORT_CATEGORIES_BY,required=false) String sortBy,
             @RequestParam(name= "sortOrder",defaultValue = AppConstants.SORT_DIR, required=false) String sortOrder)

    {  CategoryResponse ca = c.getCategoryDetails(pageNumber,pageSize,sortBy,sortOrder);
        return new ResponseEntity<>(ca, HttpStatus.OK);
        // 202 acceted - it shows
    }


    @PostMapping("/add")
    public ResponseEntity<CategoryDTO> addCategory(@Valid @RequestBody CategoryDTO ca) {
//        try {
//            c.addCategory(ca);
//            return new ResponseEntity<>("added sucessfully", HttpStatus.OK);
//        } catch (ResponseStatusException e) {
//            return new ResponseEntity<>(e.getReason(), e.getStatusCode());
//        }
        CategoryDTO categ = c.addCategory(ca);
            return new ResponseEntity<>(categ, HttpStatus.OK);
    }


//@GetMapping("/add")
//public String method() throws ResponseStatusException
//{
//    throw new ResponseStatusException(HttpStatus.NOT_FOUND,"missing");
//}

       @PutMapping("/update")
        public ResponseEntity<CategoryDTO> updateDetails(@Valid @RequestBody CategoryDTO e) {

               CategoryDTO categoryDTO=c.updateDetails(e);
               return new ResponseEntity<>(categoryDTO, HttpStatus.ACCEPTED);

       }

       @DeleteMapping("/delete/{id}")
    public ResponseEntity<CategoryDTO> deleteById(@PathVariable("id") Long id)
       {

               CategoryDTO m = c.deleteById(id);
               return new ResponseEntity<>(m,HttpStatus.OK);


       }
    }

