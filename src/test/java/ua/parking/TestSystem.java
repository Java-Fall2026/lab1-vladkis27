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
        driverRepo = new GenericRepository<>("Driver", Driver::taxId);
    }

    @Test
    @DisplayName("add+findbyidentity")
    void testAddAndFind() {
        Driver driver = new Driver("123456", "Іван Іванов", "+380509318765");
        driverRepo.addIfAbsent(driver);

        Optional<Driver> found = driverRepo.findByIdentity("123456");
        assertTrue(found.isPresent());
        assertEquals(driver, found.get());
    }
    @Test
    @DisplayName("Missing identity")
    void findIdentityMissing() {
        Driver driver = new Driver("123456", "Іван Іванов", "+380509318765");
        driverRepo.addIfAbsent(driver);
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
        assertEquals(1, driverRepo.size());
    }
    @Test
    @DisplayName("Removing invalid data")
    void testRemove() {
        Driver driver = new Driver("123456", "Іван Іванов", "+380509318765");
        driverRepo.addIfAbsent(driver);
        assertTrue(driverRepo.removeByIdentity("123456"));
        assertEquals(0, driverRepo.size());
        assertFalse(driverRepo.removeByIdentity("123456"));
        assertThrows(IllegalArgumentException.class, () -> driverRepo.removeByIdentity(null));
    }
    @Test
    @DisplayName("ifAbsent test")
    void testIfAbsent() {
        Driver original = new Driver("777", "Original", "+380509314567");
        Driver duplicate = new Driver("777", "new", "+380509008765");
        assertTrue(driverRepo.addIfAbsent(original));
        assertFalse(driverRepo.addIfAbsent(duplicate));
        assertEquals(1, driverRepo.size());
    }
    @Test
    @DisplayName("constructor empty entityname test")
    void testConstructor() {
        assertThrows(IllegalArgumentException.class, () -> new GenericRepository<>(null, Driver::taxId));
    }
    @Test
    @DisplayName("constructor extractor null test")
    void testNullConstructor() {
        assertThrows(IllegalArgumentException.class, () -> new GenericRepository<>("Drivers", null));
    }
    @Test 
    @DisplayName("readd after deletion")
    void testReadd() {
        Driver driver = new Driver("123456", "Ivan", "+380509009311");
        driverRepo.add(driver);
        assertTrue(driverRepo.removeByIdentity("123456"));
        assertEquals(0, driverRepo.size());

        assertDoesNotThrow(() -> driverRepo.add(driver));
        assertEquals(1, driverRepo.size());
        assertTrue(driverRepo.findByIdentity("123456").isPresent());
    }
}
