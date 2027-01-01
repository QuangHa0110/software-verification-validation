package shop;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.*;
import org.junit.jupiter.params.provider.*;
import java.time.*;
import java.util.*;

public class P3_020Test {

    @Test
    void orderServiceValidatesDependenciesHeadersAndCartBeforeCallingCalculators() {
        assertThrows(IllegalArgumentException.class, () -> new OrderService(null, new ShippingCalculator()));
        assertThrows(IllegalArgumentException.class, () -> new OrderService(new PricingService(), null));
        OrderService service = new OrderService(new PricingService() {
            @Override
            public long calculateDiscount(long subtotal, Coupon coupon, LocalDate today) {
                throw new AssertionError();
            }
        }, new ShippingCalculator() {
            @Override
            public long calculate(Region region, int weightGrams, long orderValue) {
                throw new AssertionError();
            }
        });
        LocalDateTime t = LocalDateTime.of(2026, 11, 23, 8, 0);
        Cart empty = new Cart();
        Product p = new Product("P", "P", 1, 1, 1);
        Cart full = new Cart();
        full.addItem(p, 1);
        for (Cart cart : Arrays.asList(null, empty, full)) {
            for (String id : Arrays.asList(null, "", " \t\n")) {
                assertThrows(IllegalArgumentException.class, () -> service.placeOrder(id, cart, null, Region.SUBURB, t));
            }
            assertThrows(IllegalArgumentException.class, () -> service.placeOrder("D", cart, null, null, t));
            assertThrows(IllegalArgumentException.class, () -> service.placeOrder("D", cart, null, Region.SUBURB, null));
        }
        assertThrows(IllegalStateException.class, () -> service.placeOrder("D", null, null, Region.SUBURB, t));
        assertThrows(IllegalStateException.class, () -> service.placeOrder("D", empty, null, Region.SUBURB, t));
        assertTrue(empty.isEmpty());
        assertEquals(1, full.getItems().size());
        assertSame(p, full.getItems().get(0).getProduct());
        assertEquals(1, full.getItems().get(0).getQuantity());
        assertEquals(1, p.getStock());
    }
}
