package ua.parking;

import org.junit.jupiter.api.Test;

import ua.parking.exception.DuplicateIdentityException;
import ua.parking.model.Driver;
import ua.identity.GenericRepository;
import static org.junit.jupiter.api.Assertions.*;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
public class TestSystem {
    private GenericRepository<Driver> driverRepo;

    @BeforeEach
    void setup() {
        driverRepo = new GenericRepository<>(Driver::taxId, "Driver");
    }

    @Test
    @DisplayName("add+findbyidentity")
    void testAddAndFind() {
        Driver driver = new Driver("123456", "Іван Іванов", "+380509318765");
        driverRepo.add(driver);

        Optional<Driver> found = driverRepo.findByIdentity("123456");
        assertTrue(found.isPresent());
        assertEquals(driver, found.get());
    }
    @Test
    @DisplayName("Missing identity")
    void findIdentityMissing() {
        Driver driver = new Driver("123456", "Іван Іванов", "+380509318765");
        driverRepo.add(driver);
        Optional<Driver> found = driverRepo.findByIdentity("999999");
        assertTrue(found.isEmpty());
    }
    @Test
    @DisplayName("Add duplicate")
    void addDuplicates() {
        Driver driver = new Driver("123456", "Іван Іванов", "+380509318765");
        Driver driver2 = new Driver("123456", "Сергій Сергійович", "+380509318765");
        driverRepo.add(driver);
        assertThrows(DuplicateIdentityException.class, () -> driverRepo.add(driver2));
        assertEquals(1, driverRepo.findAll().size());
    }
    @Test
    @DisplayName("Removing invalid data")
    void testRemove() {
        Driver driver = new Driver("123456", "Іван Іванов", "+380509318765");
        driverRepo.add(driver);
        assertTrue(driverRepo.remove("123456"));
        assertEquals(0, driverRepo.findAll().size());
        assertFalse(driverRepo.remove("123456"));
        assertFalse(driverRepo.remove(null));
    }
}
