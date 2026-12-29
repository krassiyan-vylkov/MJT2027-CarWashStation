package bg.sofia.uni.fmi.mjt.carwash.plan;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertIterableEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class WashPlanTest {
    @Test
    void testConstructorRejectsNullOrBlankPackageName(){
        assertThrows(IllegalArgumentException.class, () -> new WashPlan(null, 1000, List.of(WashStep.DRY)),
                "Should throw when creating WashPlan with null packageName");
        assertThrows(IllegalArgumentException.class, () -> new WashPlan(" ", 1000, List.of(WashStep.DRY)),
                "Should throw when creating WashPlan with blank packageName");
    }

    @Test
    void testConstructorRejectsNonPositivePrice(){
        assertThrows(IllegalArgumentException.class, () -> new WashPlan("TEST", 0, List.of(WashStep.DRY)),
                "Should throw when creating WashPlan with non-positive price");
    }

    @Test
    void testConstructorRejectsNullOrEmptySteps(){
        assertThrows(IllegalArgumentException.class, () -> new WashPlan("TEST", 1000, null),
                "Should throw when creating WashPlan with null steps");
        assertThrows(IllegalArgumentException.class, () -> new WashPlan("TEST", 1000, List.of()),
                "Should throw when creating WashPlan with empty steps");
    }

    @Test
    void testConstructorRejectsStepsContainingNullStep(){
        assertThrows(IllegalArgumentException.class, () -> new WashPlan("TEST", 1000, Arrays.asList(WashStep.DRY, null, WashStep.SHAMPOO)),
                "Should throw when creating WashPlan with null steps");
    }

    @Test
    void testChangingInputStepsAfterConstructionDoesntModifyWashPlan() {
        List<WashStep> input = new ArrayList<>(List.of(WashStep.SHAMPOO));
        WashPlan plan = new WashPlan("TEST", 1000, input);

        input.add(WashStep.WAX);
        input.set(0, WashStep.DRY);

        assertIterableEquals(List.of(WashStep.SHAMPOO), plan.steps(),
                "Plan should keep its own copy of the input list");
    }

    @Test
    void testStepsAreUnmodifiable(){
        WashPlan plan = new WashPlan("TEST", 1000, new ArrayList<>(List.of(WashStep.RINSE)));

        assertThrows(UnsupportedOperationException.class, () -> plan.steps().add(WashStep.WAX),
                "Plan steps should be unmodifiable");
    }

    @Test
    void testWashPlanAllowsRepeatableSteps(){
        WashPlan plan = new WashPlan("TEST", 1000, List.of(WashStep.RINSE, WashStep.RINSE));
        assertIterableEquals(List.of(WashStep.RINSE, WashStep.RINSE), plan.steps());
    }
}
