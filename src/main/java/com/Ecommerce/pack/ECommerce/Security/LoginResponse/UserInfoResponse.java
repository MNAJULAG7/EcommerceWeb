package com.Ecommerce.pack.ECommerce.Security.LoginResponse;

import lombok.Data;


import java.util.List;

@Data
public class UserInfoResponse
{

    Long id;
    String username;
    List<String> roles;
//    String jwtToken;

    public UserInfoResponse(Long id, String username, List<String> roles) {
        this.id  = id;
        this.username = username;
        this.roles = roles;
    }

}
