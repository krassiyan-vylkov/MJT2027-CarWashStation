package bg.sofia.uni.fmi.mjt.carwash;

import bg.sofia.uni.fmi.mjt.carwash.plan.WashPlan;
import bg.sofia.uni.fmi.mjt.carwash.plan.WashStep;
import bg.sofia.uni.fmi.mjt.carwash.vehicle.Vehicle;
import bg.sofia.uni.fmi.mjt.carwash.vehicle.VehicleType;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;

class WashRequestTest {

    private static final Vehicle CAR = new Vehicle("CB6767СС", VehicleType.CAR);
    private static final WashPlan PLAN = new WashPlan("TEST", 1000, List.of(WashStep.DRY));

    @Test
    void testConstructorRejectsNullVehicleOrPlan() {
        assertThrows(IllegalArgumentException.class, () -> new WashRequest(null, PLAN),
                "Should throw when creating WashRequest with null vehicle");
        assertThrows(IllegalArgumentException.class, () -> new WashRequest(CAR, null),
                "Should throw when creating WasRequest with null plan");
    }
}
