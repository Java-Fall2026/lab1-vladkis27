package ua.storage;
import java.nio.file.Path;
public enum DataFormat {
    JSON,
    YAML;

    public static DataFormat fromPath(Path file) {
        if(file == null || file.getFileName() == null) {
            throw new IllegalArgumentException("Шлях до файлу не може бути порожнім");
        }
        String fileName = file.getFileName().toString().toLowerCase();
        int dotIndex = fileName.lastIndexOf('.');
        if(dotIndex == -1 || dotIndex == fileName.length() - 1) {
            throw new IllegalArgumentException("У файлу немає розширення");
        }
        String type = fileName.substring(dotIndex+1);
        return switch (type) {
            case "json" -> JSON;
            case "yaml" -> YAML;
            default -> throw new IllegalArgumentException("Невідоме розширення файлу ." + type);
        };
    } 
}