package prep.parkinglot.pricing;

import java.time.Instant;

public interface PricingStrategy {
    long calculateFee(Instant entryTime, Instant exitTime);
}
