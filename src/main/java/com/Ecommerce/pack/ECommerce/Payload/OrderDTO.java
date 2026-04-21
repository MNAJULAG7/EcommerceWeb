package com.Ecommerce.pack.ECommerce.Payload;

import com.Ecommerce.pack.ECommerce.Model.Address;
import com.Ecommerce.pack.ECommerce.Model.OrderItem;
import com.Ecommerce.pack.ECommerce.Model.Payment;
import jakarta.persistence.*;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class OrderDTO {

    private Long orderId;
    private String email;
    private List<OrderItemDTO> orderItem;
    private Payment payment;
    private LocalDate date;
    private Double totalAmount;
    private String orderStatus;
    private Long addressId;
}
