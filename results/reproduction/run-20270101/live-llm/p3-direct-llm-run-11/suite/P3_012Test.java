package shop;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.*;
import org.junit.jupiter.params.provider.*;
import java.time.*;
import java.util.*;

public class P3_012Test {

    @Test
    void discountValidatesArgumentsBeforeMissingCouponAndExpiryBeforeMinimum() {
        PricingService pricing = new PricingService();
        LocalDate end = LocalDate.of(2026, 11, 23);
        Coupon coupon = new Coupon("C", CouponType.FIXED, 2, 10, 0, end);
        assertThrows(IllegalArgumentException.class, () -> pricing.calculateDiscount(-1, null, end));
        assertThrows(IllegalArgumentException.class, () -> pricing.calculateDiscount(0, null, null));
        assertThrows(IllegalArgumentException.class, () -> pricing.calculateDiscount(10, coupon, null));
        assertEquals(0L, pricing.calculateDiscount(0, null, end));
        assertEquals(0L, pricing.calculateDiscount(10, null, end));
        assertThrows(CouponExpiredException.class, () -> pricing.calculateDiscount(9, coupon, end.plusDays(1)));
        assertThrows(CouponExpiredException.class, () -> pricing.calculateDiscount(10, coupon, end.plusDays(1)));
        assertThrows(CouponNotApplicableException.class, () -> pricing.calculateDiscount(9, coupon, end));
        assertEquals(2L, pricing.calculateDiscount(10, coupon, end));
        assertEquals(2L, pricing.calculateDiscount(11, coupon, end.minusDays(1)));
    }
}
