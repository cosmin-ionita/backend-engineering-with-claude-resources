package com.example.orders.service.impl;

import com.example.orders.domain.Order;
import com.example.orders.domain.OrderItem;
import com.example.orders.domain.OrderStatus;
import com.example.orders.dto.CreateOrderItemRequest;
import com.example.orders.dto.CreateOrderRequest;
import com.example.orders.dto.OrderDetailResponse;
import com.example.orders.repository.OrderRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Captor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Collections;
import java.util.List;
import java.util.UUID;
import java.util.stream.IntStream;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class OrderServiceImplTest {

    @Mock
    private OrderRepository orderRepository;

    @InjectMocks
    private OrderServiceImpl orderService;

    @Captor
    private ArgumentCaptor<Order> orderCaptor;

    @Test
    @DisplayName("createOrder: valid request creates an order and returns its UUID")
    void createOrder_validRequest_returnsGeneratedUuid() {
        UUID expectedId = UUID.randomUUID();
        CreateOrderRequest request = new CreateOrderRequest(
                42L,
                List.of(
                        new CreateOrderItemRequest(101L, 2),
                        new CreateOrderItemRequest(102L, 5)
                ),
                "123 Main St, Springfield"
        );

        when(orderRepository.save(any(Order.class))).thenAnswer(invocation -> {
            Order order = invocation.getArgument(0);
            // Simulate JPA setting the ID after persist
            var idField = Order.class.getDeclaredField("id");
            idField.setAccessible(true);
            idField.set(order, expectedId);
            return order;
        });

        UUID result = orderService.createOrder(request);

        assertThat(result).isEqualTo(expectedId);
    }

    @Test
    @DisplayName("createOrder: saved Order entity has correct fields from the request")
    void createOrder_validRequest_savesOrderWithCorrectFields() {
        CreateOrderRequest request = new CreateOrderRequest(
                99L,
                List.of(
                        new CreateOrderItemRequest(201L, 3),
                        new CreateOrderItemRequest(202L, 1),
                        new CreateOrderItemRequest(203L, 7)
                ),
                "456 Oak Ave, Shelbyville"
        );

        when(orderRepository.save(any(Order.class))).thenAnswer(invocation -> invocation.getArgument(0));

        orderService.createOrder(request);

        verify(orderRepository).save(orderCaptor.capture());
        Order captured = orderCaptor.getValue();

        assertThat(captured.getCustomerId()).isEqualTo(99L);
        assertThat(captured.getStatus()).isEqualTo(OrderStatus.PENDING);
        assertThat(captured.getShippingAddress()).isEqualTo("456 Oak Ave, Shelbyville");
        assertThat(captured.getItems()).hasSize(3);

        List<OrderItem> items = captured.getItems();
        assertThat(items).extracting(OrderItem::getProductId)
                .containsExactly(201L, 202L, 203L);
        assertThat(items).extracting(OrderItem::getQuantity)
                .containsExactly(3, 1, 7);

        // Verify bidirectional relationship was set via addItem()
        assertThat(items).allSatisfy(item ->
                assertThat(item.getOrder()).isSameAs(captured)
        );
    }

    @Test
    @DisplayName("createOrder: empty items list creates an order with no items")
    void createOrder_emptyItemsList_savesOrderWithNoItems() {
        CreateOrderRequest request = new CreateOrderRequest(
                10L,
                Collections.emptyList(),
                "789 Elm St"
        );

        when(orderRepository.save(any(Order.class))).thenAnswer(invocation -> invocation.getArgument(0));

        orderService.createOrder(request);

        verify(orderRepository).save(orderCaptor.capture());
        Order captured = orderCaptor.getValue();

        assertThat(captured.getCustomerId()).isEqualTo(10L);
        assertThat(captured.getStatus()).isEqualTo(OrderStatus.PENDING);
        assertThat(captured.getItems()).isEmpty();
    }

    @Test
    @DisplayName("getOrdersByCustomer: returns mapped DTOs when orders exist")
    void getOrdersByCustomer_ordersExist_returnsMappedDtos() {
        Long customerId = 42L;

        Order order1 = buildOrderWithId(UUID.randomUUID(), customerId, "Address 1", OrderStatus.PENDING);
        order1.addItem(new OrderItem(101L, 2));

        Order order2 = buildOrderWithId(UUID.randomUUID(), customerId, "Address 2", OrderStatus.SHIPPED);
        order2.addItem(new OrderItem(201L, 1));
        order2.addItem(new OrderItem(202L, 4));

        when(orderRepository.findByCustomerId(customerId)).thenReturn(List.of(order1, order2));

        List<OrderDetailResponse> result = orderService.getOrdersByCustomer(customerId);

        assertThat(result).hasSize(2);

        OrderDetailResponse first = result.get(0);
        assertThat(first.orderId()).isEqualTo(order1.getId());
        assertThat(first.customerId()).isEqualTo(customerId);
        assertThat(first.shippingAddress()).isEqualTo("Address 1");
        assertThat(first.status()).isEqualTo("PENDING");
        assertThat(first.items()).hasSize(1);
        assertThat(first.items().get(0).productId()).isEqualTo(101L);
        assertThat(first.items().get(0).quantity()).isEqualTo(2);

        OrderDetailResponse second = result.get(1);
        assertThat(second.orderId()).isEqualTo(order2.getId());
        assertThat(second.status()).isEqualTo("SHIPPED");
        assertThat(second.items()).hasSize(2);
    }

    @Test
    @DisplayName("getOrdersByCustomer: returns empty list when no orders found")
    void getOrdersByCustomer_noOrders_returnsEmptyList() {
        Long customerId = 999L;
        when(orderRepository.findByCustomerId(customerId)).thenReturn(Collections.emptyList());

        List<OrderDetailResponse> result = orderService.getOrdersByCustomer(customerId);

        assertThat(result).isNotNull().isEmpty();
    }

    @Test
    @DisplayName("searchByStatus: valid status returns mapped results")
    void searchByStatus_validStatus_returnsMappedResults() {
        Order order = buildOrderWithId(UUID.randomUUID(), 1L, "Addr", OrderStatus.CONFIRMED);
        order.addItem(new OrderItem(301L, 10));

        when(orderRepository.findByStatus(OrderStatus.CONFIRMED)).thenReturn(List.of(order));

        List<OrderDetailResponse> result = orderService.searchByStatus("CONFIRMED");

        assertThat(result).hasSize(1);
        assertThat(result.get(0).status()).isEqualTo("CONFIRMED");
        assertThat(result.get(0).items()).hasSize(1);
        assertThat(result.get(0).items().get(0).productId()).isEqualTo(301L);
    }

    @Test
    @DisplayName("searchByStatus: invalid status string throws IllegalArgumentException")
    void searchByStatus_invalidStatus_throwsIllegalArgumentException() {
        assertThatThrownBy(() -> orderService.searchByStatus("NOT_A_STATUS"))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Invalid order status");
    }

    @Test
    @DisplayName("searchByStatus: null status throws IllegalArgumentException")
    void searchByStatus_nullStatus_throwsIllegalArgumentException() {
        assertThatThrownBy(() -> orderService.searchByStatus(null))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Order status is required");
    }

    @Test
    @DisplayName("searchByStatus: blank status throws IllegalArgumentException")
    void searchByStatus_blankStatus_throwsIllegalArgumentException() {
        assertThatThrownBy(() -> orderService.searchByStatus("   "))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Order status is required");
    }

    @Test
    @DisplayName("createOrder: single item request saves order with exactly one item")
    void createOrder_singleItem_savesOrderWithOneItem() {
        CreateOrderRequest request = new CreateOrderRequest(
                1L,
                List.of(new CreateOrderItemRequest(501L, 1)),
                "1 Minimal St"
        );

        when(orderRepository.save(any(Order.class))).thenAnswer(invocation -> invocation.getArgument(0));

        orderService.createOrder(request);

        verify(orderRepository).save(orderCaptor.capture());
        Order captured = orderCaptor.getValue();

        assertThat(captured.getCustomerId()).isEqualTo(1L);
        assertThat(captured.getStatus()).isEqualTo(OrderStatus.PENDING);
        assertThat(captured.getShippingAddress()).isEqualTo("1 Minimal St");
        assertThat(captured.getItems()).hasSize(1);
        assertThat(captured.getItems().get(0).getProductId()).isEqualTo(501L);
        assertThat(captured.getItems().get(0).getQuantity()).isEqualTo(1);
    }

    @Test
    @DisplayName("createOrder: 100 items are all mapped to the saved Order entity")
    void createOrder_100Items_savesOrderWithAllItems() {
        List<CreateOrderItemRequest> items = IntStream.rangeClosed(1, 100)
                .mapToObj(i -> new CreateOrderItemRequest((long) i, i))
                .toList();

        CreateOrderRequest request = new CreateOrderRequest(77L, items, "100 Items Blvd");

        when(orderRepository.save(any(Order.class))).thenAnswer(invocation -> invocation.getArgument(0));

        orderService.createOrder(request);

        verify(orderRepository).save(orderCaptor.capture());
        Order captured = orderCaptor.getValue();

        assertThat(captured.getItems()).hasSize(100);
        assertThat(captured.getItems())
                .extracting(OrderItem::getProductId)
                .containsExactlyElementsOf(
                        IntStream.rangeClosed(1, 100).mapToObj(i -> (long) i).toList()
                );
        assertThat(captured.getItems())
                .extracting(OrderItem::getQuantity)
                .containsExactlyElementsOf(
                        IntStream.rangeClosed(1, 100).boxed().toList()
                );
    }

    @Test
    @DisplayName("getOrdersByCustomer: orders with no items return DTOs with empty items list")
    void getOrdersByCustomer_ordersWithNoItems_returnsDtosWithEmptyItems() {
        Long customerId = 55L;
        Order order = buildOrderWithId(UUID.randomUUID(), customerId, "Empty Items Rd", OrderStatus.DELIVERED);
        // No items added — items list stays empty

        when(orderRepository.findByCustomerId(customerId)).thenReturn(List.of(order));

        List<OrderDetailResponse> result = orderService.getOrdersByCustomer(customerId);

        assertThat(result).hasSize(1);
        assertThat(result.get(0).orderId()).isEqualTo(order.getId());
        assertThat(result.get(0).customerId()).isEqualTo(customerId);
        assertThat(result.get(0).status()).isEqualTo("DELIVERED");
        assertThat(result.get(0).items()).isNotNull().isEmpty();
    }

    /**
     * Builds an Order with a reflectively-set ID to simulate a persisted entity.
     */
    private Order buildOrderWithId(UUID id, Long customerId, String address, OrderStatus status) {
        Order order = new Order(customerId, address, status);
        try {
            var idField = Order.class.getDeclaredField("id");
            idField.setAccessible(true);
            idField.set(order, id);
        } catch (ReflectiveOperationException e) {
            throw new RuntimeException("Failed to set Order ID via reflection", e);
        }
        return order;
    }
}
