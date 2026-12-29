package bg.sofia.uni.fmi.mjt.carwash.vehicle;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertThrows;

class VehicleTest {
    @Test
    void testConstructorRejectsNullAndBlankRegistrationNumber() {
        assertThrows(IllegalArgumentException.class, () -> new Vehicle(null, VehicleType.CAR),
                "Should throw when creating Vehicle with null registrationNumber");
        assertThrows(IllegalArgumentException.class, () -> new Vehicle(" ", VehicleType.CAR),
                "Should throw when creating Vehicle with blank registrationNumber");
    }

    @Test
    void testConstructorRejectsNullVehicleType() {
        assertThrows(IllegalArgumentException.class, () -> new Vehicle("CB6767СС", null),
                "Should throw when creating Vehicle with null type");
    }

}
