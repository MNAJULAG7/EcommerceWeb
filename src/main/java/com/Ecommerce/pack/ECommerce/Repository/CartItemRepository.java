package com.Ecommerce.pack.ECommerce.Repository;

import com.Ecommerce.pack.ECommerce.Model.CartItem;
import com.Ecommerce.pack.ECommerce.Model.Product;
import jakarta.transaction.Transactional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

@Repository
public interface CartItemRepository extends JpaRepository<CartItem,Long> {
    @Query("SELECT ci FROM CartItem ci where ci.product.id=?1 and ci.cart.id =?2")
    CartItem findCartItemByProductIdAndCartId(Long productId, Long cartId);

    @Modifying
    @Transactional
    @Query("delete from CartItem ci where ci.product.productId=?2 and ci.cart.cartId =?1")
    void deleteCartItemByProductAndCartId(Long cartId, Long productId);
}
