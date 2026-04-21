package com.Ecommerce.pack.ECommerce.Service;

import com.Ecommerce.pack.ECommerce.Payload.ProductDTO;
import com.Ecommerce.pack.ECommerce.Payload.ProductResponse;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;

public interface ProductService {
//     ProductResponse getAllProducts() ;

    ProductDTO addProduct(Long categoryId, ProductDTO product);

    ProductResponse getByCategoryId(Long categoryId, Integer pageNumber, Integer pageSize, String sortBy, String sortOrder);

    ProductResponse getByKeyword(String keyword, Integer pageNumber, Integer pageSize, String sortBy, String sortOrder);

    ProductDTO deleteById(Long productId);

    ProductDTO updateTheProduct(Long productId, ProductDTO product);

    ProductDTO updateImage(Long productId, MultipartFile image) throws IOException;

    ProductResponse getAllProducts(Integer pageNumber, Integer pageSize, String sortBy, String sortOrder);
}
