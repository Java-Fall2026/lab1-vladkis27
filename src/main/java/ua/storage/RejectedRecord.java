package ua.storage;

public record RejectedRecord(int recordNumber, String field, String message) {
}