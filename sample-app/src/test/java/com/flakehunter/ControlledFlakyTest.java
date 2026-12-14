package com.flakehunter;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class ControlledFlakyTest {

    @Test
    void testPaymentGatewayResponse() {

        boolean simulatedFailure =
                Boolean.getBoolean("flakehunter.demo.fail");

        assertFalse(
                simulatedFailure,
                "Simulated intermittent payment gateway failure"
        );
    }
}
