package com.farmerisland.service;

import com.farmerisland.domain.entity.*;
import com.farmerisland.domain.enums.OrderStatus;
import com.farmerisland.dto.common.PageResponse;
import com.farmerisland.dto.order.CheckoutRequest;
import com.farmerisland.dto.order.OrderDto;
import com.farmerisland.exception.ApiException;
import com.farmerisland.mapper.EntityMapper;
import com.farmerisland.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class OrderService {

    private final OrderRepository orderRepository;
    private final CartItemRepository cartItemRepository;
    private final UserRepository userRepository;
    private final NotificationRepository notificationRepository;
    private final EntityMapper mapper;

    @Transactional
    public OrderDto checkout(Long userId, CheckoutRequest request) {
        List<CartItem> cartItems = cartItemRepository.findByUserId(userId);
        if (cartItems.isEmpty()) {
            throw new ApiException("Cart is empty", HttpStatus.BAD_REQUEST);
        }

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ApiException("User not found", HttpStatus.NOT_FOUND));

        BigDecimal subtotal = BigDecimal.ZERO;
        List<OrderItem> orderItems = new ArrayList<>();

        for (CartItem cartItem : cartItems) {
            Product product = cartItem.getProduct();
            if (product.getStockQuantity() < cartItem.getQuantity()) {
                throw new ApiException("Insufficient stock for " + product.getNameEn(), HttpStatus.BAD_REQUEST);
            }
            BigDecimal lineTotal = product.getPrice().multiply(BigDecimal.valueOf(cartItem.getQuantity()));
            subtotal = subtotal.add(lineTotal);

            orderItems.add(OrderItem.builder()
                    .product(product)
                    .farmer(product.getFarmer())
                    .quantity(cartItem.getQuantity())
                    .unitPrice(product.getPrice())
                    .totalPrice(lineTotal)
                    .build());

            product.setStockQuantity(product.getStockQuantity() - cartItem.getQuantity());
        }

        BigDecimal shipping = subtotal.compareTo(BigDecimal.valueOf(50)) >= 0
                ? BigDecimal.ZERO : BigDecimal.valueOf(3);

        Order order = Order.builder()
                .user(user)
                .orderNumber(generateOrderNumber())
                .status(OrderStatus.PENDING)
                .subtotal(subtotal)
                .shippingFee(shipping)
                .total(subtotal.add(shipping))
                .shippingAddress(request.getShippingAddress())
                .notes(request.getNotes())
                .build();

        for (OrderItem item : orderItems) {
            item.setOrder(order);
            order.getItems().add(item);
        }

        Order saved = orderRepository.save(order);
        cartItemRepository.deleteByUserId(userId);

        notifyFarmers(saved);
        return mapper.toOrderDto(saved);
    }

    public PageResponse<OrderDto> getUserOrders(Long userId, int page, int size) {
        Page<Order> orders = orderRepository.findByUserIdOrderByCreatedAtDesc(
                userId, PageRequest.of(page, size));
        return PageResponse.of(orders.map(mapper::toOrderDto));
    }

    public OrderDto getOrder(Long userId, Long orderId) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new ApiException("Order not found", HttpStatus.NOT_FOUND));
        if (!order.getUser().getId().equals(userId)) {
            throw new ApiException("Access denied", HttpStatus.FORBIDDEN);
        }
        return mapper.toOrderDto(order);
    }

    public PageResponse<OrderDto> getFarmerOrders(Long farmerId, int page, int size) {
        Page<Order> orders = orderRepository.findByFarmerId(farmerId,
                PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "createdAt")));
        return PageResponse.of(orders.map(mapper::toOrderDto));
    }

    @Transactional
    public OrderDto updateStatus(Long orderId, OrderStatus status) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new ApiException("Order not found", HttpStatus.NOT_FOUND));
        order.setStatus(status);
        return mapper.toOrderDto(orderRepository.save(order));
    }

    private String generateOrderNumber() {
        return "FI-" + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd-HHmmss"));
    }

    private void notifyFarmers(Order order) {
        order.getItems().stream()
                .map(oi -> oi.getFarmer().getUser())
                .distinct()
                .forEach(farmerUser -> notificationRepository.save(Notification.builder()
                        .user(farmerUser)
                        .title("New Order")
                        .message("Order " + order.getOrderNumber() + " received.")
                        .type("ORDER")
                        .link("/farmer/orders")
                        .build()));
    }
}
