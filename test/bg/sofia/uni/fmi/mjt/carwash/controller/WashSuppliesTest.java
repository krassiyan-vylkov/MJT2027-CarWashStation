package bg.sofia.uni.fmi.mjt.carwash.controller;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertThrows;

class WashSuppliesTest {
    @Test
    void testConstructorRejectsNegativeInputs(){
        assertThrows(IllegalArgumentException.class, () -> new WashSupplies(-1,0,0),
                "Should throw when creating WashSupplies with negative water");
        assertThrows(IllegalArgumentException.class, () -> new WashSupplies(0, -1, 0),
                "Should throw when creating WashSupplies with negative shampoo");
        assertThrows(IllegalArgumentException.class, () -> new WashSupplies(0, 0, -1),
                "Should throw when creating WashSupplies with negative shampoo");
    }

}
