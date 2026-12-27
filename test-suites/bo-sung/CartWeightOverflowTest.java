package shop;

import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;

/*
 * Bộ test bổ sung cho lỗ hổng tràn số nguyên ở Cart.getTotalWeightGrams().
 *
 * Oracle lấy từ đặc tả:
 *   - shipping.md bước 2: weightGrams > 20000 → IllegalArgumentException.
 *   - order.md bước 4: phí vận chuyển tính trên cart.getTotalWeightGrams().
 *   - order.md bước 6: đặt đơn lỗi thì không sản phẩm nào bị trừ tồn.
 *
 * Lỗi: weight * quantity được tính bằng int nên tràn. Ví dụ 1_431_655_766 g × 3 = 4_294_967_298 g,
 * tràn thành 2 g, vượt qua kiểm tra 20000 g và đơn được đặt với phí 2 g.
 *
 * Ghi chú: test 1 và 2 hiện FAIL trên mã nguồn hiện tại (đó là mục đích). Test 3 là đối chứng, phải PASS.
 */
class CartWeightOverflowTest {
    private static final LocalDateTime T = LocalDateTime.of(2026, 11, 23, 8, 0);

    @Test
    void overflowedTotalWeightMustNotBypassShippingLimit() {
        // Thực tế: 3 × 1_431_655_766 g = 4_294_967_298 g > 20000 g → phải bị từ chối.
        Product heavy = new Product("H", "May nang", 1_000, 1_431_655_766, 10);
        Cart cart = new Cart();
        cart.addItem(heavy, 3);

        assertThrows(IllegalArgumentException.class,
                () -> new OrderService().placeOrder("O1", cart, null, Region.REMOTE, T));
    }

    @Test
    void rejectedOverweightOrderLeavesStockAndCartUntouched() {
        // Đơn bị từ chối (bước 6): tồn 10 giữ nguyên, giỏ vẫn 1 dòng × 3.
        Product heavy = new Product("H", "May nang", 1_000, 1_431_655_766, 10);
        Cart cart = new Cart();
        cart.addItem(heavy, 3);

        assertThrows(IllegalArgumentException.class,
                () -> new OrderService().placeOrder("O2", cart, null, Region.REMOTE, T));

        assertEquals(10, heavy.getStock());
        assertEquals(1, cart.getItems().size());
        assertEquals(3, cart.getItems().get(0).getQuantity());
    }

    @Test
    void exactly20000GramsStillShipsWithCorrectFee() {
        // Đối chứng: 10000 g × 2 = 20000 g không tràn, đúng ngưỡng → vẫn đặt được.
        // REMOTE: 55000 + 38 khối × 2000 = 131000; hàng 2000 → tổng 133000.
        Product p = new Product("P", "Hang nang vua", 1_000, 10_000, 10);
        Cart cart = new Cart();
        cart.addItem(p, 2);

        Order order = new OrderService().placeOrder("O3", cart, null, Region.REMOTE, T);

        assertEquals(131_000L, order.getShipping());
        assertEquals(133_000L, order.getTotal());
    }
}
