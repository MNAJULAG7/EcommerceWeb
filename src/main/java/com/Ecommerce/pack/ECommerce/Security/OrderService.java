package com.Ecommerce.pack.ECommerce.Security;


import com.Ecommerce.pack.ECommerce.Payload.OrderDTO;
import com.Ecommerce.pack.ECommerce.Payload.OrderRequestDTO;
import jakarta.transaction.Transactional;

public interface OrderService {
    @Transactional
    OrderDTO orderProducts(String paymentMethod, OrderRequestDTO orderRequestDTO);
}
