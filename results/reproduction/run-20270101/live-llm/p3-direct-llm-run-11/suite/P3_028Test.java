package shop;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.*;
import org.junit.jupiter.params.provider.*;
import java.time.*;
import java.util.*;

public class P3_028Test {

    @ParameterizedTest
    @CsvSource({
        "false,0,0,0",
        "false,48,0,0",
        "true,0,0,514999",
        "true,24,-1,514999",
        "true,24,0,514999",
        "true,24,1,399999",
        "true,24,1000000000,399999"
    })
    void cancellationUsesExactDeadlineAndRestoresOriginalProductsOnce(
            boolean paid, long hours, long nanos, long expectedRefund) {
        LocalDateTime t = LocalDateTime.of(2026, 12, 31, 23, 59, 59, 345678901);
        Product a = new Product("A", "Old", 200_000, 200, 2);
        Product b = new Product("B", "B", 100_000, 600, 1);
        Product replacement = new Product("A", "New", 3, 4, 10);
        Coupon coupon = new Coupon("C", CouponType.FIXED, 1, 500_000, 0, t.toLocalDate());
        Cart cart = new Cart();
        cart.addItem(a, 2);
        cart.addItem(b, 1);
        OrderService service = new OrderService();
        Order order = service.placeOrder("D", cart, coupon, Region.INNER_CITY, t);
        if (paid) {
            service.pay(order);
        }
        assertEquals(0, a.getStock());
        assertEquals(0, b.getStock());
        a.restoreStock(3);
        b.restoreStock(4);
        cart.addItem(replacement, 1);
        cart.removeItem("B");

        LocalDateTime when = t.plusHours(hours).plusNanos(nanos);
        assertEquals(expectedRefund, service.cancelOrder(order, when));
        Runnable verify = () -> {
            assertEquals(OrderStatus.CANCELLED, order.getStatus());
            assertEquals(t, order.getCreatedAt());
            assertEquals(500_000L, order.getSubtotal());
            assertEquals(1L, order.getDiscount());
            assertEquals(15_000L, order.getShipping());
            assertEquals(514_999L, order.getTotal());
            assertEquals(5, a.getStock());
            assertEquals(5, b.getStock());
            assertEquals(10, replacement.getStock());
            List<CartItem> lines = order.getItems();
            assertEquals(2, lines.size());
            assertSame(a, lines.get(0).getProduct());
            assertEquals(2, lines.get(0).getQuantity());
            assertSame(b, lines.get(1).getProduct());
            assertEquals(1, lines.get(1).getQuantity());
            assertEquals(1, cart.getItems().size());
            assertSame(replacement, cart.getItems().get(0).getProduct());
            assertEquals(3, cart.getItems().get(0).getQuantity());
        };
        verify.run();
        assertThrows(IllegalStateException.class, () -> service.cancelOrder(order, when));
        verify.run();
    }
}
