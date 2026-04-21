package com.Ecommerce.pack.ECommerce.Repository;

import com.Ecommerce.pack.ECommerce.Model.Payment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface PaymentRepository extends JpaRepository<Payment,Long>
{
}
