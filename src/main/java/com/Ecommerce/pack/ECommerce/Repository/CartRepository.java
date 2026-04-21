package com.Ecommerce.pack.ECommerce.Repository;


import com.Ecommerce.pack.ECommerce.Model.Cart;
import com.Ecommerce.pack.ECommerce.Payload.CartDTO;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface CartRepository extends JpaRepository<Cart,Long> {


    @Query("SELECT c FROM Cart c WHERE c.user.email = ?1")
    Cart findCartByEmail(String email);

    @Query("SELECT c FROM Cart c WHERE c.user.email = ?1 and c.cartId = ?2" )
    Cart findByEmailIdAndCartId(String emailId, Long cartId);

    @Query("SELECT DISTINCT c FROM Cart c JOIN c.cartItemList ci WHERE ci.product.productId = ?1")
    List<Cart> findCartsByProductId(Long productId);
}
