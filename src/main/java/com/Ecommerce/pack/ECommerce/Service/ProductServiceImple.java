package com.Ecommerce.pack.ECommerce.Service;

import com.Ecommerce.pack.ECommerce.ExceptionHandllingAlone.APIException;
import com.Ecommerce.pack.ECommerce.ExceptionHandllingAlone.ResourceNotFoundException;
import com.Ecommerce.pack.ECommerce.Model.Cart;
import com.Ecommerce.pack.ECommerce.Model.Category;
import com.Ecommerce.pack.ECommerce.Model.Product;
import com.Ecommerce.pack.ECommerce.Payload.ProductDTO;
import com.Ecommerce.pack.ECommerce.Payload.ProductResponse;
import com.Ecommerce.pack.ECommerce.Repository.CartRepository;
import com.Ecommerce.pack.ECommerce.Repository.CategoryRepo;
import com.Ecommerce.pack.ECommerce.Repository.ProductRepository;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class ProductServiceImple  implements ProductService {
    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private CategoryRepo categoryRepo;

    @Autowired
    private ModelMapper modelMapper;

    @Autowired
    private FileService fileService;

    @Autowired
    CartService cartService;

    @Autowired
    CartRepository cartRepository;

    @Value("${project.image}")
    private String path;
    @Override
    public ProductDTO addProduct(Long categoryId, ProductDTO productDTO)
    {
        Category category = categoryRepo.findById(categoryId).
                orElseThrow(()-> new ResourceNotFoundException("Category","CategoryId",categoryId));

        boolean productNotFound = true;
        List<Product> products = category.getProducts();
        for(Product p:products)
        {
            if(p.getProductName()==productDTO.getProductName())
            {
                productNotFound = false;
                break;
            }
        }

        if(productNotFound)
        {   Product product = modelMapper.map(productDTO,Product.class);
            product.setImage("pen.png");
            product.setCategory(category);
            double pr = product.getPrice()- (product.getPrice()*product.getDiscount()*0.01);
            product.setSpecialPrice(pr);
            Product result = productRepository.save(product);
            return modelMapper.map(result, ProductDTO.class);
        }
        else
            throw new APIException("Product is already exist");

    }
    @Override
    public ProductResponse getAllProducts(Integer pageNumber, Integer pageSize, String sortBy, String sortOrder)
    {
        Sort sortByOrder = sortOrder.equalsIgnoreCase("asc")?
                Sort.by(sortBy).ascending():Sort.by(sortBy).descending();
        Pageable pageDetails = PageRequest.of(pageNumber,pageSize,sortByOrder);
        Page<Product> productsPage = productRepository.findAll(pageDetails);
        List<Product> products1 = productsPage.getContent();
        List<ProductDTO> productDTO= productsPage.stream()
                .map(product -> modelMapper.map(product, ProductDTO.class))
                .collect(Collectors.toList());
        ProductResponse productResponse = new ProductResponse();
        productResponse.setContent(productDTO);
        productResponse.setPageNumber(productsPage.getNumber());
        productResponse.setPageSize(productsPage.getSize());
        productResponse.setTotalPages(productsPage.getTotalPages());
        productResponse.setTotalElements(productsPage.getTotalElements());
        productResponse.setIsLastPage(productsPage.isLast());
        return productResponse;

    }

    @Override
    public ProductResponse getByCategoryId(Long categoryId, Integer pageNumber, Integer pageSize, String sortBy, String sortOrder) {
        Category category = categoryRepo.findById(categoryId)
                .orElseThrow(()-> new ResourceNotFoundException("Category","CategoryId",categoryId));

        Sort sorting = sortOrder.equalsIgnoreCase(("asc"))?
                Sort.by(sortBy).ascending():Sort.by(sortBy).descending();

        Pageable pagedetails = PageRequest.of(pageNumber,pageSize,sorting);
        Page<Product> productsPage = productRepository.findByCategoryOrderByPriceAsc(category,pagedetails);

        List<ProductDTO> productDTO = productsPage.stream()
                .map(product -> modelMapper.map(product, ProductDTO.class))
                .collect(Collectors.toList());
        ProductResponse productResponse = new ProductResponse();
        productResponse.setContent(productDTO);
        productResponse.setPageNumber(productsPage.getNumber());
        productResponse.setPageSize(productsPage.getSize());
        productResponse.setTotalPages(productsPage.getTotalPages());
        productResponse.setTotalElements(productsPage.getTotalElements());
        productResponse.setIsLastPage(productsPage.isLast());
        return productResponse;

    }

    @Override
    public ProductResponse getByKeyword(String keyword, Integer pageNumber, Integer pageSize, String sortBy, String sortOrder) {
        Sort sorting = sortOrder.equalsIgnoreCase(("asc"))?
                Sort.by(sortBy).ascending():Sort.by(sortBy).descending();

        Pageable pagedetails = PageRequest.of(pageNumber,pageSize,sorting);
        Page<Product> productsPage = productRepository.findByProductNameLikeIgnoreCase('%'+keyword+'%',pagedetails);
        List<Product> products = productsPage.getContent();
        if(products.isEmpty())
            throw new APIException("Products are not available Now!");

        List<ProductDTO> productDTO = products.stream()
                .map(product -> modelMapper.map(product, ProductDTO.class))
                .collect(Collectors.toList());
        ProductResponse productResponse = new ProductResponse();
        productResponse.setContent(productDTO);
        productResponse.setPageNumber(productsPage.getNumber());
        productResponse.setPageSize(productsPage.getSize());
        productResponse.setTotalPages(productsPage.getTotalPages());
        productResponse.setTotalElements(productsPage.getTotalElements());
        productResponse.setIsLastPage(productsPage.isLast());

        return productResponse;
    }

    @Override
    public ProductDTO updateTheProduct(Long productId, ProductDTO productDTO) {
        Product product = productRepository.findById(productId)
                .orElseThrow(()->new ResourceNotFoundException("Product","productId",productId));

        product.setProductName(productDTO.getProductName());
        product.setDescription(productDTO.getDescription());
        product.setPrice(productDTO.getPrice());
        product.setQuantity(productDTO.getQuantity());
        product.setDiscount(productDTO.getDiscount());
        Product p = productRepository.save(product);

        List<Cart> carts = cartRepository.findCartsByProductId(productId);
        carts.forEach(cart -> cartService.updateProductInCarts(cart.getCartId(), productId));
        return modelMapper.map(p,ProductDTO.class);
    }


    @Override
    public ProductDTO deleteById(Long productId) {
        Product product = productRepository.findById(productId)
                .orElseThrow(()->new ResourceNotFoundException("Product","productId",productId));

        productRepository.delete(product);

        List<Cart> carts = cartRepository.findCartsByProductId(productId);
        carts.forEach(cart -> cartService.deleteProductFromcart(cart.getCartId(), productId));

        return modelMapper.map(product,ProductDTO.class);

    }

    @Override
    public ProductDTO updateImage(Long productId, MultipartFile image) throws IOException {
        Product product = productRepository.findById(productId)
                .orElseThrow(()->new ResourceNotFoundException("Product","productId",productId));


        String filename = fileService.uploadImage(path,image);
        product.setImage(filename);
        Product p = productRepository.save(product);
        return modelMapper.map(p,ProductDTO.class);

    }


}
