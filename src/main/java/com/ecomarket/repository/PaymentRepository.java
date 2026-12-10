package com.ecomarket.repository;

import com.ecomarket.entity.Payment;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface PaymentRepository extends JpaRepository<Payment, Long> {

    // Un pedido tiene como máximo un pago.
    Optional<Payment> findByOrder_Id(Long orderId);
}
