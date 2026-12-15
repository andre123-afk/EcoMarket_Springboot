package com.ecomarket.service;

import com.ecomarket.dto.*;
import com.ecomarket.entity.*;
import com.ecomarket.exception.BusinessConflictException;
import com.ecomarket.exception.InvalidFilterException;
import com.ecomarket.exception.ResourceNotFoundException;
import com.ecomarket.repository.OrderItemRepository;
import com.ecomarket.repository.OrderRepository;
import com.ecomarket.repository.PaymentRepository;
import com.ecomarket.repository.ProductRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.*;

// Carrito, pedidos y pagos. TODA la lógica de dinero y stock está aquí, en el servidor:
// el navegador solo envía IDs y cantidades, nunca precios ni totales.
@Service
@Transactional(readOnly = true)
public class OrderService {
    // Reglas de envío de la tienda.
    public static final BigDecimal SHIPPING_COST = new BigDecimal("5.00");
    public static final BigDecimal FREE_SHIPPING_FROM = new BigDecimal("50.00");
    // Valores permitidos. Se guardan como texto en MySQL y se validan aquí, en el servicio.
    public static final List<String> ORDER_STATUSES =
            List.of("PENDIENTE", "PAGADO", "ENVIADO", "ENTREGADO", "CANCELADO");
    public static final List<String> PAYMENT_METHODS = List.of("TARJETA", "PSE", "NEQUI", "CONTRA_ENTREGA");

    private final OrderRepository orderRepository;
    private final OrderItemRepository orderItemRepository;
    private final PaymentRepository paymentRepository;
    private final ProductRepository productRepository;

    public OrderService(OrderRepository orderRepository, OrderItemRepository orderItemRepository,
                        PaymentRepository paymentRepository, ProductRepository productRepository) {
        this.orderRepository = orderRepository;
        this.orderItemRepository = orderItemRepository;
        this.paymentRepository = paymentRepository;
        this.productRepository = productRepository;
    }

    // ---------------------------------------------------------------- carrito

    // Cotiza el carrito SIN guardar nada: precios actuales, avisos de stock, envío y total.
    // Es tolerante: un producto borrado o agotado aparece con un aviso en vez de dar error,
    // para que el cliente pueda corregir su carrito.
    public CartQuoteResponse quote(CartRequest request) {
        List<CartLineResponse> lines = new ArrayList<>();
        BigDecimal subtotal = BigDecimal.ZERO;
        boolean allPurchasable = true;

        for (Map.Entry<Long, Integer> entry : mergeItems(request.getItems()).entrySet()) {
            Long productId = entry.getKey();
            int quantity = entry.getValue();
            Product product = productRepository.findById(productId).orElse(null);
            if (product == null) {
                lines.add(new CartLineResponse(productId, "Producto no disponible", null, BigDecimal.ZERO,
                        quantity, BigDecimal.ZERO, 0, false, "Este producto ya no existe en el catálogo."));
                allPurchasable = false;
                continue;
            }
            String warning = availabilityWarning(product, quantity);
            BigDecimal lineSubtotal = money(product.getPrice().multiply(BigDecimal.valueOf(quantity)));
            if (warning == null) {
                subtotal = subtotal.add(lineSubtotal);
            } else {
                allPurchasable = false;
            }
            lines.add(new CartLineResponse(product.getId(), product.getName(), product.getImageUrl(),
                    product.getPrice(), quantity, lineSubtotal, product.getStock(), warning == null, warning));
        }

        BigDecimal shipping = shippingFor(subtotal);
        return new CartQuoteResponse(lines, money(subtotal), shipping, money(subtotal.add(shipping)),
                FREE_SHIPPING_FROM, !lines.isEmpty() && allPurchasable);
    }

    // ---------------------------------------------------------------- pedidos

    public List<OrderResponse> findAll(String status) {
        // Mismo criterio que el lab 2 de la S07: un filtro con un valor desconocido es un 400.
        if (status != null && !ORDER_STATUSES.contains(status)) {
            throw new InvalidFilterException("Estado desconocido. Usa uno de: " + ORDER_STATUSES);
        }
        List<CustomerOrder> orders = status == null
                ? orderRepository.findAllByOrderByIdDesc()
                : orderRepository.findByStatusOrderByIdDesc(status);
        List<OrderResponse> responses = new ArrayList<>();
        for (CustomerOrder order : orders) {
            responses.add(toResponse(order));
        }
        return responses;
    }

