package com.Ecommerce.pack.ECommerce.Repository;

import com.Ecommerce.pack.ECommerce.Model.User;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;


@Repository
public interface UserRepository extends JpaRepository<User,Long> {
    public Optional<User> findByUserName(String username);
    
    boolean existsByUserName(@NotBlank @Size(min = 3, max=20) String userName);

    boolean existsByEmail(@NotBlank @Size(min = 7, max=20) String email);


}
