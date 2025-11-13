package co.com.pragma.domain.model.pagination;

import java.util.List;
import java.util.function.Function;
import java.util.stream.Collectors;

public class PaginationResponse<T> {

    private List<T> content;

    private int totalPages;
    private long totalElements;
    private int size;
    private int number;

    public PaginationResponse() {
    }

    public PaginationResponse(List<T> content, int number, int size, long totalElements) {
        this.content = content;
        this.number = number;
        this.size = size;
        this.totalElements = totalElements;
    }

    public List<T> getContent() {
        return content;
    }
    public void setContent(List<T> content) {this.content = content;}

    public int getTotalPages() {return totalPages;}

    public void setTotalPages(int totalPages) {this.totalPages = totalPages;}

    public long getTotalElements() {return totalElements;}

    public void setTotalElements(long totalElements) {this.totalElements = totalElements;}

    public int getSize() {return size;}

    public void setSize(int size) {this.size = size;}

    public int getNumber() {return number;}

    public void setNumber(int number) {this.number = number;}

    /**
     * Método helper (similar al .map() de Spring) para convertir
     * el contenido de esta página a otro tipo (ej: de Model a DTO).
     */
    public <R> PaginationResponse<R> map(Function<T, R> converter) {
        // 1. Convierte la lista de contenido
        List<R> convertedContent = this.content.stream()
                .map(converter)
                .collect(Collectors.toList());

        // 2. Crea la nueva respuesta de paginación
        PaginationResponse<R> newResponse = new PaginationResponse<>();
        newResponse.setContent(convertedContent);
        newResponse.setTotalPages(this.totalPages);
        newResponse.setTotalElements(this.totalElements);
        newResponse.setSize(this.size);
        newResponse.setNumber(this.number);

        return newResponse;
    }
}