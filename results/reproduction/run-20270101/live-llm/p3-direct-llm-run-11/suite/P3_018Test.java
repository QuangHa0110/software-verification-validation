package shop;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.*;
import org.junit.jupiter.params.provider.*;
import java.time.*;
import java.util.*;

public class P3_018Test {

    @ParameterizedTest
    @CsvSource({"9,0,0,9", "11,0,0,11", "10,-1,0,11", "10,11,2,1", "10,0,-1,9", "10,3,5,11", "10,3,5,13"})
    void directOrderRejectsEachInconsistentAmount(long subtotal, long discount, long shipping, long total) {
        Product product = new Product("P", "P", 5, 2, 7);
        List<CartItem> items = new ArrayList<>(List.of(new CartItem(product, 2)));
        LocalDateTime t = LocalDateTime.of(2026, 11, 23, 8, 0);
        assertThrows(IllegalArgumentException.class,
                () -> new Order("D", items, subtotal, discount, shipping, total, t, Region.REMOTE));
        assertEquals(1, items.size());
        assertSame(product, items.get(0).getProduct());
        assertEquals(2, items.get(0).getQuantity());
        assertEquals(7, product.getStock());
    }
}
