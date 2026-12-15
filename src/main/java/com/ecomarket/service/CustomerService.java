package com.ecomarket.service;

import com.ecomarket.dto.CustomerRequest;
import com.ecomarket.dto.CustomerResponse;
import com.ecomarket.dto.OrderResponse;
import com.ecomarket.entity.Customer;
import com.ecomarket.exception.BusinessConflictException;
import com.ecomarket.exception.ResourceNotFoundException;
import com.ecomarket.repository.CustomerRepository;
import com.ecomarket.repository.OrderRepository;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

// Reglas de negocio de clientes:
//   · El correo es único (sin distinguir mayúsculas) y se guarda en minúsculas.
//   · Teléfono y dirección son opcionales: texto en blanco se guarda como NULL.
//   · Cliente y pedidos se relacionan por el correo usado al comprar.
//   · Un cliente con pedidos no se puede eliminar ni cambiar de correo,
//     para no dejar su historial de compras huérfano.
@Service
@Transactional(readOnly = true)
public class CustomerService {
    private final CustomerRepository customerRepository;
    private final OrderRepository orderRepository;
    private final OrderService orderService;

    public CustomerService(CustomerRepository customerRepository, OrderRepository orderRepository,
                           OrderService orderService) {
        this.customerRepository = customerRepository;
        this.orderRepository = orderRepository;
        this.orderService = orderService;
    }

    // search opcional: filtra por nombre o correo.
    public List<CustomerResponse> findAll(String search) {
        List<Customer> customers = (search == null || search.isBlank())
                ? customerRepository.findAll(Sort.by("id"))
                : customerRepository.findByNameContainingIgnoreCaseOrEmailContainingIgnoreCaseOrderByIdAsc(
                        search.trim(), search.trim());
        List<CustomerResponse> responses = new ArrayList<>();
        for (Customer customer : customers) {
            responses.add(toResponse(customer));
        }
        return responses;
    }

    public CustomerResponse findById(Long id) {
        return toResponse(findEntity(id));
    }

    public List<OrderResponse> findOrders(Long id) {
        return orderService.findByCustomerEmail(findEntity(id).getEmail());
    }

    @Transactional
    public CustomerResponse create(CustomerRequest request) {
        String email = normalizeEmail(request.getEmail());
        if (customerRepository.existsByEmailIgnoreCase(email)) {
            throw new BusinessConflictException("Ya existe un cliente con ese correo.");
        }
        Customer customer = new Customer(request.getName().trim(), email,
                optional(request.getPhone()), optional(request.getAddress()));
        return toResponse(customerRepository.save(customer));
    }

    @Transactional
    public CustomerResponse update(Long id, CustomerRequest request) {
        Customer customer = findEntity(id);
        String email = normalizeEmail(request.getEmail());
        if (!customer.getEmail().equalsIgnoreCase(email)) {
            if (customerRepository.existsByEmailIgnoreCase(email)) {
                throw new BusinessConflictException("Ya existe un cliente con ese correo.");
            }
            if (orderRepository.existsByCustomerEmailIgnoreCase(customer.getEmail())) {
                throw new BusinessConflictException(
                        "El cliente tiene pedidos; no se puede cambiar su correo.");
            }
        }
        customer.setName(request.getName().trim());
        customer.setEmail(email);
        customer.setPhone(optional(request.getPhone()));
        customer.setAddress(optional(request.getAddress()));
        return toResponse(customerRepository.save(customer));
    }

    @Transactional
    public void delete(Long id) {
        Customer customer = findEntity(id);
        if (orderRepository.existsByCustomerEmailIgnoreCase(customer.getEmail())) {
            throw new BusinessConflictException("El cliente tiene pedidos; no se puede eliminar.");
        }
        customerRepository.delete(customer);
    }

    private Customer findEntity(Long id) {
        return customerRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Cliente no encontrado"));
    }

    private static String normalizeEmail(String email) {
        return email.trim().toLowerCase(Locale.ROOT);
    }

    private static String optional(String value) {
        return (value == null || value.isBlank()) ? null : value.trim();
    }

    private CustomerResponse toResponse(Customer customer) {
        return new CustomerResponse(customer.getId(), customer.getName(), customer.getEmail(),
                customer.getPhone(), customer.getAddress(), customer.getCreatedAt(),
                orderRepository.countByCustomerEmailIgnoreCase(customer.getEmail()));
    }
}
