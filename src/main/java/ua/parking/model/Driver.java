package ua.parking.model;
import jakarta.validation.constraints.*;
import java.util.Comparator;
public record Driver(
    @NotBlank(message = "taxId cant be empty")
    @Pattern(regexp = "^\\d{5,10}$", message = "taxId has to have from 5 to 10 symbols")
    String taxId, 
    
    @NotBlank(message = "Name cant be empty")
    @Size(min = 3, max = 100, message = "Name should have from 3 to 100 symbols")
    String FullName, 
    
    @NotBlank(message = "phone number cant be empty")
    @Pattern(regexp = "^\\+380\\d{9}$", message = "phone number has to be format +380xxxxxxxxx")
    String phone

) implements Comparable<Driver> {
    public Driver {
        taxId = taxId != null ? taxId.trim() : null;
        FullName = FullName != null ? FullName.trim() : null;
        phone = phone != null ? phone.trim() : null;
    }
    @Override 
    public int compareTo(Driver other) {
        return Comparator.comparing(Driver::taxId).thenComparing(Driver::FullName).thenComparing(Driver::phone).compare(this, other);
    }
}