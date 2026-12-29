package bg.sofia.uni.fmi.mjt.carwash.washpackage;

import bg.sofia.uni.fmi.mjt.carwash.exception.UnsupportedVehicleException;
import bg.sofia.uni.fmi.mjt.carwash.plan.WashPlan;
import bg.sofia.uni.fmi.mjt.carwash.plan.WashStep;
import bg.sofia.uni.fmi.mjt.carwash.vehicle.Vehicle;
import bg.sofia.uni.fmi.mjt.carwash.vehicle.VehicleType;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class BasicWashPackageTest {
    private static final Vehicle CAR = new Vehicle("CB6767СС", VehicleType.CAR);
    private static final Vehicle VAN = new Vehicle("CB6767СС", VehicleType.VAN);

    @Test
    void testCreatesCorrectBasicPlanForCar() {
        WashPlan plan = new BasicWashPackage().createPlan(CAR);

        assertEquals(new WashPlan("Basic", 600, List.of(WashStep.SHAMPOO, WashStep.RINSE)), plan,
                "Basic package should produce plan for a car based on specifications");
    }

    @Test
    void testRejectsNullVehicleInput() {
        assertThrows(IllegalArgumentException.class, () -> new BasicWashPackage().createPlan(null),
                "Should throw when creating a WashPackage with null Vehicle");
    }

    @Test
    void testRejectsUnsupportedVehicleType() {
        assertThrows(UnsupportedVehicleException.class, () -> new BasicWashPackage().createPlan(VAN),
                "Should throw when creating a WashPackage with unsupported Vehicle");
    }
}