    public OrderResponse findById(Long id) {
        return toResponse(findOrder(id));
    }

    // Historial de un cliente: pedidos hechos con su correo, más recientes primero.
    public List<OrderResponse> findByCustomerEmail(String email) {
        List<OrderResponse> responses = new ArrayList<>();
        for (CustomerOrder order : orderRepository.findByCustomerEmailIgnoreCaseOrderByIdDesc(email)) {
            responses.add(toResponse(order));
        }
        return responses;
    }

    // Crea el pedido de forma estricta: si un producto no existe → 404; sin stock → 409.
    // @Transactional: si falla la tercera línea, tampoco se guardan las dos primeras
    // ni se descuenta su stock (rollback).
    @Transactional
    public OrderResponse create(OrderRequest request) {
        Map<Long, Integer> items = mergeItems(request.getItems());
        List<Product> products = new ArrayList<>();
        BigDecimal subtotal = BigDecimal.ZERO;

        for (Map.Entry<Long, Integer> entry : items.entrySet()) {
            Product product = productRepository.findById(entry.getKey())
                    .orElseThrow(() -> new ResourceNotFoundException(
                            "El producto " + entry.getKey() + " no existe."));
            String warning = availabilityWarning(product, entry.getValue());
            if (warning != null) {
                throw new BusinessConflictException(warning);
            }
            products.add(product);
            subtotal = subtotal.add(product.getPrice().multiply(BigDecimal.valueOf(entry.getValue())));
        }

        subtotal = money(subtotal);
        BigDecimal shipping = shippingFor(subtotal);
        CustomerOrder order = orderRepository.save(new CustomerOrder(
                request.getCustomerName().trim(), request.getCustomerEmail().trim(),
                request.getCustomerPhone().trim(), request.getShippingAddress().trim(),
                subtotal, shipping, money(subtotal.add(shipping))));

        for (Product product : products) {
            int quantity = items.get(product.getId());
            // Guardamos una COPIA del precio: si el producto cambia de precio, el pedido no cambia.
            orderItemRepository.save(new OrderItem(order, product, quantity, product.getPrice(),
                    money(product.getPrice().multiply(BigDecimal.valueOf(quantity)))));
            // Reservamos las unidades descontándolas del stock.
            product.setStock(product.getStock() - quantity);
            productRepository.save(product);
        }
        return toResponse(order);
    }

    // ---------------------------------------------------------------- pagos

    // Pago simulado: no hay pasarela real ni datos de tarjeta. El monto es el total del pedido.
    @Transactional
    public OrderResponse pay(Long orderId, PaymentRequest request) {
        if (!PAYMENT_METHODS.contains(request.getMethod())) {
            throw new InvalidFilterException("Método de pago desconocido. Usa uno de: " + PAYMENT_METHODS);
        }
        CustomerOrder order = findOrder(orderId);
        if ("CANCELADO".equals(order.getStatus())) {
            throw new BusinessConflictException("El pedido fue cancelado; no se puede pagar.");
        }
        if (!"PENDIENTE".equals(order.getStatus()) || paymentRepository.findByOrder_Id(orderId).isPresent()) {
            throw new BusinessConflictException("Este pedido ya fue pagado.");
        }
        String reference = "PAY-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        paymentRepository.save(new Payment(order, request.getMethod(), order.getTotal(), reference));
        order.setStatus("PAGADO");
        orderRepository.save(order);
        return toResponse(order);
    }

    // ---------------------------------------------------------------- estados

