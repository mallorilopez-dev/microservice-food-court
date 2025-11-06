package co.com.pragma.domain.usecase;

import co.com.pragma.domain.exception.DomainException;
import co.com.pragma.domain.model.RestaurantModel;
import co.com.pragma.domain.spi.IRestaurantPersistencePort;
import co.com.pragma.domain.spi.IUserClientPort;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class RestaurantUseCaseTest {

    @Mock
    private IRestaurantPersistencePort iRestaurantPersistencePort;

    @Mock
    private IUserClientPort iUserClientPort;

    private RestaurantUseCase restaurantUseCase;

    @BeforeEach
    public void setUp() {
        restaurantUseCase = new RestaurantUseCase(
                iRestaurantPersistencePort,
                iUserClientPort
        );
    }

    @Test
    void shouldSaveRestaurantCorrectly() {

        RestaurantModel restaurantToSave = new RestaurantModel();
        restaurantToSave.setName("Restaurante Prueba");
        restaurantToSave.setNit("123456789");
        restaurantToSave.setAddress("Calle Falsa 123");
        restaurantToSave.setPhone("555-1234");
        restaurantToSave.setUrlLogo("http://logo.com/logo.png");
        restaurantToSave.setOwnerId(1L);

        final String ROLE_PROPIETARIO = "PROPIETARIO";

        when(iRestaurantPersistencePort.existsByNit("123456789")).thenReturn(false);
        when(iUserClientPort.getUserRoleById(1L)).thenReturn(ROLE_PROPIETARIO);
        when(iRestaurantPersistencePort.saveRestaurant(any(RestaurantModel.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        RestaurantModel savedRestaurant = restaurantUseCase.saveRestaurant(restaurantToSave);

        assertNotNull(savedRestaurant);
        assertEquals(1L, savedRestaurant.getOwnerId());
        assertEquals("Restaurante Prueba", savedRestaurant.getName());

        verify(iRestaurantPersistencePort).existsByNit("123456789");
        verify(iUserClientPort).getUserRoleById(1L);
        verify(iRestaurantPersistencePort).saveRestaurant(restaurantToSave);
    }

    @Test
    void shouldThrowExceptionIfRestaurantExists() {

        RestaurantModel restaurantToSave = new RestaurantModel();
        restaurantToSave.setNit("123456789");

        when(iRestaurantPersistencePort.existsByNit("123456789")).thenReturn(true);
        DomainException exception = assertThrows(DomainException.class, () -> {
            restaurantUseCase.saveRestaurant(restaurantToSave);
        });

        assertEquals("Restaurante ya existe", exception.getMessage());
        verify(iRestaurantPersistencePort).existsByNit("123456789");
        verify(iRestaurantPersistencePort, never()).saveRestaurant(restaurantToSave);
    }

    @Test
    void shouldThrowExceptionIfUserDoesNotExist() {

        RestaurantModel restaurantToSave = new RestaurantModel();
        restaurantToSave.setNit("123456789");
        restaurantToSave.setOwnerId(99L);


        when(iRestaurantPersistencePort.existsByNit("123456789")).thenReturn(false);
        when(iUserClientPort.getUserRoleById(99L)).thenReturn(null);


        DomainException exception = assertThrows(DomainException.class, () -> {
            restaurantUseCase.saveRestaurant(restaurantToSave);
        });

        assertEquals("El usuario no existe", exception.getMessage());


        verify(iRestaurantPersistencePort).existsByNit("123456789");
        verify(iUserClientPort).getUserRoleById(99L);
        verify(iRestaurantPersistencePort, never()).saveRestaurant(any(RestaurantModel.class));
    }


    @Test
    void shouldThrowExceptionIfUserIsNotOwner() {

        RestaurantModel restaurantToSave = new RestaurantModel();
        restaurantToSave.setNit("123456789");
        restaurantToSave.setOwnerId(2L);

        final String ROLE_CLIENTE = "CLIENTE";

        when(iRestaurantPersistencePort.existsByNit("123456789")).thenReturn(false);
        when(iUserClientPort.getUserRoleById(2L)).thenReturn(ROLE_CLIENTE);

        DomainException exception = assertThrows(DomainException.class, () -> {
            restaurantUseCase.saveRestaurant(restaurantToSave);
        });

        assertEquals("El usuario no es propietario", exception.getMessage());

        verify(iRestaurantPersistencePort).existsByNit("123456789");
        verify(iUserClientPort).getUserRoleById(2L);
        verify(iRestaurantPersistencePort, never()).saveRestaurant(any(RestaurantModel.class));
    }
}