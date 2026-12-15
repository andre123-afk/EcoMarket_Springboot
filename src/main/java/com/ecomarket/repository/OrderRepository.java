package com.ecomarket.repository;

import com.ecomarket.entity.CustomerOrder;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface OrderRepository extends JpaRepository<CustomerOrder, Long> {

    // Pedidos más recientes primero.
    List<CustomerOrder> findAllByOrderByIdDesc();

    // Filtro del panel admin por estado.
    List<CustomerOrder> findByStatusOrderByIdDesc(String status);

    // Pedidos de un cliente: se relacionan por el correo usado al comprar.
    List<CustomerOrder> findByCustomerEmailIgnoreCaseOrderByIdDesc(String customerEmail);

    long countByCustomerEmailIgnoreCase(String customerEmail);

    boolean existsByCustomerEmailIgnoreCase(String customerEmail);
}
