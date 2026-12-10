package com.ecomarket.repository;

import com.ecomarket.entity.OrderItem;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface OrderItemRepository extends JpaRepository<OrderItem, Long> {

    // Líneas de un pedido (la relación se navega desde OrderItem, N:1).
    List<OrderItem> findByOrder_IdOrderByIdAsc(Long orderId);

    // ¿El producto aparece en algún pedido? Se usa antes de borrarlo.
    boolean existsByProduct_Id(Long productId);
}
