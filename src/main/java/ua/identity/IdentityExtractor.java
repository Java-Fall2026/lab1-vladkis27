package ua.identity;

@FunctionalInterface
public interface IdentityExtractor<T> {
    String identityOf(T item);
}
