package com.flakehunter;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
public class OrderServiceTest {
    OrderService service = new OrderService();

    @Test
    void testCalculateTotal() {
        assertEquals(600.0, service.calculateTotal(200, 3));
    }

    @Test
    void testFreeDeliveryEligible() {
        assertTrue(service.isEligibleForFreeDelivery(500));
    }

    @Test
    void testFreeDeliveryNotEligible() {
        assertFalse(service.isEligibleForFreeDelivery(300));
    }

    @Test
    void testNegativePrice() {
        assertThrows(IllegalArgumentException.class,
                () -> service.calculateTotal(-100, 2));
    }

    @Test
    void testNegativeQuantity() {
        assertThrows(IllegalArgumentException.class,
                () -> service.calculateTotal(100, -2));
    }
}