    // Reglas de transición:
    //   PENDIENTE → CANCELADO
    //   PAGADO    → ENVIADO | CANCELADO (el pago queda REEMBOLSADO)
    //   ENVIADO   → ENTREGADO
    // Para pasar a PAGADO se usa el pago, no este método.
    @Transactional
    public OrderResponse changeStatus(Long orderId, OrderStatusRequest request) {
        String to = request.getStatus();
        // Primero la entrada (400) y después la base de datos.
        if (!ORDER_STATUSES.contains(to)) {
            throw new InvalidFilterException("Estado desconocido. Usa uno de: " + ORDER_STATUSES);
        }
        CustomerOrder order = findOrder(orderId);
        String from = order.getStatus();

        if (from.equals(to)) {
            throw new BusinessConflictException("El pedido ya está en estado " + to + ".");
        }
        if ("PAGADO".equals(to)) {
            throw new BusinessConflictException("Para pagar un pedido usa POST /api/orders/" + orderId + "/payment.");
        }
        if (!isAllowedTransition(from, to)) {
            throw new BusinessConflictException("No se puede pasar un pedido de " + from + " a " + to + ".");
        }

        if ("CANCELADO".equals(to)) {
            // Devolvemos al stock las unidades reservadas.
            for (OrderItem item : orderItemRepository.findByOrder_IdOrderByIdAsc(orderId)) {
                Product product = item.getProduct();
                product.setStock(product.getStock() + item.getQuantity());
                productRepository.save(product);
            }
            // Si ya estaba pagado, el pago se marca como reembolsado.
            paymentRepository.findByOrder_Id(orderId).ifPresent(payment -> {
                payment.setStatus("REEMBOLSADO");
                paymentRepository.save(payment);
            });
        }
        order.setStatus(to);
        orderRepository.save(order);
        return toResponse(order);
    }

    private boolean isAllowedTransition(String from, String to) {
        return nextStatuses(from).contains(to);
    }

    // Estados a los que se puede pasar desde el actual (PAGADO solo se alcanza pagando).
    private List<String> nextStatuses(String from) {
        return switch (from) {
            case "PENDIENTE" -> List.of("CANCELADO");
            case "PAGADO" -> List.of("ENVIADO", "CANCELADO");
            case "ENVIADO" -> List.of("ENTREGADO");
            default -> List.of(); // ENTREGADO y CANCELADO son estados finales.
        };
    }

    // ---------------------------------------------------------------- apoyo

    // Si el mismo producto llega dos veces, sumamos sus cantidades en una sola línea.
    private Map<Long, Integer> mergeItems(List<OrderItemRequest> items) {
        Map<Long, Integer> merged = new LinkedHashMap<>();
        for (OrderItemRequest item : items) {
            merged.merge(item.getProductId(), item.getQuantity(), Integer::sum);
        }
        return merged;
    }

    // null si se puede comprar; si no, un mensaje claro para el cliente.
    private String availabilityWarning(Product product, int quantity) {
        if (!product.isAvailable()) {
            return product.getName() + " ya no está a la venta.";
        }
        if (product.getStock() == 0) {
            return product.getName() + " está agotado.";
        }
        if (product.getStock() < quantity) {
            return "Solo quedan " + product.getStock() + " unidades de " + product.getName() + ".";
        }
        return null;
    }

    // Envío gratis desde 50 USD; carrito vacío no paga envío.
    private BigDecimal shippingFor(BigDecimal subtotal) {
        if (subtotal.signum() == 0 || subtotal.compareTo(FREE_SHIPPING_FROM) >= 0) {
            return money(BigDecimal.ZERO);
        }
        return SHIPPING_COST;
    }

    private BigDecimal money(BigDecimal value) {
        return value.setScale(2, RoundingMode.HALF_UP);
    }

    private CustomerOrder findOrder(Long id) {
        return orderRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Pedido no encontrado"));
    }

    private OrderResponse toResponse(CustomerOrder order) {
        List<OrderItemResponse> items = new ArrayList<>();
        for (OrderItem item : orderItemRepository.findByOrder_IdOrderByIdAsc(order.getId())) {
            items.add(new OrderItemResponse(item.getProduct().getId(), item.getProduct().getName(),
                    item.getQuantity(), item.getUnitPrice(), item.getSubtotal()));
        }
        PaymentResponse payment = paymentRepository.findByOrder_Id(order.getId())
                .map(p -> new PaymentResponse(p.getMethod(), p.getStatus(), p.getAmount(),
                        p.getReference(), p.getPaidAt()))
                .orElse(null);
        return new OrderResponse(order.getId(), order.getCustomerName(), order.getCustomerEmail(),
                order.getCustomerPhone(), order.getShippingAddress(), order.getStatus(),
                order.getSubtotal(), order.getShippingCost(), order.getTotal(), order.getCreatedAt(),
                items, payment, nextStatuses(order.getStatus()));
    }
}
