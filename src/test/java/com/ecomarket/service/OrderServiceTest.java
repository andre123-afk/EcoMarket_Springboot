package com.ecomarket.service;

import com.ecomarket.dto.*;
import com.ecomarket.entity.CustomerOrder;
import com.ecomarket.entity.OrderItem;
import com.ecomarket.entity.Payment;
import com.ecomarket.entity.Product;
import com.ecomarket.exception.BusinessConflictException;
import com.ecomarket.exception.InvalidFilterException;
import com.ecomarket.exception.ResourceNotFoundException;
import com.ecomarket.repository.OrderItemRepository;
import com.ecomarket.repository.OrderRepository;
import com.ecomarket.repository.PaymentRepository;
import com.ecomarket.repository.ProductRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

// Reglas de carrito, pedidos y pagos sin Spring ni MySQL.
// Los productos son mocks porque necesitan un ID y en un test no hay MySQL que lo asigne.
class OrderServiceTest {
    private OrderRepository orders;
    private OrderItemRepository orderItems;
    private PaymentRepository payments;
    private ProductRepository products;
    private OrderService service;
    private Product botella; // 24.99, 25 en stock
    private Product cepillo; // 6.20, 2 en stock

    @BeforeEach
    void prepare() {
        orders = mock(OrderRepository.class);
        orderItems = mock(OrderItemRepository.class);
        payments = mock(PaymentRepository.class);
        products = mock(ProductRepository.class);
        service = new OrderService(orders, orderItems, payments, products);
        botella = product(1L, "Botella", "24.99", 25, true);
        cepillo = product(3L, "Cepillo", "6.20", 2, true);
        when(orders.save(any(CustomerOrder.class))).thenAnswer(call -> call.getArgument(0));
    }

    private Product product(Long id, String name, String price, int stock, boolean available) {
        Product product = mock(Product.class);
        when(product.getId()).thenReturn(id);
        when(product.getName()).thenReturn(name);
        when(product.getPrice()).thenReturn(new BigDecimal(price));
        when(product.getStock()).thenReturn(stock);
        when(product.isAvailable()).thenReturn(available);
        when(products.findById(id)).thenReturn(Optional.of(product));
        return product;
    }

    private OrderItemRequest item(Long productId, int quantity) {
        return new OrderItemRequest(productId, quantity);
    }

    private OrderRequest order(OrderItemRequest... items) {
        OrderRequest request = new OrderRequest();
        request.setCustomerName(" Ana ");
        request.setCustomerEmail("ana@example.com");
        request.setCustomerPhone("3001234567");
        request.setShippingAddress("Calle 10");
        request.setItems(List.of(items));
        return request;
    }

    private CartRequest cart(OrderItemRequest... items) {
        CartRequest request = new CartRequest();
        request.setItems(List.of(items));
        return request;
    }

    // Pedido ya guardado con el ID 10 y un total de 29.99.
    private CustomerOrder savedOrder(String status) {
        CustomerOrder order = new CustomerOrder("Ana", "ana@example.com", "300", "Calle 10",
                new BigDecimal("24.99"), new BigDecimal("5.00"), new BigDecimal("29.99"));
        order.setStatus(status);
        when(orders.findById(10L)).thenReturn(Optional.of(order));
        return order;
    }

    @Test
    void quoteChargesShippingBelowFiftyDollars() {
        CartQuoteResponse quote = service.quote(cart(item(3L, 2)));
        assertEquals(new BigDecimal("12.40"), quote.getSubtotal());
        assertEquals(new BigDecimal("5.00"), quote.getShippingCost());
        assertEquals(new BigDecimal("17.40"), quote.getTotal());
        assertTrue(quote.isCanCheckout());
    }

    @Test
    void quoteMergesRepeatedProductsAndGivesFreeShippingFromFifty() {
        CartQuoteResponse quote = service.quote(cart(item(1L, 1), item(1L, 1)));
        assertEquals(1, quote.getLines().size());
        assertEquals(2, quote.getLines().get(0).getQuantity());
        assertEquals(new BigDecimal("49.98"), quote.getSubtotal()); // Aún paga envío.
        assertEquals(new BigDecimal("5.00"), quote.getShippingCost());

        quote = service.quote(cart(item(1L, 2), item(3L, 1)));
        assertEquals(new BigDecimal("56.18"), quote.getSubtotal());
        assertEquals(0, quote.getShippingCost().signum()); // Envío gratis.
    }

    @Test
    void quoteWarnsInsteadOfFailing() {
        when(products.findById(99L)).thenReturn(Optional.empty());
        CartQuoteResponse quote = service.quote(cart(item(3L, 5), item(99L, 1)));
        assertEquals("Solo quedan 2 unidades de Cepillo.", quote.getLines().get(0).getWarning());
        assertNotNull(quote.getLines().get(1).getWarning());
        assertFalse(quote.isCanCheckout());
        verify(orders, never()).save(any());
    }

