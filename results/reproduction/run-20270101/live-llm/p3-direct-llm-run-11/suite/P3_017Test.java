package shop;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.*;
import org.junit.jupiter.params.provider.*;
import java.time.*;
import java.util.*;

public class P3_017Test {

    @Test
    void directOrderRejectsInvalidIdentityItemsTimeAndRegion() {
        LocalDateTime t = LocalDateTime.of(2026, 11, 23, 8, 0);
        Region r = Region.PROVINCE;
        Product p = new Product("P", "P", 10, 1, 0);
        CartItem item = new CartItem(p, 1);
        List<CartItem> lines = List.of(item);
        for (String id : Arrays.asList(null, "", " \t")) {
            assertThrows(IllegalArgumentException.class, () -> new Order(id, lines, 10, 0, 0, 10, t, r));
        }
        assertThrows(IllegalArgumentException.class, () -> new Order("D", null, 0, 0, 0, 0, t, r));
        assertThrows(IllegalArgumentException.class, () -> new Order("D", List.of(), 0, 0, 0, 0, t, r));
        List<CartItem> withNull = Arrays.asList(item, null);
        assertThrows(IllegalArgumentException.class, () -> new Order("D", withNull, 10, 0, 0, 10, t, r));
        assertThrows(IllegalArgumentException.class, () -> new Order("D", lines, 10, 0, 0, 10, null, r));
        assertThrows(IllegalArgumentException.class, () -> new Order("D", lines, 10, 0, 0, 10, t, null));
        assertEquals(0, p.getStock());
        assertEquals(2, withNull.size());
        assertSame(p, withNull.get(0).getProduct());
        assertNull(withNull.get(1));
    }
}
