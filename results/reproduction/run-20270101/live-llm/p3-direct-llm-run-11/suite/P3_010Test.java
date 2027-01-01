package shop;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.*;
import org.junit.jupiter.params.provider.*;
import java.time.*;
import java.util.*;

public class P3_010Test {

    @Test
    void removingMiddleLineAndReaddingAppendsItAndLeavesSnapshotReadOnly() {
        Cart cart = new Cart();
        Product a = new Product("A", "A", 1, 1, 3);
        Product b = new Product("B", "B", 2, 2, 3);
        Product c = new Product("C", "C", 3, 3, 3);
        cart.addItem(a, 1);
        cart.addItem(b, 2);
        cart.addItem(c, 3);
        List<CartItem> snapshot = cart.getItems();
        Iterator<CartItem> iterator = snapshot.iterator();
        iterator.next();
        assertThrows(UnsupportedOperationException.class, iterator::remove);
        assertThrows(UnsupportedOperationException.class, () -> snapshot.remove(1));
        assertThrows(UnsupportedOperationException.class, () -> snapshot.set(0, snapshot.get(2)));
        assertThrows(UnsupportedOperationException.class, () -> snapshot.add(snapshot.get(0)));
        assertThrows(UnsupportedOperationException.class, snapshot::clear);

        cart.removeItem("B");
        cart.addItem(b, 1);
        List<CartItem> current = cart.getItems();
        assertEquals(3, current.size());
        assertEquals(3, snapshot.size());
        Product[] currentOrder = {a, c, b};
        Product[] originalOrder = {a, b, c};
        int[] quantities = {1, 3, 1};
        for (int i = 0; i < 3; i++) {
            assertSame(currentOrder[i], current.get(i).getProduct());
            assertEquals(quantities[i], current.get(i).getQuantity());
            assertSame(originalOrder[i], snapshot.get(i).getProduct());
            assertEquals(i + 1, snapshot.get(i).getQuantity());
            assertEquals(3, originalOrder[i].getStock());
        }
    }
}
