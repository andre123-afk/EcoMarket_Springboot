package com.ecomarket.service;

import com.ecomarket.dto.ContactMessageRequest;
import com.ecomarket.dto.ContactMessageResponse;
import com.ecomarket.entity.ContactMessage;
import com.ecomarket.repository.ContactMessageRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

// Guarda los mensajes del formulario de Contacto (antes el formulario no hacía nada).
@Service
@Transactional(readOnly = true)
public class ContactMessageService {
    private final ContactMessageRepository contactMessageRepository;

    public ContactMessageService(ContactMessageRepository contactMessageRepository) {
        this.contactMessageRepository = contactMessageRepository;
    }

    @Transactional
    public ContactMessageResponse create(ContactMessageRequest request) {
        ContactMessage message = new ContactMessage(request.getName().trim(),
                request.getEmail().trim(), request.getMessage().trim());
        return toResponse(contactMessageRepository.save(message));
    }

    public List<ContactMessageResponse> findAll() {
        List<ContactMessageResponse> responses = new ArrayList<>();
        for (ContactMessage message : contactMessageRepository.findAllByOrderByIdDesc()) {
            responses.add(toResponse(message));
        }
        return responses;
    }

    private ContactMessageResponse toResponse(ContactMessage message) {
        return new ContactMessageResponse(message.getId(), message.getName(), message.getEmail(),
                message.getMessage(), message.getCreatedAt());
    }
}
