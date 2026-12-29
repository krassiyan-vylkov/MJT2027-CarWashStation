package bg.sofia.uni.fmi.mjt.carwash;

import bg.sofia.uni.fmi.mjt.carwash.controller.WashController;
import bg.sofia.uni.fmi.mjt.carwash.exception.UnsupportedVehicleException;
import bg.sofia.uni.fmi.mjt.carwash.plan.WashPlan;
import bg.sofia.uni.fmi.mjt.carwash.vehicle.Vehicle;
import bg.sofia.uni.fmi.mjt.carwash.washpackage.WashPackage;

import java.util.ArrayList;
import java.util.List;

public class CarWashStation {

    private final WashController controller;
    private final List<WashRequest> acceptedWashes;
    private int creditCents;

    public CarWashStation(int initialCreditCents, WashController controller) {
        if (initialCreditCents < 0) {
            throw new IllegalArgumentException("Initial credit must not be negative");
        }

        if (controller == null) {
            throw new IllegalArgumentException("Controller must not be null");
        }

        this.creditCents = initialCreditCents;
        this.controller = controller;
        this.acceptedWashes = new ArrayList<>();
    }

    public void addCredit(int amountCents) {
        if (amountCents <= 0) {
            throw new IllegalArgumentException("Added credit must be positive");
        }

        creditCents += amountCents;
    }

    public boolean requestWash(Vehicle vehicle, WashPackage washPackage) {
        if (vehicle == null || washPackage == null) {
            throw new IllegalArgumentException("Vehicle and wash package must not be null");
        }

        WashPlan washPlan;
        try {
            washPlan = washPackage.createPlan(vehicle);
        } catch (UnsupportedVehicleException exception) {
            return false;
        }

        if (!hasEnoughCreditBalance(washPlan)) {
            return false;
        }

        WashRequest washRequest = new WashRequest(vehicle, washPlan);

        if (!controller.submit(washRequest)) {
            return false;
        }

        chargeAndRecord(washPlan, washRequest);
        return true;
    }

    public int getCreditCents() {
        return creditCents;
    }

    public List<WashRequest> getAcceptedWashes() {
        return List.copyOf(acceptedWashes);
    }

    private void chargeAndRecord(WashPlan washPlan, WashRequest washRequest) {
        creditCents -= washPlan.priceCents();
        acceptedWashes.add(washRequest);
    }

    private boolean hasEnoughCreditBalance(WashPlan washPlan) {
        return creditCents >= washPlan.priceCents();
    }
}
