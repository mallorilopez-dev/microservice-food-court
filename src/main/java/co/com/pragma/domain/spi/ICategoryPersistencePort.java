package co.com.pragma.domain.spi;

public interface ICategoryPersistencePort {
    Long getCategoryIdByName(String name);
    Long getCategoryIdById(Long id);
}

