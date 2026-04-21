package com.Ecommerce.pack.ECommerce.Service;

import com.Ecommerce.pack.ECommerce.ExceptionHandllingAlone.APIException;
import com.Ecommerce.pack.ECommerce.ExceptionHandllingAlone.ResourceNotFoundException;
import com.Ecommerce.pack.ECommerce.Model.Cart;
import com.Ecommerce.pack.ECommerce.Model.CartItem;
import com.Ecommerce.pack.ECommerce.Model.Product;
import com.Ecommerce.pack.ECommerce.Payload.CartDTO;
import com.Ecommerce.pack.ECommerce.Payload.CartItemDTO;
import com.Ecommerce.pack.ECommerce.Payload.ProductDTO;
import com.Ecommerce.pack.ECommerce.Repository.CartItemRepository;
import com.Ecommerce.pack.ECommerce.Repository.CartRepository;
import com.Ecommerce.pack.ECommerce.Repository.ProductRepository;
import com.Ecommerce.pack.ECommerce.Util.AuthUtil;
import jakarta.transaction.Transactional;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.Stream;

@Service
class CartServiceImple implements CartService
{

    @Autowired
    CartRepository cartRepository;

    @Autowired
    AuthUtil authUtil;

    @Autowired
    ProductRepository productRepository;

    @Autowired
    CartItemRepository cartItemRepository;

    @Autowired
    ModelMapper modelMapper;

    @Override
    public CartDTO addProductsInCart(Long productId, Integer quantity) {

            Cart cart  = createCart();

            Product product = productRepository.findById(productId)
                    .orElseThrow(() -> new ResourceNotFoundException("Product", "productId", productId));

            CartItem cartItem = cartItemRepository.findCartItemByProductIdAndCartId(cart.getCartId(), productId);

            if (cartItem != null) {
                throw new APIException("Product " + product.getProductName() + " already exists in the cart");
            }

            if (product.getQuantity() == 0) {
                throw new APIException(product.getProductName() + " is not available");
            }

            if (product.getQuantity() < quantity) {
                throw new APIException("Please, make an order of the " + product.getProductName()
                        + " less than or equal to the quantity " + product.getQuantity() + ".");
            }

            CartItem newCartItem = new CartItem();

            newCartItem.setProduct(product);
            newCartItem.setCart(cart);
            newCartItem.setQuantity(quantity);
            newCartItem.setDiscount(product.getDiscount());
            newCartItem.setProductPrice(product.getSpecialPrice());

            cartItemRepository.save(newCartItem);

            product.setQuantity(product.getQuantity());

            cart.setTotalPrice(cart.getTotalPrice() + (product.getSpecialPrice() * quantity));

            cartRepository.save(cart);

            CartDTO cartDTO = modelMapper.map(cart, CartDTO.class);

            List<CartItem> cartItems = cart.getCartItemList();

            Stream<ProductDTO> productStream = cartItems.stream().map(item -> {
                ProductDTO map = modelMapper.map(item.getProduct(), ProductDTO.class);
                map.setQuantity(item.getQuantity());
                return map;
            });

            cartDTO.setProducts(productStream.toList());

            return cartDTO;
        }

        @Override
        public List<CartDTO> getAllCarts()
        {
            List<Cart> carts = cartRepository.findAll();
            if(carts.isEmpty())
                throw  new APIException("cart is empty");

            List<CartDTO> cartDTOS = carts.stream().map(
                    cart ->
                    {
                        CartDTO cartDto = modelMapper.map(cart, CartDTO.class);
                        List<ProductDTO> productDTOS = cart.getCartItemList().stream()
                                .map(product -> modelMapper.map(product, ProductDTO.class))
                                .collect(Collectors.toList());

                        cartDto.setProducts(productDTOS);
                        return cartDto;

                    } ).collect(Collectors.toList());

            return cartDTOS;
        }

