package ua.parking;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import ua.identity.DriverRepository;
import ua.identity.ZoneRepository;
import ua.parking.model.Driver;
import ua.parking.model.Zone;
import ua.storage.DataLoader;
import ua.storage.FileStorage;
import ua.storage.LoadResult;
import ua.storage.RejectedRecord;

import java.io.InputStream;
import java.nio.file.Path;
import java.util.NoSuchElementException;
import java.util.Properties;

public class Main {

    private static final Logger log = LoggerFactory.getLogger(Main.class);

    public static void main(String[] args) throws Exception {
        Properties props = new Properties();
        try (InputStream is = Main.class.getClassLoader().getResourceAsStream("app.properties")) {
            if (is == null) {
                throw new IllegalStateException("Файл app.properties не знайдено");
            }
            props.load(is);
        }

        Path driversPath = getPath(props, "drivers.file");
        Path zonesPath = getPath(props, "zones.file");
        Path brokenPath = getPath(props, "broken.file");
        Path updatedDriversPath = getPath(props, "drivers.out.file");

        DriverRepository driverRepo = new DriverRepository();
        ZoneRepository zoneRepo = new ZoneRepository();

        DataLoader<Driver> driverLoader = new DataLoader<>(Driver.class);
        DataLoader<Zone> zoneLoader = new DataLoader<>(Zone.class);

        log.info("=== Loading drivers ===");
        LoadResult driversResult = driverLoader.load(driversPath, driverRepo);
        printSummary(driversPath, driversResult);

        log.info("=== Loading zones ===");
        LoadResult zonesResult = zoneLoader.load(zonesPath, zoneRepo);
        printSummary(zonesPath, zonesResult);

        log.info("=== broken.json loading ===");
        LoadResult brokenResult = driverLoader.load(brokenPath, driverRepo);
        printSummary(brokenPath, brokenResult);


        log.info("=== Repo update and save to file ===");
        Driver newDriver = new Driver("9876543210", "Новак Олександр Сергійович", "+380509876543");
        driverRepo.add(newDriver);
        log.info("Added new driver: {}. Total: {}", newDriver, driverRepo.findAll().size());

        FileStorage<Driver> driverStorage = new FileStorage<>(Driver.class);
        driverStorage.save(updatedDriversPath, driverRepo.findAll());
        log.info("Updated driver repo saved at {}", updatedDriversPath);

        
        log.info("=== Second download of saved file ===");
        DriverRepository reloadedRepo = new DriverRepository();
        LoadResult reloadResult = driverLoader.load(updatedDriversPath, reloadedRepo);
        printSummary(updatedDriversPath, reloadResult);
        log.info("Drivers ammount after loading: {}", reloadedRepo.findAll().size());
    }

    public static Path getPath(Properties props, String key) {
        String value = props.getProperty(key);
        if (value == null || value.isBlank()) {
            throw new NoSuchElementException("Відсутній ключ у app.properties: " + key);
        }
        return Path.of(value.trim());
    }

    private static void printSummary(Path file, LoadResult result) {
        log.info("Total for {}: read={}, added={}, vidhyleno={}",
                file, result.readCount(), result.addedCount(), result.rejected().size());
        for (RejectedRecord r : result.rejected()) {
            log.info("  -> Vidhyleno #{}: [{}] {}", r.recordNumber(), r.field(), r.message());
        }
    }
}