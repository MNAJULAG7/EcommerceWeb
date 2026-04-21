package com.Ecommerce.pack.ECommerce.Controller;


import com.Ecommerce.pack.ECommerce.Payload.OrderDTO;
import com.Ecommerce.pack.ECommerce.Payload.OrderRequestDTO;
import com.Ecommerce.pack.ECommerce.Security.OrderService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api")
public class OrderController {

    @Autowired
    OrderService orderService;

    @PostMapping("/order/users/payments/{paymentMethod}")
    public ResponseEntity<OrderDTO> orderProducts(@PathVariable String paymentMethod, @RequestBody OrderRequestDTO orderRequestDTO)
    {
                       OrderDTO orderDTO =  orderService.orderProducts(paymentMethod,orderRequestDTO);
                       return ResponseEntity.ok().body(orderDTO);
    }
}