    @Override
    public CartDTO getOneUserCart(String emailId, Long cartId) {
        Cart cart = cartRepository.findByEmailIdAndCartId(emailId,cartId);
        CartDTO cartDTO = modelMapper.map(cart,CartDTO.class);
        cart.getCartItemList().forEach(cartItem -> cartItem.getProduct().setQuantity(cartItem.getQuantity()));
        List<ProductDTO> productDTO = cart.getCartItemList().stream()
                .map(cartItem->modelMapper.map(cartItem.getProduct(),ProductDTO.class))
                .collect(Collectors.toList());
        cartDTO.setProducts(productDTO);
        return cartDTO;
    }

    @Override
    @Transactional
    public CartDTO updateProductByQuantity(Long productId, Integer quantity) {
        String email = authUtil.loggedInEmail();
        Cart cart = cartRepository.findCartByEmail(email);
        CartItem cartItem = cartItemRepository.findCartItemByProductIdAndCartId(cart.getCartId(), productId);
        Product product = productRepository.findById(productId).orElseThrow(()->new ResourceNotFoundException("Product","ProductId",productId));
        if (cartItem == null) {
            throw new APIException("Product " + product.getProductName() + " is not available");
        }

        int newQuantity = cartItem.getQuantity() + quantity;
        if (newQuantity < 0) {
            throw new APIException("product quantity should not be negative");
        }

        if (newQuantity ==0 ) {
            deleteProductFromcart(cart.getCartId(), productId);
        }


        else {
            cartItem.setProductPrice(product.getSpecialPrice());
            cartItem.setQuantity(cartItem.getQuantity() + quantity);
            cartItem.setDiscount(product.getDiscount());
            cart.setTotalPrice(cart.getTotalPrice() + (cartItem.getProductPrice() * quantity));
            cartRepository.save(cart);

        }
        CartItem updatedCartItem = cartItemRepository.save(cartItem);

        CartDTO cartDTO = modelMapper.map(cart,CartDTO.class);
        List<CartItem> cartItems = cart.getCartItemList();
        List<ProductDTO> productDTOS = cartItems.stream().
                map(item->{
                    ProductDTO productDTO = modelMapper.map(item.getProduct(),ProductDTO.class);
                    productDTO.setQuantity(item.getQuantity());
                    return productDTO;

                }).collect(Collectors.toList());
        cartDTO.setProducts(productDTOS);
        return cartDTO;
    }

    @Transactional
    @Override
    public String deleteProductFromcart(Long cartId, Long productId) {
        Cart cart = cartRepository.findById(cartId)
                .orElseThrow(()-> new ResourceNotFoundException("Cart","cart Id",cartId));

        CartItem cartItem = cartItemRepository.findCartItemByProductIdAndCartId(productId,cartId);
        if(cartItem==null)
        {
            throw new APIException("cartItem is empty");
        }

        cart.setTotalPrice(cart.getTotalPrice()-(cartItem.getQuantity()*cartItem.getProductPrice()));
        cartItemRepository.deleteCartItemByProductAndCartId(cartId,productId);

        return "Product "+cartItem.getProduct().getProductName()+" deleted successfully!!";
    }

    @Override
    public void updateProductInCarts(Long cartId, Long productId) {
        Cart cart = cartRepository.findById(cartId)
                .orElseThrow(() -> new ResourceNotFoundException("Cart", "cartId", cartId));

        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new ResourceNotFoundException("Product", "productId", productId));

        CartItem cartItem = cartItemRepository.findCartItemByProductIdAndCartId(cartId, productId);

        if (cartItem == null) {
            throw new APIException("Product " + product.getProductName() + " not available in the cart!!!");
        }

        double cartPrice = cart.getTotalPrice()
                - (cartItem.getProductPrice() * cartItem.getQuantity());

        cartItem.setProductPrice(product.getSpecialPrice());

        cart.setTotalPrice(cartPrice
                + (cartItem.getProductPrice() * cartItem.getQuantity()));

        cartItem = cartItemRepository.save(cartItem);
    }


    private Cart createCart() {
            Cart userCart  = cartRepository.findCartByEmail(authUtil.loggedInEmail());
            if(userCart != null){
                return userCart;
            }

            Cart cart = new Cart();
            cart.setTotalPrice(0.00);
            cart.setUser(authUtil.loggedInUser());
            Cart newCart =  cartRepository.save(cart);

            return newCart;
        }
    }