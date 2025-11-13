package co.com.pragma.domain.usecase;

import co.com.pragma.domain.exception.DomainException;
import co.com.pragma.domain.model.RestaurantModel;
import co.com.pragma.domain.spi.IRestaurantPersistencePort;
import co.com.pragma.domain.spi.IUserClientPort;
import co.com.pragma.domain.validation.RestaurantValidator;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class CreateRestaurantUseCaseTest {

    @Mock
    private IRestaurantPersistencePort iRestaurantPersistencePort;

    @Mock
    private IUserClientPort iUserClientPort;

    @Mock
    private RestaurantValidator restaurantValidator;

    private CreateRestaurantUseCase createRestaurantUseCase;

    @BeforeEach
    public void setUp() {
        createRestaurantUseCase = new CreateRestaurantUseCase(iRestaurantPersistencePort, iUserClientPort, restaurantValidator);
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

        doNothing().when(restaurantValidator).validate(any(RestaurantModel.class));
        when(iRestaurantPersistencePort.existsByNit("123456789")).thenReturn(false);
        when(iUserClientPort.getUserRoleById(1L)).thenReturn(ROLE_PROPIETARIO);
        when(iRestaurantPersistencePort.saveRestaurant(any(RestaurantModel.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        RestaurantModel savedRestaurant = createRestaurantUseCase.saveRestaurant(restaurantToSave);

        assertNotNull(savedRestaurant);
        assertEquals(1L, savedRestaurant.getOwnerId());
        assertEquals("Restaurante Prueba", savedRestaurant.getName());

        verify(restaurantValidator).validate(restaurantToSave);
        verify(iRestaurantPersistencePort).existsByNit("123456789");
        verify(iUserClientPort).getUserRoleById(1L);
        verify(iRestaurantPersistencePort).saveRestaurant(restaurantToSave);
    }

    @Test
    void shouldThrowExceptionIfRestaurantExists() {

        RestaurantModel restaurantToSave = new RestaurantModel();
        restaurantToSave.setNit("123456789");

        doNothing().when(restaurantValidator).validate(any(RestaurantModel.class));
        when(iRestaurantPersistencePort.existsByNit("123456789")).thenReturn(true);
        DomainException exception = assertThrows(DomainException.class, () -> {
            createRestaurantUseCase.saveRestaurant(restaurantToSave);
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

        doNothing().when(restaurantValidator).validate(any(RestaurantModel.class));
        when(iRestaurantPersistencePort.existsByNit("123456789")).thenReturn(false);
        when(iUserClientPort.getUserRoleById(99L)).thenReturn(null);


        DomainException exception = assertThrows(DomainException.class, () -> {
            createRestaurantUseCase.saveRestaurant(restaurantToSave);
        });

        assertEquals("El usuario no existe", exception.getMessage());

        verify(restaurantValidator).validate(restaurantToSave);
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

        doNothing().when(restaurantValidator).validate(any(RestaurantModel.class));
        when(iRestaurantPersistencePort.existsByNit("123456789")).thenReturn(false);
        when(iUserClientPort.getUserRoleById(2L)).thenReturn(ROLE_CLIENTE);

        DomainException exception = assertThrows(DomainException.class, () -> {
            createRestaurantUseCase.saveRestaurant(restaurantToSave);
        });

        assertEquals("El usuario no es propietario", exception.getMessage());

        verify(restaurantValidator).validate(restaurantToSave);
        verify(iRestaurantPersistencePort).existsByNit("123456789");
        verify(iUserClientPort).getUserRoleById(2L);
        verify(iRestaurantPersistencePort, never()).saveRestaurant(any(RestaurantModel.class));
    }

    @Test
    void shouldThrowExceptionIfValidatorFails() {

        RestaurantModel invalidRestaurant = new RestaurantModel();
        invalidRestaurant.setName("12345");

        doThrow(new DomainException("El nombre del restaurante no puede contener solo números"))
                .when(restaurantValidator)
                .validate(invalidRestaurant);

        DomainException exception = assertThrows(DomainException.class, () -> {
            createRestaurantUseCase.saveRestaurant(invalidRestaurant);
        });

        assertEquals("El nombre del restaurante no puede contener solo números", exception.getMessage());

        verify(restaurantValidator).validate(invalidRestaurant);
        verify(iRestaurantPersistencePort, never()).existsByNit(anyString());
        verify(iUserClientPort, never()).getUserRoleById(anyLong());
        verify(iRestaurantPersistencePort, never()).saveRestaurant(any(RestaurantModel.class));
    }

}