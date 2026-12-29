package bg.sofia.uni.fmi.mjt.carwash.controller;

import bg.sofia.uni.fmi.mjt.carwash.WashRequest;
import bg.sofia.uni.fmi.mjt.carwash.exception.WashUnavailableException;
import bg.sofia.uni.fmi.mjt.carwash.plan.WashPlan;
import bg.sofia.uni.fmi.mjt.carwash.plan.WashStep;
import bg.sofia.uni.fmi.mjt.carwash.vehicle.Vehicle;
import bg.sofia.uni.fmi.mjt.carwash.vehicle.VehicleType;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertIterableEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class InMemoryWashControllerTest {
    private static final Vehicle CAR = new Vehicle("СВ6767СС", VehicleType.CAR);
    private static final int INITIAL_SUPPLIES_VALUE = 20;

    private static WashRequest request(WashStep... steps) {
        return new WashRequest(CAR, new WashPlan("TEST", 1000, List.of(steps)));
    }

    InMemoryWashController washController;

    @BeforeEach
    void setUp() {
        washController = new InMemoryWashController(new WashSupplies
                (INITIAL_SUPPLIES_VALUE, INITIAL_SUPPLIES_VALUE, INITIAL_SUPPLIES_VALUE));
    }

    @Test
    void testConstructorRejectsNullWashRequest() {
        assertThrows(IllegalArgumentException.class, () -> new InMemoryWashController(null),
                "Should throw when creating WashController with null WashSupplies");
    }

    @Test
    void testConstructorBuildsCorrectlyWithGivenSupplies() {
        WashSupplies supplies = new WashSupplies(INITIAL_SUPPLIES_VALUE, INITIAL_SUPPLIES_VALUE, INITIAL_SUPPLIES_VALUE);
        assertEquals(supplies, washController.getSupplies(),
                "Should create a washController with correctly assigned initial supplies");
    }

    @Test
    void testConstructorBuildsWithEmptyAcceptedWashes() {
        assertTrue(washController.getAcceptedWashes().isEmpty(),
                "Should create a washController with empty history");
    }

    @Test
    void testConstructorBuildsAnOperationalWashController() {
        assertTrue(washController.submit(request(WashStep.RINSE)), "Newly built WashController should be operational");
    }

    @Test
    void testSubmitRejectsNullRequest() {
        assertThrows(IllegalArgumentException.class, () -> washController.submit(null),
                "Should throw when submitting a null WashRequest to a WashController");
    }

    @Test
    void testSubmitWithNotOperationalWashControllerShouldRejectRequest() {
        washController.setOperational(false);
        assertThrows(WashUnavailableException.class, () -> washController.submit(request(WashStep.RINSE)),
                "A not operational WashController should throw when trying to submit a WashRequest");
    }

    @Test
    void testSubmitReturnsFalseWhenResourcesCantHandleRequest() {
        WashRequest request = request(WashStep.RINSE, WashStep.RINSE);
        WashSupplies initialSupplies = washController.getSupplies();

        assertFalse(washController.submit(request), "WashController should not accept a request that it cant handle");
        assertEquals(initialSupplies, washController.getSupplies(), "A request that wasnt accepted shouldnt consume resources");
        assertTrue(washController.getAcceptedWashes().isEmpty(), "A request that wasnt accepted shouldnt be added to AcceptedWashes");
    }

    @Test
    void testChangesCorrectlyInternalStateWhenItAcceptsRequest() {
        WashRequest request = request(WashStep.SHAMPOO);
        WashSupplies expectedSupplies = new WashSupplies(INITIAL_SUPPLIES_VALUE - WashStep.SHAMPOO.getWaterLitres(),
                INITIAL_SUPPLIES_VALUE - WashStep.SHAMPOO.getShampooMl(), INITIAL_SUPPLIES_VALUE - WashStep.SHAMPOO.getWaxMl());
        List<WashRequest> expectedAcceptedWashes = List.of(request);

        assertTrue(washController.submit(request), "WashController should accept a request that it can handle");
        assertEquals(expectedSupplies, washController.getSupplies());
        assertIterableEquals(expectedAcceptedWashes, washController.getAcceptedWashes(), "AcceptedWashes should be correctly updated with the new request");
    }

    @Test
    void testRefillRejectsNull() {
        assertThrows(IllegalArgumentException.class, () -> washController.refill(null),
                "Null refill should be rejected");
    }

    @Test
    void testRefillAddsToExistingSupplies() {
        WashSupplies extraSupplies = new WashSupplies(10, 10, 10);
        WashSupplies expectedSupplies = new WashSupplies(INITIAL_SUPPLIES_VALUE + 10,
                INITIAL_SUPPLIES_VALUE + 10, INITIAL_SUPPLIES_VALUE + 10);
        washController.refill(extraSupplies);

        assertEquals(expectedSupplies, washController.getSupplies(), "Refilling with new supplies should correctly change the supplies amount");
    }

    @Test
    void testAcceptedWashesSnapshotIsUnmodifiable() {
        washController.submit(request(WashStep.RINSE));

        List<WashRequest> snapshot = washController.getAcceptedWashes();

        assertThrows(UnsupportedOperationException.class, () -> snapshot.add(request(WashStep.DRY)),
                "History snapshot should be unmodifiable");
    }
}