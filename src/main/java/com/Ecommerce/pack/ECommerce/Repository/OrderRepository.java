package com.Ecommerce.pack.ECommerce.Repository;

import com.Ecommerce.pack.ECommerce.Model.Order;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface OrderRepository extends JpaRepository<Order,Long> {
}
