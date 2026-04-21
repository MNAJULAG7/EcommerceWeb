package com.Ecommerce.pack.ECommerce.Service;

import com.Ecommerce.pack.ECommerce.ExceptionHandllingAlone.APIException;
import com.Ecommerce.pack.ECommerce.ExceptionHandllingAlone.ResourceNotFoundException;
import com.Ecommerce.pack.ECommerce.Model.Address;
import com.Ecommerce.pack.ECommerce.Model.User;
import com.Ecommerce.pack.ECommerce.Payload.AddressDTO;
import com.Ecommerce.pack.ECommerce.Repository.AddressRepository;
import com.Ecommerce.pack.ECommerce.Repository.UserRepository;
import com.Ecommerce.pack.ECommerce.Util.AuthUtil;
import jakarta.transaction.Transactional;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class AddressServiceImple implements AddressService
{
    @Autowired
    AuthUtil authUtil;

    @Autowired
    AddressRepository addressRepository;

    @Autowired
    ModelMapper modelMapper;

    @Autowired
    UserRepository userRepository;


    @Override
    public AddressDTO createAddress(AddressDTO addressDTO) {
        User user = authUtil.loggedInUser();
        List<Address> addresses = user.getAddresses();
        Address ad = modelMapper.map(addressDTO,Address.class);
        addresses.add(ad);
        user.setAddresses(addresses);
//        userRepository.save(user);
        ad.setUser(user); // add user details address

        return modelMapper.map(addressRepository.save(ad),AddressDTO.class);
    }

    @Override
    public List<AddressDTO> getAllAddress() {
        List<Address> addresses = addressRepository.findAll();
        List<AddressDTO> addressDTOS= addresses.stream()
                .map(address -> modelMapper.map(address,AddressDTO.class))
                .collect(Collectors.toList());
        return addressDTOS;
    }

    @Override
    public AddressDTO getAddressById(Long addressId) {
        Address address = addressRepository.findById(addressId).
                orElseThrow(()-> new ResourceNotFoundException("Address","addressId",addressId));
        return modelMapper.map(address,AddressDTO.class);
    }

    @Override
    public List<AddressDTO> getUserAllAddress() {
        User user = authUtil.loggedInUser();
        List<Address> addresses =user.getAddresses();
        List<AddressDTO> addressDTOS= addresses.stream()
                .map(address -> modelMapper.map(address,AddressDTO.class))
                .collect(Collectors.toList());
        return addressDTOS;
    }

    @Override
    public AddressDTO updateAddress(Long addressId, AddressDTO addressDTO) {
        Address address = addressRepository.findById(addressId)
                .orElseThrow(()-> new ResourceNotFoundException("Address","addressId",addressId));

        address.setStreet(addressDTO.getStreet());
        address.setBuildingName(addressDTO.getBuildingName());
        address.setCity(addressDTO.getCity());
        address.setState(addressDTO.getState());
        address.setCountry(addressDTO.getCountry());
        address.setPincode(addressDTO.getPincode());

        Address updatedAddress = addressRepository.save(address);

        User user = updatedAddress.getUser();
        user.getAddresses().removeIf(ad -> ad.getAddressId().equals(updatedAddress.getAddressId()));
        user.getAddresses().add(updatedAddress);


        return modelMapper.map(updatedAddress,AddressDTO.class);


    }

    @Override
    @Transactional
    public String deleteAddress(Long addressId) {
        Address address = addressRepository.findById(addressId)
                .orElseThrow(()->new ResourceNotFoundException("Address","addressId",addressId));

        User user = address.getUser();
        user.getAddresses().removeIf(ad -> ad.getAddressId().equals(address.getAddressId()));
        userRepository.save(user);

        addressRepository.delete(address);
        return "Address deleted successfully with id "+addressId;

    }


}
