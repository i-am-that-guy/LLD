package prep.parkinglot.pricing;

import java.time.Duration;
import java.time.Instant;

public class HourlyPricingStrategy implements PricingStrategy {
    private final long hourlyRateInPaise;
    public HourlyPricingStrategy(long  hourlyRateInPaise) {
        this.hourlyRateInPaise = hourlyRateInPaise;
    }
    @Override
    public long calculateFee(Instant entryTime, Instant exitTime) {
        Duration duration = Duration.between(entryTime, exitTime);
        long hours = Math.ceilDiv(duration.toSeconds(), 3600);
        return hours * hourlyRateInPaise;
    }
}
