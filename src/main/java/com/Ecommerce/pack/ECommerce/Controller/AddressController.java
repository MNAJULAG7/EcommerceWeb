package com.Ecommerce.pack.ECommerce.Controller;

import com.Ecommerce.pack.ECommerce.Payload.AddressDTO;
import com.Ecommerce.pack.ECommerce.Service.AddressService;
import lombok.AllArgsConstructor;
import org.apache.coyote.Response;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api")
public class AddressController {

    @Autowired
    AddressService addressService;

    @PostMapping("/addresses")
    public ResponseEntity<AddressDTO> createAddress(@RequestBody AddressDTO addressDTO)
    {
        AddressDTO addressDTO1 = addressService.createAddress(addressDTO);
        return  ResponseEntity.ok().body(addressDTO1);
    }

    @GetMapping("/addresses")
    public ResponseEntity<List<AddressDTO>> getAllAddress()
    {
        return ResponseEntity.ok().body(addressService.getAllAddress());

    }

    @GetMapping("/addresses/{addressId}")
    public ResponseEntity<AddressDTO> getAddressById(@PathVariable Long addressId)
    {
        return new ResponseEntity<>(addressService.getAddressById(addressId), HttpStatus.CREATED);
    }

    @GetMapping("/users/addresses")
    public ResponseEntity<List<AddressDTO>> getUserAllAddress()
    {
        return ResponseEntity.ok().body(addressService.getUserAllAddress());
    }

    @PutMapping("/addresses/{addressId}")
    public ResponseEntity<AddressDTO> updateAddress(@PathVariable Long addressId,@RequestBody AddressDTO addressDTO)
    {
        return ResponseEntity.ok().body(addressService.updateAddress(addressId,addressDTO));
    }

    @DeleteMapping("/addresses/{addressId}")
    public ResponseEntity<String> deleteAddress(@PathVariable Long addressId)
    {
        return ResponseEntity.ok().body(addressService.deleteAddress(addressId));
    }

}
