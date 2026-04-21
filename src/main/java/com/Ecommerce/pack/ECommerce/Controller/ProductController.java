package com.Ecommerce.pack.ECommerce.Controller;

import com.Ecommerce.pack.ECommerce.Configuration.AppConstants;
import com.Ecommerce.pack.ECommerce.Model.Product;
import com.Ecommerce.pack.ECommerce.Payload.ProductDTO;
import com.Ecommerce.pack.ECommerce.Payload.ProductResponse;
import com.Ecommerce.pack.ECommerce.Repository.ProductRepository;
import com.Ecommerce.pack.ECommerce.Service.ProductService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
@CrossOrigin(origins = "http://localhost:5173")
@RestController
@RequestMapping("/api")
public class ProductController {
    @Autowired
    private ProductService productService;

    @PostMapping("/admin/categories/{categoryId}/product")
    public ResponseEntity<ProductDTO> addProduct(@PathVariable Long categoryId,
                                                 @Valid @RequestBody ProductDTO product)
    {
        ProductDTO result = productService.addProduct(categoryId,product);
        return new ResponseEntity<>(result, HttpStatus.CREATED);

    }

    @GetMapping("/public/product")
    public ResponseEntity<ProductResponse> getAllProducts
            (@RequestParam(name="pageNumber" ,defaultValue= AppConstants.PAGE_NUMBER, required=false) Integer pageNumber,
             @RequestParam(name="pageSize",defaultValue = AppConstants.PAGE_SIZE,required=false)Integer pageSize,
             @RequestParam(name="sortBy",defaultValue = AppConstants.SORT_PRODUCT_BY,required=false) String sortBy,
             @RequestParam(name= "sortOrder",defaultValue = AppConstants.SORT_DIR, required=false) String sortOrder)

    {
        ProductResponse pr = productService.getAllProducts(pageNumber,pageSize,sortBy,sortOrder);
        return new ResponseEntity<>(pr,HttpStatus.OK);
    }

    @GetMapping("/public/categories/{categoryId}/products")
    public ResponseEntity<ProductResponse> getByCategoryId(@PathVariable Long categoryId,
                                                           @RequestParam(name="pageNumber" ,defaultValue= AppConstants.PAGE_NUMBER, required=false) Integer pageNumber,
                                                           @RequestParam(name="pageSize",defaultValue = AppConstants.PAGE_SIZE,required=false)Integer pageSize,
                                                           @RequestParam(name="sortBy",defaultValue = AppConstants.SORT_PRODUCT_BY,required=false) String sortBy,
                                                           @RequestParam(name= "sortOrder",defaultValue = AppConstants.SORT_DIR, required=false) String sortOrder)
    {
        ProductResponse pr = productService.getByCategoryId(categoryId,pageNumber,pageSize,sortBy,sortOrder);
        return new ResponseEntity<>(pr,HttpStatus.OK);
    }

    @GetMapping("public/products/keyword/{keyword}")
    public ResponseEntity<ProductResponse> getByKeyword(@PathVariable String keyword,
                                                        @RequestParam(name="pageNumber" ,defaultValue= AppConstants.PAGE_NUMBER, required=false) Integer pageNumber,
                                                        @RequestParam(name="pageSize",defaultValue = AppConstants.PAGE_SIZE,required=false)Integer pageSize,
                                                        @RequestParam(name="sortBy",defaultValue = AppConstants.SORT_PRODUCT_BY,required=false) String sortBy,
                                                        @RequestParam(name= "sortOrder",defaultValue = AppConstants.SORT_DIR, required=false) String sortOrder                                 )
    {
        ProductResponse productResponse = productService.getByKeyword(keyword,pageNumber,pageSize,sortBy,sortOrder);
        return new ResponseEntity<>(productResponse,HttpStatus.OK);
    }

    @PutMapping("/public/products/{productId}")
    public ResponseEntity<ProductDTO> updateTheProduct(@PathVariable Long productId,
                                                       @Valid @RequestBody ProductDTO product)
    {
        ProductDTO productDTO = productService.updateTheProduct(productId,product);
        return new ResponseEntity<>(productDTO,HttpStatus.ACCEPTED);
    }
    @DeleteMapping("/admin/product/{productId}")
    public ResponseEntity<ProductDTO> deleteById(@PathVariable Long productId)
    {
        ProductDTO pr = productService.deleteById(productId);
        return  new ResponseEntity<>(pr,HttpStatus.OK);
    }

    @PutMapping("/products/{productId}/image")
    public ResponseEntity<ProductDTO> updateImage(@PathVariable Long productId,
                                                  @RequestParam(name="image")MultipartFile image) throws IOException {
        ProductDTO productDTO = productService.updateImage(productId,image);
        return new ResponseEntity<>(productDTO,HttpStatus.OK);
    }
}
