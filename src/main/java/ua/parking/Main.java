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
import java.util.List;
import java.time.LocalDateTime;

public class Main {
    private static final Logger log = LoggerFactory.getLogger(Main.class);
    public static void main(String[] args) {
       GenericRepository<Driver> driverRepo = new GenericRepository<>("Driver", Driver::taxId);
       GenericRepository<Zone> zoneRepo = new GenericRepository<>("Zone", Zone::getZoneCode);
       GenericRepository<ParkingTicket> ticketRepo = new GenericRepository<>("ParkingTicket", ParkingTicket::getVehiclePlate);
       Driver d1 = new Driver("123456", "Іван Іванов", "+380507985634");
       Driver d2 = new Driver("345678", "Сергій Сергієв", "+380505679812");
       Driver d3 = new Driver("234567", "Влад Владов", "+380504341122");
       Zone z1 = new Zone("Z-01", ZoneType.UNDERGROUND, 50.0);
       Zone z2 = new Zone("Z-VIP", ZoneType.VIP, 120.0);
       LocalDateTime now = LocalDateTime.now();
       ParkingTicket t1 = ParkingTicket.of("CE 1234 AA", z1, d1, now.minusHours(2), now);
       ParkingTicket t2 = ParkingTicket.of("CE 5555 AA", z2, d2, now.minusHours(1), now);
       driverRepo.add(d1);
       driverRepo.addIfAbsent(d2);
       driverRepo.add(d3);
       zoneRepo.addIfAbsent(z1);
       zoneRepo.addIfAbsent(z2);
       ticketRepo.addIfAbsent(t1);
       ticketRepo.addIfAbsent(t2);
       driverRepo.findByIdentity("123456").ifPresent(d -> System.out.println("Found driver " + d.FullName()));
       zoneRepo.findByIdentity("Z-01").ifPresent(d -> System.out.println("Found zone " + d.getZoneCode()));
       Driver d1duplicate = new Driver("123456", "Іван Іванов", "+380507985634");
       driverRepo.addIfAbsent(d1duplicate);
       try {
        driverRepo.add(d1duplicate);
       } catch (DuplicateIdentityException e) {
        System.out.println("Caught " + e.getMessage());
       }
       try {
        List<Driver> csvDrivers = DriverLoader.loadDrivers("data/Driverjavaaa.csv");
        for (Driver d : csvDrivers) {
            try {
                driverRepo.addIfAbsent(d);
            } catch(DuplicateIdentityException e) {
                System.out.println("Dublicate from csv " + e.getMessage());
            }
        }
        } catch (Exception e) {
            log.warn("File not loaded");
        }
       System.out.println(driverRepo.findAll());
       driverRepo.removeByIdentity("123456");
       System.out.println(driverRepo.findAll());
    }
}