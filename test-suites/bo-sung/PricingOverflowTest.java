package shop;

import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;

class PricingOverflowTest {
    private static final LocalDate TODAY = LocalDate.of(2026, 11, 23);
    private final PricingService pricing = new PricingService();

    // pricing.md, steps 5 and 7: floor(subtotal * percent / 100), then apply the cap.
    @Test
    void discountAtLargestSubtotalWithRepresentableIntermediateProduct() {
        long subtotal = Long.MAX_VALUE / 2;
        assertEquals(92_233_720_368_547_758L,
                pricing.calculateDiscount(subtotal, twoPercentCoupon(0), TODAY));
    }

    @Test
    void discountJustBeyondIntermediateMultiplicationLimit() {
        long subtotal = Long.MAX_VALUE / 2 + 1;
        assertEquals(92_233_720_368_547_758L,
                pricing.calculateDiscount(subtotal, twoPercentCoupon(0), TODAY));
    }

    @Test
    void cappedDiscountStillUsesCapBeyondIntermediateMultiplicationLimit() {
        long subtotal = Long.MAX_VALUE / 2 + 1;
        assertEquals(10_000L,
                pricing.calculateDiscount(subtotal, twoPercentCoupon(10_000), TODAY));
    }

    private static Coupon twoPercentCoupon(long cap) {
        return new Coupon("PERCENT2", CouponType.PERCENT, 2, 0, cap, TODAY);
    }
}
