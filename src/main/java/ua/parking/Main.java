package ua.parking;

import ua.identity.DriverRepository;
import ua.identity.ZoneRepository;
import ua.parking.model.Driver;
import ua.parking.model.Zone;
import ua.parking.model.ZoneType;
import ua.identity.SortOrder;
import java.util.Comparator;
import java.util.Set;
import java.util.TreeSet;

public class Main {
    public static void main(String[] args) {
        // TREESET
       Set<Driver> driversById = new TreeSet<>(Comparator.comparing(Driver::taxId));
       driversById.add(new Driver("111111", "Sergiy Sergiyov", "+380951007654"));
       driversById.add(new Driver("111111", "Ivan Ivanov", "+380509004567"));
       driversById.add(new Driver("222222", "Sergiy Sergiyov", "+380951007654"));

       System.out.println("Added 2 drivers with the same taxid and 1 unique. TreesetSize: " + driversById.size());
       System.out.println("Drivers: " + driversById);

      System.out.println("Наповнення репозиторіїв");
      DriverRepository driverRepo = new DriverRepository();
        driverRepo.add(new Driver("303030", "Бондаренко Тарас", "+380501234567"));
        driverRepo.add(new Driver("101010", "Андрієнко Олена", "+380671234567"));
        driverRepo.add(new Driver("404040", "Коваленко Іван", "+380509876543"));
        driverRepo.add(new Driver("202020", "Андрієнко Олена", "+380931112233"));

        ZoneRepository zoneRepo = new ZoneRepository();
        zoneRepo.add(new Zone("Z-03", ZoneType.VIP, 80.0));
        zoneRepo.add(new Zone("Z-01", ZoneType.UNDERGROUND, 25.0));
        zoneRepo.add(new Zone("Z-04", ZoneType.VIP, 60.0));
        zoneRepo.add(new Zone("Z-02", ZoneType.OVERGROUND, 35.0));

        System.out.println("Природний порядок");
        driverRepo.stream().sorted().forEach(d -> System.out.println(" - " + d));
        zoneRepo.stream().sorted().forEach(z -> System.out.println(" - " + z));

        System.out.println("Сортування за піб(в обратному порядку)");
        driverRepo.findAllSortedByNameDesc().forEach(d -> System.out.println(" - " + d));
        System.out.println("Зони за тарифом(спадання)");
        zoneRepo.findAllSortedByRateDesc().forEach(z -> System.out.println(" - " + z));
        
        System.out.println("Сортування за identity в оба боки");
        System.out.println("ASC");
        driverRepo.findAllSortedByIdentity(SortOrder.ASC).forEach(d -> System.out.println(" - " + d));
        System.out.println("DESC");
        driverRepo.findAllSortedByIdentity(SortOrder.DESC).forEach(d -> System.out.println(" - " + d));

        System.out.println("Сума рейтів усіх зон: " + zoneRepo.getTotalRate());
        System.out.println("MaxHourRate: " + zoneRepo.getMaxHourRate());
        System.out.println("countByType: " + zoneRepo.countByType());
        System.out.println("groupByType: " + zoneRepo.groupByType());
        System.out.println("getUniqueZoneTypes: " + zoneRepo.getUniqueZoneTypes());
        System.out.println("first by type vip: " + zoneRepo.findFirstByType(ZoneType.VIP));
        System.out.println("findByType and max rate(VIP, 70): " + zoneRepo.findByTypeAndMaxRate(ZoneType.VIP, 70));
        System.out.println("findByRateRange(80-100): " + zoneRepo.findByRateRange(80, 100));
        System.out.println("findByZoneCode('Z-0'): " + zoneRepo.findByZoneCode("Z-0"));


        System.out.println("findByNameContaining('Андрієнко'): " + driverRepo.findByNameContaining("Андрієнко"));
        System.out.println("findByTaxIdRange('150000', '350000'): " + driverRepo.findByTaxIdRange("150000", "350000"));
        System.out.println("findByNameAndPhone('Іван', '+38050'): " + driverRepo.findByNameAndPhone("Іван", "+38050"));
        System.out.println("getUniquePhonePrefixes (map+distinct): " + driverRepo.getUniquePhonePrefixes());
        System.out.println("groupByPhonePrefix: " + driverRepo.groupByPhonePrefix());
        System.out.println("countByPhonePrefix: " + driverRepo.countByPhonePrefix());
        System.out.println("getTotalTaxIdLength: " + driverRepo.getTotalTaxIdLength());

        System.out.println("\nПовторне використання Stream:");
        var driverStream = driverRepo.stream();
        System.out.println("Перший прохід: " + driverStream.count());
        try {
            System.out.println("Другий прохід: " + driverStream.toList());
        } catch (IllegalStateException e) {
            System.out.println(e.getClass().getSimpleName() + " (" + e.getMessage() + ")");
        }
    }
}