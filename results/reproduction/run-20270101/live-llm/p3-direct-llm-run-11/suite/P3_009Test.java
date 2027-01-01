package shop;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.*;
import org.junit.jupiter.params.provider.*;
import java.time.*;
import java.util.*;

public class P3_009Test {

    @Test
    void mergingEqualIdsReplacesProductInPlaceAndPreservesEarlierSnapshot() {
        Cart cart = new Cart();
        Product first = new Product(" A ", "Old", 9, 2, 1);
        Product second = new Product(" a ", "Second", 7, 5, 3);
        Product replacement = new Product(new String(" A "), "New", 12, 11, 50);
        cart.addItem(first, 1);
        cart.addItem(second, 3);
        List<CartItem> before = cart.getItems();
        cart.addItem(replacement, 49);

        assertEquals(50, Cart.MAX_QTY_PER_ITEM);
        List<CartItem> merged = cart.getItems();
        assertEquals(2, merged.size());
        assertSame(replacement, merged.get(0).getProduct());
        assertEquals(50, merged.get(0).getQuantity());
        assertSame(second, merged.get(1).getProduct());
        assertEquals(3, merged.get(1).getQuantity());
        assertEquals(621L, cart.getSubtotal());
        assertEquals(565, cart.getTotalWeightGrams());

        cart.updateQuantity(new String(" A "), 1);
        assertSame(replacement, cart.getItems().get(0).getProduct());
        assertEquals(1, cart.getItems().get(0).getQuantity());
        assertEquals(33L, cart.getSubtotal());
        assertEquals(26, cart.getTotalWeightGrams());
        cart.updateQuantity(" A ", 50);
        cart.updateQuantity(" A ", 0);
        assertEquals(1, cart.getItems().size());
        assertSame(second, cart.getItems().get(0).getProduct());

        assertEquals(2, before.size());
        assertSame(first, before.get(0).getProduct());
        assertEquals(1, before.get(0).getQuantity());
        assertSame(second, before.get(1).getProduct());
        assertEquals(3, before.get(1).getQuantity());
        assertEquals(50, merged.get(0).getQuantity());
        assertEquals(1, first.getStock());
        assertEquals(3, second.getStock());
        assertEquals(50, replacement.getStock());
    }
}
