package com.Ecommerce.pack.ECommerce.Model;


import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.ArrayList;
import java.util.List;


@Entity
@Table(name="addresses")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Address {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long addressId;

    @NotBlank
    @Size(min=6 ,message="street must be of length at least 6")
    private String street;

    @NotBlank
    @Size(min=6 ,message="street must be of length at least 6")
    private String buildingName;


    @NotBlank
    @Size(min=5 ,message="city must be of length at least 5")
    private String city;


    @NotBlank
    @Size(min=2 ,message="street must be of length at least 2")
    private String state;


    @NotBlank
    @Size(min=2 ,message="street must be of length at least 2")
    private String country;


    @NotBlank
    @Size(min=6 ,message="street must be of length at least 6")
    private String pincode;


    @ManyToOne
    @JoinColumn(name = "user_id")
    private User user;

    public Address(String street, String buildingName,String city, String state, String country, String pincode) {

        this.street = street;
        this.buildingName =buildingName;
        this.city = city;
        this.state = state;
        this.country = country;
        this.pincode = pincode;

    }
}

