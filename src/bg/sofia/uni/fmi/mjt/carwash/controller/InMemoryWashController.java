package bg.sofia.uni.fmi.mjt.carwash.controller;

import bg.sofia.uni.fmi.mjt.carwash.WashRequest;
import bg.sofia.uni.fmi.mjt.carwash.exception.WashUnavailableException;
import bg.sofia.uni.fmi.mjt.carwash.plan.WashStep;

import java.util.ArrayList;
import java.util.List;

public class InMemoryWashController implements WashController {

    private int waterLitres;
    private int shampooMl;
    private int waxMl;
    private boolean operational = true;

    private final List<WashRequest> acceptedWashes = new ArrayList<>();

    public InMemoryWashController(WashSupplies initialSupplies) {
        if (initialSupplies == null) {
            throw new IllegalArgumentException("Initial supplies must not be null");
        }

        waterLitres = initialSupplies.waterLitres();
        shampooMl = initialSupplies.shampooMl();
        waxMl = initialSupplies.waxMl();
    }

    @Override
    public boolean submit(WashRequest request) {
        if (request == null) {
            throw new IllegalArgumentException("Request must not be null");
        }

        if (!operational) {
            throw new WashUnavailableException("Controller is not operational");
        }

        int requiredWater = 0;
        int requiredShampoo = 0;
        int requiredWax = 0;

        for (WashStep step : request.plan().steps()) {
            requiredWater += step.getWaterLitres();
            requiredShampoo += step.getShampooMl();
            requiredWax += step.getWaxMl();
        }

        if (waterLitres < requiredWater || shampooMl < requiredShampoo || waxMl < requiredWax) {
            return false;
        }

        waterLitres -= requiredWater;
        shampooMl -= requiredShampoo;
        waxMl -= requiredWax;
        acceptedWashes.add(request);
        return true;
    }

    public void refill(WashSupplies additionalSupplies) {
        if (additionalSupplies == null) {
            throw new IllegalArgumentException("Additional supplies must not be null");
        }

        waterLitres += additionalSupplies.waterLitres();
        shampooMl += additionalSupplies.shampooMl();
        waxMl += additionalSupplies.waxMl();
    }

    public void setOperational(boolean operational) {
        this.operational = operational;
    }

    public WashSupplies getSupplies() {
        return new WashSupplies(waterLitres, shampooMl, waxMl);
    }

    public List<WashRequest> getAcceptedWashes() {
        return List.copyOf(acceptedWashes);
    }

}
