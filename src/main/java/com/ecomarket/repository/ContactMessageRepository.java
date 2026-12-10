package com.ecomarket.repository;

import com.ecomarket.entity.ContactMessage;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface ContactMessageRepository extends JpaRepository<ContactMessage, Long> {

    // Mensajes más recientes primero (panel admin).
    List<ContactMessage> findAllByOrderByIdDesc();
}
