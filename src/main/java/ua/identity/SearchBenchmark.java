package ua.identity;
import java.util.List;
import java.util.Optional;
import java.util.Arrays;
import ua.parking.model.Driver;
public class SearchBenchmark {

    public static void main(String[] args) {
        GenericRepository<Driver> repository = new GenericRepository<>("DriverBenchmark", Driver::taxId);
        for(int i = 1; i <= 100000; i++) {
            String id = String.format("ID-%06d", i);
            repository.add(new Driver(id, "Driver " + i, "+380509008000"));
        }
        List<Driver> listSnapshot = repository.findAll();
        String firstId = "ID-000001";
        String lastId = "ID-100000";
        String missingId = "ID-100002";
        for(int i = 0; i < 5; i++) {
            runMapBatch(repository, firstId);
            runMapBatch(repository, lastId);
            runMapBatch(repository, missingId);

            runListBatch(listSnapshot, Driver::taxId, firstId);
            runListBatch(listSnapshot, Driver::taxId, lastId);
            runListBatch(listSnapshot, Driver::taxId, missingId);
        }
        System.out.println("Search benchmark (100 000 об'єктів, медіана 1 пошуку в нс)");
        measureScenario("Перший елемент " + firstId, firstId, repository, listSnapshot, Driver::taxId);
        measureScenario("Останній елемент " + lastId, lastId, repository, listSnapshot, Driver::taxId);
        measureScenario("Відсутній елемент " + missingId, missingId, repository, listSnapshot, Driver::taxId);
    }
    private static void measureScenario(String title, String targetId, GenericRepository<Driver> repo, List<Driver> list, IdentityExtractor<Driver> extractor) {
        long[] mapTimes = new long[15];
        long[] listTimes = new long[15];
        for(int i = 0; i < 15; i++) {
            long startMap = System.nanoTime();
            runMapBatch(repo, targetId);
            mapTimes[i] = (System.nanoTime() - startMap) / 1000;

            long startList = System.nanoTime();
            runListBatch(list, extractor, targetId);
            listTimes[i] = (System.nanoTime() - startList) / 1000;
        }
        Arrays.sort(mapTimes);
        Arrays.sort(listTimes);
        long medianMap = mapTimes[7];
        long medianList = listTimes[7];
        System.out.printf("%-40s | Map: %10d нс | List: %10d нс%n", title, medianMap, medianList);
    }
    private static <E> Optional<E> linearSearch(
        List<E> items, String identity, IdentityExtractor<E> extractor) {
        for (E item : items) {
            if (identity.equals(extractor.identityOf(item))) {
                return Optional.of(item);
            }
        }
    return Optional.empty();
    }
    private static void runMapBatch(GenericRepository<Driver> repo, String id) {
        for(int i = 0; i < 1000; i++) {
            repo.findByIdentity(id);
        }
    }
    private static void runListBatch(List<Driver> list, IdentityExtractor<Driver> extractor, String id) {
        for(int i = 0; i < 1000; i++) {
            linearSearch(list, id, extractor);
        }
    }
}
