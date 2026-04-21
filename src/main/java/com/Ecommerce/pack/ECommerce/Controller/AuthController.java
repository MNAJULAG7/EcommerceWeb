package com.Ecommerce.pack.ECommerce.Controller;

import com.Ecommerce.pack.ECommerce.Model.AppRole;
import com.Ecommerce.pack.ECommerce.Model.Role;
import com.Ecommerce.pack.ECommerce.Model.User;
import com.Ecommerce.pack.ECommerce.Repository.RoleRepository;
import com.Ecommerce.pack.ECommerce.Repository.UserRepository;
import com.Ecommerce.pack.ECommerce.Security.LoginRequest.SignUpRequest;
import com.Ecommerce.pack.ECommerce.Security.LoginResponse.MessageResponse;
import com.Ecommerce.pack.ECommerce.Security.jwt.JwtUtils;
import com.Ecommerce.pack.ECommerce.Security.LoginRequest.LoginRequest;
import com.Ecommerce.pack.ECommerce.Security.LoginResponse.UserInfoResponse;
import com.Ecommerce.pack.ECommerce.Security.service.UserDetailsImple;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseCookie;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.util.*;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    @Autowired
    private AuthenticationManager authenticationManager;

    @Autowired
    private JwtUtils jwtUtils;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder encoder;

    @Autowired
    private RoleRepository roleRepository;

    @PostMapping("/signin")
    public ResponseEntity<?> login(@RequestBody LoginRequest loginRequest)
    {
        Authentication authentication;
        try
        {
            authentication = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(
                            loginRequest.getUsername(),loginRequest.getPassword()
                    )
            );
        }
        catch (AuthenticationException e)
        {
            Map<String,Object> m = new HashMap<>();
            m.put("message","Bad Credentials");
            m.put("status", false);
            return new ResponseEntity<Object>(m, HttpStatus.NOT_FOUND);

        }
        SecurityContextHolder.getContext().setAuthentication(authentication);
        UserDetailsImple userDetails = (UserDetailsImple) authentication.getPrincipal();
        ResponseCookie jwtCookie = jwtUtils.generateJwtCookie(userDetails);
        List<String> roles = userDetails.getAuthorities().stream()
                .map(item -> item.getAuthority())
                .collect(Collectors.toList());
        UserInfoResponse loginResponse = new UserInfoResponse(userDetails.getUserId(),userDetails.getUsername(),roles);
        return ResponseEntity.ok().header(HttpHeaders.SET_COOKIE,
                jwtCookie.toString())
                .body(loginResponse);

    }

    @PostMapping("/signup")
    public ResponseEntity<?> registerUser(@Valid @RequestBody SignUpRequest request)
    {
        if(userRepository.existsByUserName(request.getUsername()))
        {
            return ResponseEntity.badRequest().body(new MessageResponse("error: username is already taken!"));
        }
        if(userRepository.existsByEmail(request.getEmail()))
        {
            return ResponseEntity.badRequest().body(new MessageResponse("error: email is already taken!"));
        }

        User user = new User(request.getUsername(),request.getEmail(),encoder.encode(request.getPassword()));
        Set<String> role = request.getRoles();
        Set<Role> roles = new HashSet<>();
        if(role==null)
        {
            Role userRole = roleRepository.findByRoleName(AppRole.ROLE_USER)
                    .orElseThrow(()->new RuntimeException("Error: role is not found"));
            roles.add(userRole);

            /*
            Why use findByRoleName, instead of directly assigning ROLE enum
            becasue user entity stores set<Role> which means Role entity
            not only alone use ROLE enum
            * */
        }
        else {
            role.forEach(r -> {
                switch (r) {
                    case "admin":
                        Role adminRole = roleRepository.findByRoleName(AppRole.ROLE_ADMIN)
                                .orElseThrow(() -> new RuntimeException("Error: role is not found"));
                        roles.add(adminRole);
                        break;
                    case "seller":
                        Role sellerRole = roleRepository.findByRoleName(AppRole.ROLE_SELLER)
                                .orElseThrow(() -> new RuntimeException("Error: role is not found"));
                        roles.add(sellerRole);
                        break;
                    default:
                        Role userRole = roleRepository.findByRoleName(AppRole.ROLE_USER)
                                .orElseThrow(() -> new RuntimeException("Error: role is not found"));
                        roles.add(userRole);
                }


            });

        }
        user.setRoles(roles);
        userRepository.save(user);
        return ResponseEntity.ok().body(new MessageResponse("User registerd succesfully"));


    }

    @GetMapping("/username")
    public String getCurrentUsername(Authentication authentication)
    {
        if(authentication!=null)
            return authentication.getName();
        return "null";
    }

    @GetMapping("/user")
    public ResponseEntity<?> getCurrentUserDetails(Authentication authentication)
    {
        UserDetailsImple userDetails = (UserDetailsImple)authentication.getPrincipal();
        if(userDetails==null)
            return ResponseEntity.badRequest().body("No cuurent user");
        List<String> roles = userDetails.getAuthorities().stream()
                .map(item -> item.getAuthority())
                .collect(Collectors.toList());
        UserInfoResponse loginResponse = new UserInfoResponse(userDetails.getUserId(),userDetails.getUsername(),roles);
        return ResponseEntity.ok().body(loginResponse);

    }

    @PostMapping("/signout")
    public ResponseEntity<?> userSignedOut()
    {
        ResponseCookie cookie = jwtUtils.getCleanCookie();
        return ResponseEntity.ok().header(HttpHeaders.SET_COOKIE,
                        cookie.toString())
                .body(new MessageResponse("you have been signed out"));
    }
}

