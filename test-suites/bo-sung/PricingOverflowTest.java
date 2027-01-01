package shop;

import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;

class PricingOverflowTest {
    private static final LocalDate TODAY = LocalDate.of(2026, 11, 23);
    private static final long PERCENT = 16;
    private static final long MULTIPLICATION_LIMIT = Long.MAX_VALUE / PERCENT;
    private final PricingService pricing = new PricingService();

    // pricing.md, steps 5 and 7: floor(subtotal * percent / 100), then apply the cap.
    @Test
    void discountAtLargestSubtotalWithRepresentableIntermediateProduct() {
        // The fractional hundreds contribute to the result, so division cannot come first.
        assertEquals(92_233_720_368_547_757L,
                pricing.calculateDiscount(MULTIPLICATION_LIMIT, percentCoupon(0), TODAY));
    }

    @Test
    void discountJustBeyondIntermediateMultiplicationLimit() {
        assertEquals(92_233_720_368_547_758L,
                pricing.calculateDiscount(MULTIPLICATION_LIMIT + 1, percentCoupon(0), TODAY));
    }

    @Test
    void cappedDiscountStillUsesCapBeyondIntermediateMultiplicationLimit() {
        assertEquals(10_000L,
                pricing.calculateDiscount(MULTIPLICATION_LIMIT + 1, percentCoupon(10_000), TODAY));
    }

    private static Coupon percentCoupon(long cap) {
        return new Coupon("PERCENT16", CouponType.PERCENT, PERCENT, 0, cap, TODAY);
    }
}
