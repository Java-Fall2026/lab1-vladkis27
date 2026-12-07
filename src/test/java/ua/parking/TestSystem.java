package ua.parking;

import org.junit.jupiter.api.Test;
import ua.parking.exception.DuplicateIdentityException;
import ua.parking.model.Driver;
import ua.parking.model.ZoneType;
import ua.identity.DriverRepository;
import ua.identity.ZoneRepository;
import ua.identity.GenericRepository;
import ua.identity.SortOrder;
import ua.parking.model.Zone;
import static org.junit.jupiter.api.Assertions.*;
import java.util.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
public class TestSystem {
    private DriverRepository driverRepo;
    private ZoneRepository zoneRepo;
    @BeforeEach
    void setup() {
        driverRepo = new DriverRepository();
        zoneRepo = new ZoneRepository();
    }

    @Test
    @DisplayName("Collection poryadok")
    void CollectionPoryadok() {
        Driver d1 = new Driver("33333", "Іван Іванов", "+380509318765");
        Driver d2 = new Driver("11111", "Сергій Сергійович", "+380509318745");
        Driver d3 = new Driver("22222", "Андрій Андрійович", "+380509318755");
        
        List<Driver> drivers = new ArrayList<>(List.of(d1, d2, d3));
        Collections.sort(drivers);
        assertEquals(List.of(d2, d3, d1), drivers);
    }
    @Test
    @DisplayName("Multilevel compare")
    void multiLevel() {
        Driver d1 = new Driver("33333", "Іван Іванов", "+380509318765");
        Driver d2 = new Driver("11111", "Іван Іванов", "+380509318765");
        Driver d3 = new Driver("22222", "Андрій Андрійович", "+380509318755");
        driverRepo.addAll(List.of(d1, d2, d3));
        List<Driver> drivers = driverRepo.findAllSortedByNameDesc();
        assertEquals(List.of(d3, d2, d1), drivers);
    }
    @Test 
    @DisplayName("findSortedByIdentityAsc=Desc.reversed")
    void findByAscDesc() {
        Driver d1 = new Driver("33333", "Іван Іванов", "+380509318765");
        Driver d2 = new Driver("11111", "Іван Іванов", "+380509318765");
        Driver d3 = new Driver("22222", "Андрій Андрійович", "+380509318755");
        driverRepo.addAll(List.of(d1, d2, d3));
        List<Driver> asc = driverRepo.findAllSortedByIdentity(SortOrder.ASC);
        List<Driver> desc = driverRepo.findAllSortedByIdentity(SortOrder.DESC);
        assertEquals(List.of(d2, d3, d1), asc);
        assertEquals(asc.reversed(), desc);
    }
    @Test 
    @DisplayName("Treeset comparator")
    void treeComp() {
        Set<Driver> driversByName = new TreeSet<>(Comparator.comparing(Driver::FullName));
        Driver d1 = new Driver("33333", "Іван Іванов", "+380509318765");
        Driver d2 = new Driver("11111", "Іван Іванов", "+380509318765");        driverRepo.add(d1);
        assertNotEquals(d1, d2);
        driversByName.add(d1);
        driversByName.add(d2);
        assertEquals(1, driversByName.size());
        assertTrue(driversByName.contains(d1));
    }
    @Test
    @DisplayName("Search by text containing")
    void searchByText() {
        Driver d1 = new Driver("33333", "Іван Іванов", "+380509318765");
        Driver d2 = new Driver("11111", "Сергій Сергійович", "+380509318765");
        Driver d3 = new Driver("22222", "Андрій Андрійович", "+380509318755");
        driverRepo.addAll(List.of(d1, d2, d3));
        List<Driver> found = driverRepo.findByNameContaining("йович");
        assertEquals(List.of(d2, d3), found);
    }
    @Test
    @DisplayName("Search by range")
    void searchByrange() {
        Driver d1 = new Driver("33333", "Іван Іванов", "+380509318765");
        Driver d2 = new Driver("11111", "Сергій Сергійович", "+380509318765");
        Driver d3 = new Driver("22222", "Андрій Андрійович", "+380509318755");
        driverRepo.addAll(List.of(d1, d2, d3));
        List<Driver> found = driverRepo.findByTaxIdRange("10000", "30000");
        assertEquals(List.of(d2, d3), found);
    }
    @Test
    @DisplayName("Double search")
    void doubleSearch() {
        Driver d1 = new Driver("33333", "Іван Іванов", "+380509318765");
        Driver d2 = new Driver("11111", "Сергій Сергійович", "+380509318765");
        Driver d3 = new Driver("22222", "Андрій Андрійович", "+380959318755");
        driverRepo.addAll(List.of(d1, d2, d3));
        List<Driver> found = driverRepo.findByNameAndPhone("йович", "+38050");
        assertEquals(List.of(d2), found);
    }
    @Test 
    @DisplayName("returnOptionalEmpty")
    void returnsOptEmpty() {
        Driver d1 = new Driver("33333", "Іван Іванов", "+380509318765");
        driverRepo.add(d1);
        Optional<Driver> found = driverRepo.findfirstByPhone("+380509999999");
        assertTrue(found.isEmpty());
    }
    @Test 
    @DisplayName("groupingBy")
    void grBy() {
        Driver d1 = new Driver("33333", "Іван Іванов", "+380959318765");
        Driver d2 = new Driver("11111", "Сергій Сергійович", "+380509318745");
        Driver d3 = new Driver("22222", "Андрій Андрійович", "+380509318755");
        
        driverRepo.addAll(List.of(d1, d2, d3));
        Map<String, List<Driver>> grouped = driverRepo.groupByPhonePrefix();
        assertEquals(2, grouped.size());
        assertEquals(2, grouped.get("+38050").size());
    }
    @Test 
    @DisplayName("Aggregation on empty collection")
    void aggr() {
        double maxRate = zoneRepo.getMaxHourRate();
        assertEquals(0.0, maxRate);
    }
}
