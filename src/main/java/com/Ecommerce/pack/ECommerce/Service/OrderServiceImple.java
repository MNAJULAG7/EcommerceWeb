package com.Ecommerce.pack.ECommerce.Service;

import com.Ecommerce.pack.ECommerce.ExceptionHandllingAlone.APIException;
import com.Ecommerce.pack.ECommerce.ExceptionHandllingAlone.ResourceNotFoundException;
import com.Ecommerce.pack.ECommerce.Model.*;
import com.Ecommerce.pack.ECommerce.Payload.OrderDTO;
import com.Ecommerce.pack.ECommerce.Payload.OrderItemDTO;
import com.Ecommerce.pack.ECommerce.Payload.OrderRequestDTO;
import com.Ecommerce.pack.ECommerce.Repository.*;
import com.Ecommerce.pack.ECommerce.Security.OrderService;
import com.Ecommerce.pack.ECommerce.Util.AuthUtil;
import jakarta.transaction.Transactional;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.security.auth.RefreshFailedException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class OrderServiceImple implements OrderService {

    @Autowired
    AuthUtil authUtil;

    @Autowired
    CartRepository cartRepository;

    @Autowired
    AddressRepository addressRepository;

    @Autowired
    PaymentRepository paymentRepository;

    @Autowired
    OrderRepository orderRepository;

    @Autowired
    OrderItemRepository orderItemRepository;

    @Autowired
    ProductRepository productRepository;

    @Autowired
    CartItemRepository cartItemRepository;

    @Autowired
    CartService cartService;

    @Autowired
    ModelMapper modelMapper;

    @Override
    @Transactional
    public OrderDTO orderProducts(String paymentMethod, OrderRequestDTO orderRequestDTO) {

        String email = authUtil.loggedInEmail();
        String pgName= orderRequestDTO.getPgName();
        String pgStatus= orderRequestDTO.getPgStatus();
        String pgPaymentId= orderRequestDTO.getPgPaymentId();
        String pgResponseMessage = orderRequestDTO.getPgResponseMessage();
        Long addressId = orderRequestDTO.getAddressId();

        // get cart of the user
        Cart cart = cartRepository.findCartByEmail(email);
        if(cart == null)
        {
            throw new ResourceNotFoundException("Cart","email",email);
        }

        Address address = addressRepository.findById(addressId).orElseThrow(()->new ResourceNotFoundException("Address","addressId",addressId));


//       create order and payment
        Order order = new Order();
        order.setAddress(address);
        order.setDate(LocalDate.now());
        order.setEmail(email);
        order.setTotalAmount(cart.getTotalPrice());
        order.setOrderStatus("Order accepted !");

        Payment payment = new Payment(paymentMethod,pgPaymentId,pgStatus,pgResponseMessage,pgName);
        payment.setOrder(order);
        payment = paymentRepository.save(payment);
        order.setPayment(payment);
        Order savedOrder = orderRepository.save(order);

//        Get items from cart into the order item
        List<CartItem> cartItems = cart.getCartItemList();
        if(cartItems.isEmpty())
            throw new APIException("cartItems are empty");

        List<OrderItem> orderItemList = new ArrayList<>();
        for(CartItem cartItem: cartItems)
        {
            OrderItem or = new OrderItem();
            or.setProduct(cartItem.getProduct());
            or.setOrderedProductPrice(cartItem.getProductPrice());
            or.setQuantity(cartItem.getQuantity());
            or.setDiscount(cartItem.getDiscount());
            or.setOrder(savedOrder);
            orderItemList.add(or);

        }
        List<OrderItem> orderItems = orderItemRepository.saveAll(orderItemList);

        for(CartItem cartItem:cartItems)
        {
            int quantity = cartItem.getQuantity();
            Product product = cartItem.getProduct();
            product.setQuantity(product.getQuantity()-quantity );
            product = productRepository.save(product);

            cartService.deleteProductFromcart(cart.getCartId(),product.getProductId());
        }


        OrderDTO orderDTO = modelMapper.map(savedOrder,OrderDTO.class);
//        List<OrderItemDTO> orderItemDTOS = orderItems.stream()
//                .map(item -> modelMapper.map(item,OrderItemDTO.class))
//                .collect(Collectors.toList());
//        orderDTO.setOrderItem(orderItemDTOS);
        orderItems.forEach(item -> orderDTO.getOrderItem().add(modelMapper.map(item, OrderItemDTO.class)));
        orderDTO.setAddressId(addressId);

        return orderDTO;
    }
}
