package com.ecomarket.service;

import com.ecomarket.dto.CustomerRequest;
import com.ecomarket.dto.CustomerResponse;
import com.ecomarket.entity.Customer;
import com.ecomarket.exception.BusinessConflictException;
import com.ecomarket.exception.ResourceNotFoundException;
import com.ecomarket.repository.CustomerRepository;
import com.ecomarket.repository.OrderRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import java.util.Optional;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

// Pruebas sin Spring ni MySQL: verifican las reglas de negocio de clientes.
class CustomerServiceTest {
    private CustomerRepository customers;
    private OrderRepository orders;
    private CustomerService service;

    @BeforeEach
    void prepare() {
        customers = mock(CustomerRepository.class);
        orders = mock(OrderRepository.class);
        service = new CustomerService(customers, orders, mock(OrderService.class));
        when(customers.save(any(Customer.class))).thenAnswer(call -> call.getArgument(0));
    }

    private CustomerRequest request(String email) {
        CustomerRequest request = new CustomerRequest();
        request.setName("  Ana Pérez  ");
        request.setEmail(email);
        request.setPhone("   ");
        request.setAddress(" Calle 10 ");
        return request;
    }

    @Test
    void createNormalizesEmailAndOptionalFields() {
        CustomerResponse created = service.create(request("  Ana@Example.COM "));
        assertEquals("Ana Pérez", created.getName());
        assertEquals("ana@example.com", created.getEmail());
        assertNull(created.getPhone());
        assertEquals("Calle 10", created.getAddress());
        assertNotNull(created.getCreatedAt());
    }

    @Test
    void createRejectsDuplicateEmail() {
        when(customers.existsByEmailIgnoreCase("ana@example.com")).thenReturn(true);
        assertThrows(BusinessConflictException.class, () -> service.create(request("ANA@example.com")));
        verify(customers, never()).save(any());
    }

    @Test
    void updateKeepsSameEmailWithoutConflict() {
        Customer ana = new Customer("Ana", "ana@example.com", null, null);
        when(customers.findById(1L)).thenReturn(Optional.of(ana));
        when(orders.existsByCustomerEmailIgnoreCase("ana@example.com")).thenReturn(true);
        assertEquals("Ana Pérez", service.update(1L, request("ANA@example.com")).getName());
    }

    @Test
    void updateRejectsEmailChangeWhenCustomerHasOrders() {
        when(customers.findById(1L)).thenReturn(Optional.of(new Customer("Ana", "ana@example.com", null, null)));
        when(orders.existsByCustomerEmailIgnoreCase("ana@example.com")).thenReturn(true);
        assertThrows(BusinessConflictException.class, () -> service.update(1L, request("otra@example.com")));
        verify(customers, never()).save(any());
    }

    @Test
    void deleteRejectsCustomerWithOrders() {
        Customer ana = new Customer("Ana", "ana@example.com", null, null);
        when(customers.findById(1L)).thenReturn(Optional.of(ana));
        when(orders.existsByCustomerEmailIgnoreCase("ana@example.com")).thenReturn(true);
        assertThrows(BusinessConflictException.class, () -> service.delete(1L));
        verify(customers, never()).delete(any());
    }

    @Test
    void deleteRemovesCustomerWithoutOrders() {
        Customer ana = new Customer("Ana", "ana@example.com", null, null);
        when(customers.findById(1L)).thenReturn(Optional.of(ana));
        service.delete(1L);
        verify(customers).delete(ana);
    }

    @Test
    void missingCustomerIsNotFound() {
        when(customers.findById(9L)).thenReturn(Optional.empty());
        assertThrows(ResourceNotFoundException.class, () -> service.findById(9L));
    }
}
