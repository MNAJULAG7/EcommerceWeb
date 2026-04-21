package com.Ecommerce.pack.ECommerce.Service;

import com.Ecommerce.pack.ECommerce.Payload.CartDTO;

import java.util.List;


public interface CartService {

    CartDTO addProductsInCart(Long productId, Integer quantity);

    List<CartDTO> getAllCarts();

    CartDTO getOneUserCart(String emailId, Long cartId);

    CartDTO updateProductByQuantity(Long productId, Integer quantity);

    String deleteProductFromcart(Long cartId, Long productId);

    void updateProductInCarts(Long cartId, Long productId);
}
