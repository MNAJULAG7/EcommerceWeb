package com.Ecommerce.pack.ECommerce.Model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.time.LocalDate;
import java.util.*;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Table(name = "orders")
@Entity
public class Order {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long orderId;

    @Email
    @NotBlank
    @Column(nullable = false)
    private String email;


    @JsonIgnore
    @OneToMany(mappedBy = "order",cascade = {CascadeType.PERSIST,CascadeType.MERGE})
    List<OrderItem> orderItem = new ArrayList<>();


    @OneToOne
    @JoinColumn(name = "payment_id")
    private Payment payment;


    private LocalDate date;
    private double totalAmount;
    private String orderStatus;


    @ManyToOne
    @JoinColumn(name = "address_id")
    private Address address;
}
