package shop;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.*;
import org.junit.jupiter.params.provider.*;
import java.time.*;
import java.util.*;

public class P3_019Test {

    @Test
    void directOrderFreezesSourceLinesAndStatusSetterOnlyChangesStatus() {
        Product a = new Product("A", "A", 3, 1, 0);
        Product b = new Product("B", "B", 5, 1, 1);
        List<CartItem> source = new ArrayList<>(List.of(new CartItem(b, 3), new CartItem(a, 2)));
        LocalDateTime t = LocalDateTime.of(2026, 11, 23, 8, 0, 17, 123456789);
        Order order = new Order(" D ", source, 21, 21, 7, 7, t, Region.REMOTE);
        assertEquals(OrderStatus.PENDING, order.getStatus());
        List<CartItem> snapshot = order.getItems();
        source.clear();
        Iterator<CartItem> iterator = snapshot.iterator();
        iterator.next();
        assertThrows(UnsupportedOperationException.class, iterator::remove);
        assertThrows(UnsupportedOperationException.class, () -> snapshot.add(new CartItem(a, 1)));
        assertThrows(UnsupportedOperationException.class, () -> snapshot.set(0, new CartItem(b, 1)));
        assertThrows(UnsupportedOperationException.class, () -> snapshot.remove(0));
        assertThrows(UnsupportedOperationException.class, snapshot::clear);

        for (OrderStatus status : new OrderStatus[]{OrderStatus.CANCELLED, OrderStatus.SHIPPED,
                OrderStatus.PENDING, OrderStatus.PAID, OrderStatus.PAID}) {
            order.setStatus(status);
            assertEquals(status, order.getStatus());
            assertThrows(IllegalArgumentException.class, () -> order.setStatus(null));
            assertEquals(status, order.getStatus());
            assertEquals(" D ", order.getId());
            assertEquals(21L, order.getSubtotal());
            assertEquals(21L, order.getDiscount());
            assertEquals(7L, order.getShipping());
            assertEquals(7L, order.getTotal());
            assertEquals(t, order.getCreatedAt());
            assertEquals(Region.REMOTE, order.getRegion());
            List<CartItem> lines = order.getItems();
            assertEquals(2, lines.size());
            assertSame(b, lines.get(0).getProduct());
            assertEquals(3, lines.get(0).getQuantity());
            assertSame(a, lines.get(1).getProduct());
            assertEquals(2, lines.get(1).getQuantity());
            assertEquals(0, a.getStock());
            assertEquals(1, b.getStock());
        }
    }
}
