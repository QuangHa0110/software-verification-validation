package shop;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.*;
import org.junit.jupiter.params.provider.*;
import java.time.*;
import java.util.*;

public class P3_026Test {

    @ParameterizedTest
    @EnumSource(OrderStatus.class)
    void payAndShipEnforceTransitionsAndPreserveOrderDetails(OrderStatus initial) {
        LocalDateTime t = LocalDateTime.of(2026, 11, 23, 8, 0, 0, 321);
        Product p = new Product("P", "P", 13, 2, 3);
        OrderService service = new OrderService();
        for (boolean payment : new boolean[]{true, false}) {
            Order order = new Order("D", List.of(new CartItem(p, 2)), 26, 3, 7, 30, t, Region.REMOTE);
            order.setStatus(initial);
            OrderStatus expected = initial;
            if (payment && initial == OrderStatus.PENDING) {
                service.pay(order);
                expected = OrderStatus.PAID;
            } else if (!payment && initial == OrderStatus.PAID) {
                service.ship(order);
                expected = OrderStatus.SHIPPED;
            } else if (payment) {
                assertThrows(IllegalStateException.class, () -> service.pay(order));
            } else {
                assertThrows(IllegalStateException.class, () -> service.ship(order));
            }
            assertEquals(expected, order.getStatus());
            assertEquals("D", order.getId());
            assertEquals(t, order.getCreatedAt());
            assertEquals(Region.REMOTE, order.getRegion());
            assertEquals(26L, order.getSubtotal());
            assertEquals(3L, order.getDiscount());
            assertEquals(7L, order.getShipping());
            assertEquals(30L, order.getTotal());
            assertEquals(1, order.getItems().size());
            assertSame(p, order.getItems().get(0).getProduct());
            assertEquals(2, order.getItems().get(0).getQuantity());
            assertEquals(3, p.getStock());
        }
    }
}
