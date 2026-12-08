package ua.parking.model;

import ua.parking.util.ParkingUtils;
import java.util.Comparator;
public record Driver(String taxId, String FullName, String phone) implements Comparable<Driver> {
    public Driver {
        ParkingUtils.requireNotBlank(taxId, "Tax ID");
        ParkingUtils.requireNotBlank(FullName, "Full name");
        ParkingUtils.requireNotBlank(phone, "Phone");
    }
    @Override 
    public int compareTo(Driver other) {
        return Comparator.comparing(Driver::taxId).thenComparing(Driver::FullName).thenComparing(Driver::phone).compare(this, other);
    }
}