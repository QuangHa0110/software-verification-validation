package shop;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.*;
import org.junit.jupiter.params.provider.*;
import java.time.*;
import java.util.*;

public class P3_011Test {

    @Test
    void failedCartWritesPreserveEveryLineAndRespectValidationPrecedence() {
        Cart cart = new Cart();
        Product a = new Product(" A ", "A", 5, 2, 49);
        Product b = new Product("B", "B", 7, 3, 2);
        Product replacement = new Product(" A ", "Other", 30, 10, 3);
        Product absent = new Product("X", "X", 11, 1, 0);
        cart.addItem(a, 49);
        cart.addItem(b, 2);
        b.reduceStock(1);

        Runnable verify = () -> {
            List<CartItem> lines = cart.getItems();
            assertEquals(2, lines.size());
            assertSame(a, lines.get(0).getProduct());
            assertEquals(49, lines.get(0).getQuantity());
            assertSame(b, lines.get(1).getProduct());
            assertEquals(2, lines.get(1).getQuantity());
            assertEquals(259L, cart.getSubtotal());
            assertEquals(104, cart.getTotalWeightGrams());
            assertEquals(49, a.getStock());
            assertEquals(1, b.getStock());
            assertEquals(3, replacement.getStock());
            assertEquals(0, absent.getStock());
        };

        assertThrows(IllegalArgumentException.class, () -> cart.addItem(null, 1));
        verify.run();
        for (int qty : new int[]{0, -1}) {
            assertThrows(IllegalArgumentException.class, () -> cart.addItem(a, qty));
            verify.run();
        }
        assertThrows(IllegalArgumentException.class, () -> cart.addItem(replacement, 2));
        verify.run();
        assertThrows(IllegalArgumentException.class, () -> cart.addItem(absent, 51));
        verify.run();
        assertThrows(InsufficientStockException.class, () -> cart.addItem(replacement, 1));
        verify.run();
        assertThrows(InsufficientStockException.class, () -> cart.addItem(absent, 1));
        verify.run();
        for (String missing : Arrays.asList(null, "", " \t", "A", "b", "X")) {
            assertThrows(IllegalArgumentException.class, () -> cart.updateQuantity(missing, -1));
            verify.run();
            for (int qty : new int[]{0, 1, 51}) {
                assertThrows(NoSuchElementException.class, () -> cart.updateQuantity(missing, qty));
                verify.run();
            }
            assertThrows(NoSuchElementException.class, () -> cart.removeItem(missing));
            verify.run();
        }
        assertThrows(IllegalArgumentException.class, () -> cart.updateQuantity("B", -1));
        verify.run();
        assertThrows(IllegalArgumentException.class, () -> cart.updateQuantity("B", 51));
        verify.run();
        assertThrows(InsufficientStockException.class, () -> cart.updateQuantity("B", 2));
        verify.run();
        assertThrows(InsufficientStockException.class, () -> cart.updateQuantity(" A ", 50));
        verify.run();
        cart.updateQuantity("B", 0);
        assertEquals(1, cart.getItems().size());
        assertSame(a, cart.getItems().get(0).getProduct());
        assertEquals(49, cart.getItems().get(0).getQuantity());
        assertEquals(1, b.getStock());
    }
}
