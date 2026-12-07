package ua.parking;

import ua.identity.GenericRepository;
import ua.parking.exception.DuplicateIdentityException;
import ua.parking.model.Driver;
import ua.parking.model.Zone;
import ua.parking.model.ParkingTicket;
import ua.parking.util.DriverLoader;
import ua.parking.model.ZoneType;
import org.slf4j.LoggerFactory;
import org.slf4j.Logger;

import java.util.Comparator;
import java.util.List;
import java.util.Set;
import java.util.TreeSet;
import java.time.LocalDateTime;

public class Main {
    private static final Logger log = LoggerFactory.getLogger(Main.class);
    public static void main(String[] args) {
        // TREESET
       Set<Driver> driversById = new TreeSet<>(Comparator.comparing(Driver::taxId));
       driversById.add(new Driver("111111", "Ivan Ivanov", "+380509004567"));
       driversById.add(new Driver("111111", "Sergiy Sergiyov", "+380951007654"));
       System.out.println("Added 2 drivers with the same taxid. TreesetSize: " + driversById.size());
       System.out.println("Drivers: " + driversById);

      
    }
}