    @Test
    void createCopiesPricesAndDecrementsStock() {
        OrderResponse result = service.create(order(item(1L, 2)));
        assertEquals("PENDIENTE", result.getStatus());
        assertEquals("Ana", result.getCustomerName()); // Sin espacios sobrantes.
        assertEquals(new BigDecimal("49.98"), result.getSubtotal());
        assertEquals(new BigDecimal("54.98"), result.getTotal());
        assertEquals(List.of("CANCELADO"), result.getNextStatuses());
        verify(orderItems).save(any(OrderItem.class));
        verify(botella).setStock(23);
    }

    @Test
    void createWithoutEnoughStockIsAConflictAndSavesNothing() {
        assertThrows(BusinessConflictException.class, () -> service.create(order(item(3L, 3))));
        verify(cepillo, never()).setStock(anyInt());
        verify(orders, never()).save(any());
    }

    @Test
    void createWithUnpublishedOrMissingProductFails() {
        product(9L, "Desodorante", "7.50", 10, false);
        when(products.findById(99L)).thenReturn(Optional.empty());
        assertThrows(BusinessConflictException.class, () -> service.create(order(item(9L, 1))));
        assertThrows(ResourceNotFoundException.class, () -> service.create(order(item(99L, 1))));
        verify(orders, never()).save(any());
    }

    @Test
    void payingMarksTheOrderAsPaidWithTheServerAmount() {
        CustomerOrder order = savedOrder("PENDIENTE");
        when(payments.findByOrder_Id(10L)).thenReturn(Optional.empty());
        service.pay(10L, new PaymentRequest("NEQUI"));
        assertEquals("PAGADO", order.getStatus());
        verify(payments).save(argThat(p -> p.getAmount().equals(new BigDecimal("29.99"))
                && p.getReference().startsWith("PAY-") && p.getStatus().equals("APROBADO")));
    }

    @Test
    void payingTwiceOrACancelledOrderIsAConflict() {
        savedOrder("PAGADO");
        assertThrows(BusinessConflictException.class, () -> service.pay(10L, new PaymentRequest("PSE")));
        savedOrder("CANCELADO");
        assertThrows(BusinessConflictException.class, () -> service.pay(10L, new PaymentRequest("PSE")));
        verify(payments, never()).save(any());
    }

    @Test
    void unknownPaymentMethodOrStatusIs400() {
        assertThrows(InvalidFilterException.class, () -> service.pay(10L, new PaymentRequest("BITCOIN")));
        assertThrows(InvalidFilterException.class,
                () -> service.changeStatus(10L, new OrderStatusRequest("VOLANDO")));
        assertThrows(InvalidFilterException.class, () -> service.findAll("VOLANDO"));
        verifyNoInteractions(orders, payments);
    }

    @Test
    void cancellingAPaidOrderRestoresStockAndRefunds() {
        CustomerOrder order = savedOrder("PAGADO");
        OrderItem line = new OrderItem(order, botella, 2, new BigDecimal("24.99"), new BigDecimal("49.98"));
        Payment payment = new Payment(order, "NEQUI", order.getTotal(), "PAY-TEST");
        when(orderItems.findByOrder_IdOrderByIdAsc(10L)).thenReturn(List.of(line));
        when(payments.findByOrder_Id(10L)).thenReturn(Optional.of(payment));

        OrderResponse result = service.changeStatus(10L, new OrderStatusRequest("CANCELADO"));
        assertEquals("CANCELADO", result.getStatus());
        verify(botella).setStock(27); // 25 + 2 devueltas.
        assertEquals("REEMBOLSADO", payment.getStatus());
        assertTrue(result.getNextStatuses().isEmpty()); // Estado final.
    }

    @Test
    void invalidTransitionsAreConflicts() {
        savedOrder("PENDIENTE");
        // No se puede enviar sin pagar, ni "pagar" cambiando el estado a mano.
        assertThrows(BusinessConflictException.class, () -> service.changeStatus(10L, new OrderStatusRequest("ENVIADO")));
        assertThrows(BusinessConflictException.class, () -> service.changeStatus(10L, new OrderStatusRequest("PAGADO")));
        savedOrder("ENTREGADO");
        assertThrows(BusinessConflictException.class, () -> service.changeStatus(10L, new OrderStatusRequest("CANCELADO")));
    }

    @Test
    void shippingFlowFollowsNextStatuses() {
        CustomerOrder order = savedOrder("PAGADO");
        assertEquals(List.of("ENTREGADO"),
                service.changeStatus(10L, new OrderStatusRequest("ENVIADO")).getNextStatuses());
        service.changeStatus(10L, new OrderStatusRequest("ENTREGADO"));
        assertEquals("ENTREGADO", order.getStatus());
    }
}
