package com.ecomarket.repository;

import com.ecomarket.entity.CustomerOrder;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface OrderRepository extends JpaRepository<CustomerOrder, Long> {

    // Pedidos más recientes primero.
    List<CustomerOrder> findAllByOrderByIdDesc();

    // Filtro del panel admin por estado.
    List<CustomerOrder> findByStatusOrderByIdDesc(String status);
}
