package bg.sofia.uni.fmi.mjt.carwash;

import bg.sofia.uni.fmi.mjt.carwash.controller.WashController;
import bg.sofia.uni.fmi.mjt.carwash.exception.WashUnavailableException;
import bg.sofia.uni.fmi.mjt.carwash.vehicle.Vehicle;
import bg.sofia.uni.fmi.mjt.carwash.vehicle.VehicleType;
import bg.sofia.uni.fmi.mjt.carwash.washpackage.BasicWashPackage;
import bg.sofia.uni.fmi.mjt.carwash.washpackage.WashPackage;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class CarWashStationTest {

    private final Vehicle car = new Vehicle("СВ6767СС", VehicleType.CAR);
    private final Vehicle van = new Vehicle("СВ6767СС", VehicleType.VAN);
    private final WashPackage basicPackage = new BasicWashPackage();
    private WashController controller;
    private CarWashStation station;

    @BeforeEach
    void setUp() {
        controller = mock(WashController.class);
        station = new CarWashStation(1000, controller);
    }

    @Test
    void testConstructorRejectsNegativeCredit() {
        assertThrows(IllegalArgumentException.class, () -> new CarWashStation(-1, controller),
                "Should throw when creating a CarWashStation with negative credit");
    }

    @Test
    void testConstructorRejectsNullController() {
        assertThrows(IllegalArgumentException.class, () -> new CarWashStation(100, null),
                "Should throw when creating a CarWashStation with null WashController");
    }

    @Test
    void testAddCreditCorrectlyIncreasesCredit() {
        station.addCredit(500);

        assertEquals(1500, station.getCreditCents(), "Credit should be correctly added");
    }

    @Test
    void testAddCreditRejectsNonPositiveCredit() {
        assertThrows(IllegalArgumentException.class, () -> station.addCredit(0),
                "Should throw when trying to add non-positive credit");
    }

    @Test
    void testRequestWashRejectsNullVehicle() {
        assertThrows(IllegalArgumentException.class, () -> station.requestWash(null, basicPackage),
                "Requesting a wash should throw with a null Vehicle");
    }

    @Test
    void testRequestWashRejectsNullPackage() {
        assertThrows(IllegalArgumentException.class, () -> station.requestWash(car, null),
                "Requesting a wash should throw with a null washPackage");
    }

    @Test
    void testRequestWashReturnsTrueWithAcceptedWash() {
        when(controller.submit(any())).thenReturn(true);

        assertTrue(station.requestWash(car, basicPackage), "Should return true when accepted wash");
    }

    @Test
    void testRequestWashCorrectlyChargesCredit() {
        when(controller.submit(any())).thenReturn(true);

        station.requestWash(car, basicPackage);

        assertEquals(400, station.getCreditCents(), "Should correctly charge the price for the basicPackage");
    }

    @Test
    void testRequestWashCorrectlyAddsToHistory() {
        when(controller.submit(any())).thenReturn(true);
        WashRequest expectedRequest = new WashRequest(car, basicPackage.createPlan(car));

        station.requestWash(car, basicPackage);

        assertEquals(List.of(expectedRequest), station.getAcceptedWashes(),
                "History should be properly updated with the new accepted WashRequest");
    }

    @Test
    void testRequestWashWithUnsupportedVehicleReturnsFalse() {
        assertFalse(station.requestWash(van, basicPackage), "Van cannot use the Basic package");
    }

    @Test
    void testRequestWashWithoutEnoughCreditReturnsFalse() {
        CarWashStation poorStation = new CarWashStation(100, controller);

        assertFalse(poorStation.requestWash(car, basicPackage), "100 cents is not enough for 600");
    }

    @Test
    void testRequestWashReturnsFalseAndKeepsCreditWhenRefusingWash() {
        when(controller.submit(any())).thenReturn(false);

        assertFalse(station.requestWash(car, basicPackage), "Should return false when refusing a wash");
        assertEquals(1000, station.getCreditCents(), "Credit should not change when refusing a wash");
    }

    @Test
    void testRequestWashThrowsControllerExceptionWhenIssueWithController() {
        when(controller.submit(any())).thenThrow(new WashUnavailableException("Controller is down"));

        assertThrows(WashUnavailableException.class, () -> station.requestWash(car, basicPackage),
                "Should throw when there is issue with the controller");
    }

    @Test
    void testControllerExceptionAfterEarlierWashKeepsCredit() {
        station.addCredit(1000);
        when(controller.submit(any()))
                .thenReturn(true)
                .thenThrow(new WashUnavailableException("down"));

        station.requestWash(car, basicPackage);
        assertThrows(WashUnavailableException.class, () -> station.requestWash(car, basicPackage));

        assertEquals(1400, station.getCreditCents(), "Only the first wash should be charged");
    }
}