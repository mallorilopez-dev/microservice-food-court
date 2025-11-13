package co.com.pragma.domain.usecase;

import co.com.pragma.domain.model.RestaurantModel;
import co.com.pragma.domain.model.pagination.PaginationRequest;
import co.com.pragma.domain.model.pagination.PaginationResponse;
import co.com.pragma.domain.spi.IRestaurantPersistencePort;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ListRestaurantUseCaseTest {

    @Mock
    private IRestaurantPersistencePort iRestaurantPersistencePort;

    private ListRestaurantUseCase listRestaurantUseCase;

    @BeforeEach
    void setUp() {
        listRestaurantUseCase = new ListRestaurantUseCase(iRestaurantPersistencePort);
    }

    @Test
    void shouldListRestaurantsAndReturnPaginationResponse() {
        PaginationRequest request = new PaginationRequest(0, 10);

        RestaurantModel restaurant1 = new RestaurantModel();
        restaurant1.setId(1L);
        restaurant1.setName("Restaurante A");

        RestaurantModel restaurant2 = new RestaurantModel();
        restaurant2.setId(2L);
        restaurant2.setName("Restaurante B");

        List<RestaurantModel> restaurantList = List.of(restaurant1, restaurant2);
        PaginationResponse<RestaurantModel> expectedResponse = new PaginationResponse<>(
                restaurantList,
                0,
                10,
                2L
        );

        when(iRestaurantPersistencePort.listAllRestaurants(request)).thenReturn(expectedResponse);

        PaginationResponse<RestaurantModel> actualResponse = listRestaurantUseCase.listRestaurants(request);

        assertNotNull(actualResponse);
        assertEquals(2, actualResponse.getTotalElements());
        assertEquals(0, actualResponse.getNumber());
        assertEquals(2, actualResponse.getContent().size());
        assertEquals("Restaurante A", actualResponse.getContent().get(0).getName());

        verify(iRestaurantPersistencePort, times(1)).listAllRestaurants(request);
    }
}