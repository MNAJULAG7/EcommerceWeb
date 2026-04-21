package com.Ecommerce.pack.ECommerce.Controller;

import com.Ecommerce.pack.ECommerce.ExceptionHandllingAlone.ResourceNotFoundException;
import com.Ecommerce.pack.ECommerce.Model.Cart;
import com.Ecommerce.pack.ECommerce.Payload.CartDTO;
import com.Ecommerce.pack.ECommerce.Payload.CartItemDTO;
import com.Ecommerce.pack.ECommerce.Repository.CartRepository;
import com.Ecommerce.pack.ECommerce.Service.CartService;
import com.Ecommerce.pack.ECommerce.Util.AuthUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api")
public class CartController {

    @Autowired
    CartService cartService;

    @Autowired
    CartRepository cartRepository;

    @Autowired
    AuthUtil authUtil;

    @PostMapping("/carts/products/{productId}/quantity/{quantity}")
    public ResponseEntity<CartDTO> addProductsInCart(@PathVariable Long productId,
                                                     @PathVariable Integer quantity)
    {
        CartDTO cartDTO = cartService.addProductsInCart(productId,quantity);
        return new ResponseEntity<CartDTO>(cartDTO,HttpStatus.CREATED);
    }

    @GetMapping("/carts")
    public ResponseEntity<List<CartDTO>> getAllCarts()
    {
        List<CartDTO> c = cartService.getAllCarts();
        return ResponseEntity.ok().body(c);
    }

    @GetMapping("carts/users/cart")
    public ResponseEntity<CartDTO> getOneUserCart()
    {
        String emailId = authUtil.loggedInEmail();

        Cart c = cartRepository.findCartByEmail(emailId);
        if(c==null)
        throw new ResourceNotFoundException("Cart","Email",emailId);
        Long cartId = c.getCartId();
        CartDTO cartDTO = cartService.getOneUserCart(emailId,cartId);
        return ResponseEntity.ok().body(cartDTO);
    }

    @PutMapping("/cart/products/{productId}/quantity/{operation}")
    public ResponseEntity<CartDTO> updateProductByQuantity(@PathVariable("productId") Long productId, @PathVariable("operation") String operation)
    {
        CartDTO cartDTO = cartService.updateProductByQuantity(productId,operation.equalsIgnoreCase("delete")? -1:1);
        return new ResponseEntity<>(cartDTO,HttpStatus.OK);
    }

    @DeleteMapping("/cart/{cartId}/products/{productId}")
    public ResponseEntity<String> deleteProductFromCart(@PathVariable("cartId") Long cartId,
                                                        @PathVariable("productId") Long productId)
    {
        String status = cartService.deleteProductFromcart(cartId,productId);
        return new ResponseEntity<>(status,HttpStatus.OK);
    }
}
