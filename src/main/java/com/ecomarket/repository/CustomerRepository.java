package com.ecomarket.repository;

import com.ecomarket.entity.Customer;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface CustomerRepository extends JpaRepository<Customer, Long> {

    // Correo repetido: CustomerService responde 409 antes de guardar.
    boolean existsByEmailIgnoreCase(String email);

    // Búsqueda del panel admin por nombre o correo.
    List<Customer> findByNameContainingIgnoreCaseOrEmailContainingIgnoreCaseOrderByIdAsc(String name, String email);
}
