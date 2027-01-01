package shop;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.*;
import org.junit.jupiter.params.provider.*;
import java.time.*;
import java.util.*;

public class P3_024Test {

    @Test
    void repeatedOrderIdAndCouponCreateIndependentOrdersAtPostDiscountShippingThreshold() {
        LocalDateTime t = LocalDateTime.of(2026, 11, 23, 23, 59, 59, 123456789);
        Product product = new Product("P", "P", 250_000, 500, 6);
        Cart cart = new Cart();
        cart.addItem(product, 2);
        OrderService service = new OrderService();
        Coupon coupon = new Coupon("C", CouponType.FIXED, 1, 500_000, 0, t.toLocalDate());
        Order first = service.placeOrder("D", cart, coupon, Region.INNER_CITY, t);
        assertEquals(4, product.getStock());
        Order second = service.placeOrder("D", cart, coupon, Region.INNER_CITY, t);
        assertEquals(2, product.getStock());
        Order third = service.placeOrder("D", cart, null, Region.INNER_CITY, t);
        assertEquals(0, product.getStock());
        assertEquals(1, cart.getItems().size());
        assertSame(product, cart.getItems().get(0).getProduct());
        assertEquals(2, cart.getItems().get(0).getQuantity());
        cart.updateQuantity("P", 0);
        for (Order order : List.of(first, second, third)) {
            assertEquals("D", order.getId());
            assertEquals(500_000L, order.getSubtotal());
            assertEquals(t, order.getCreatedAt());
            assertEquals(Region.INNER_CITY, order.getRegion());
            assertEquals(OrderStatus.PENDING, order.getStatus());
            assertEquals(1, order.getItems().size());
            assertSame(product, order.getItems().get(0).getProduct());
            assertEquals(2, order.getItems().get(0).getQuantity());
        }
        for (Order order : List.of(first, second)) {
            assertEquals(1L, order.getDiscount());
            assertEquals(15_000L, order.getShipping());
            assertEquals(514_999L, order.getTotal());
        }
        assertEquals(0L, third.getDiscount());
        assertEquals(0L, third.getShipping());
        assertEquals(500_000L, third.getTotal());
        service.pay(first);
        assertEquals(OrderStatus.PENDING, second.getStatus());
        assertEquals(0L, service.cancelOrder(second, t));
        assertEquals(OrderStatus.PAID, first.getStatus());
        assertEquals(OrderStatus.PENDING, third.getStatus());
        assertEquals(2, product.getStock());
        assertTrue(cart.isEmpty());
    }
}
