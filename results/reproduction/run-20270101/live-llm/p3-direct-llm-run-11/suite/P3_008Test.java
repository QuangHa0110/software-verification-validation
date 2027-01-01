package shop;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.*;
import org.junit.jupiter.params.provider.*;
import java.time.*;
import java.util.*;

public class P3_008Test {

    @Test
    void cartsAreIndependentAndReturnToZeroAfterLastRemoval() {
        Cart cart = new Cart();
        Product product = new Product("P", "N", 1_000_000_000L, 17, 3);
        cart.addItem(product, 1);
        cart.addItem(product, 2);
        assertFalse(cart.isEmpty());
        assertEquals(3_000_000_000L, cart.getSubtotal());
        assertEquals(51, cart.getTotalWeightGrams());
        assertEquals(1, cart.getItems().size());
        assertEquals(3, cart.getItems().get(0).getQuantity());
        Cart independent = new Cart();
        assertTrue(independent.isEmpty());
        cart.removeItem("P");
        assertTrue(cart.isEmpty());
        assertTrue(cart.getItems().isEmpty());
        assertEquals(0L, cart.getSubtotal());
        assertEquals(0, cart.getTotalWeightGrams());
        assertEquals(3, product.getStock());
    }
}
