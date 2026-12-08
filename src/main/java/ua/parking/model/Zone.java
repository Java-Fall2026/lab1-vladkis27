package ua.parking.model;

import java.util.Comparator;
import java.util.Objects;
import jakarta.validation.constraints.*;
import ua.parking.validation.ValidZonePricing;
import ua.common.BaseEntity;

@ValidZonePricing
public class Zone extends BaseEntity implements Comparable<Zone> {
    @NotBlank(message = "Zone code cant be empty")
    @Size(min = 2, max = 10, message = "Zone code should have from 2 to 10 symbols")
    @Pattern(regexp = "^[A-Z]-\\d{2,3}$", message = "Code has to be format 'Z-01'")
    private String zoneCode;
    
    @NotNull(message = "Type is necessary")
    private ZoneType type;

    @Positive(message = "Rate per hour has to be over 0")
    private double ratePerHour;


    protected Zone() {
        super();
    }
    public Zone(String zoneCode, ZoneType type, double ratePerHour) {
        super();
        this.zoneCode = zoneCode;
        this.type = type;
        this.ratePerHour = ratePerHour;
    }

    public final void setRatePerHour(double ratePerHour) {
        this.ratePerHour = ratePerHour;
    }
    public String getZoneCode() { return zoneCode; }
    public ZoneType getType() { return type; }
    public double getRatePerHour() { return ratePerHour; }
    
    public boolean equals(Object o) {
        if(this == o) return true;
        if(o == null || getClass() != o.getClass()) { return false; }
        Zone zone = (Zone) o;
        return Objects.equals(zoneCode, zone.zoneCode);
    }
    public int hashCode() {
        return Objects.hash(zoneCode);
    }
    public String toString() {
        return "Zone{" + zoneCode + "}, type=" + type + ", ratePerHour=" + ratePerHour + ". Created at: " + createdAt;
    }
    @Override
    public int compareTo(Zone other) {
        return Comparator.comparing(Zone::getZoneCode).compare(this, other);
    }
}
