package co.com.pragma.domain.usecase;

import co.com.pragma.domain.exception.DomainException;
import co.com.pragma.domain.model.OrderModel;
import co.com.pragma.domain.model.OrderStatus;
import co.com.pragma.domain.model.pagination.PaginationRequest;
import co.com.pragma.domain.model.pagination.PaginationResponse;
import co.com.pragma.domain.spi.IOrderPersistencePort;
import co.com.pragma.domain.spi.IUserClientPort;
import co.com.pragma.domain.exception.DomainErrorMessages;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ListOrdersUseCaseTest {

    @Mock
    private IOrderPersistencePort orderPersistencePort;
    @Mock
    private IUserClientPort employeeClientPort;

    private ListOrdersUseCase listOrdersUseCase;


    @BeforeEach
    void setUp() {
        listOrdersUseCase = new ListOrdersUseCase(orderPersistencePort, employeeClientPort);
    }

    private PaginationResponse<OrderModel> createDummyPaginationResponse() {
        PaginationResponse<OrderModel> response = new PaginationResponse<>();
        response.setContent(List.of(new OrderModel(), new OrderModel()));
        response.setTotalElements(2L);
        return response;
    }

    @Test
    void shouldListOrdersByStatusSuccessfully() {
        Long employeeId = 1L;
        Long restaurantId = 10L;
        String status = "PENDIENTE";
        PaginationRequest request = new PaginationRequest(0, 10);
        PaginationResponse<OrderModel> expectedResponse = createDummyPaginationResponse();

        when(employeeClientPort.getUserRestaurantId(employeeId)).thenReturn(restaurantId);
        when(orderPersistencePort.listOrdersByRestaurantAndStatus(restaurantId, OrderStatus.PENDIENTE, request))
                .thenReturn(expectedResponse);

        PaginationResponse<OrderModel> actualResponse = listOrdersUseCase.listOrdersByStatus(status, request, employeeId);

        assertNotNull(actualResponse);
        assertEquals(2L, actualResponse.getTotalElements());

        verify(employeeClientPort, times(1)).getUserRestaurantId(employeeId);
        verify(orderPersistencePort, times(1)).listOrdersByRestaurantAndStatus(restaurantId, OrderStatus.PENDIENTE, request);
    }

    @Test
    void shouldThrowExceptionWhenStatusIsNull() {
        Long employeeId = 1L;
        String status = null;
        PaginationRequest request = new PaginationRequest(0, 10);

        DomainException ex = assertThrows(DomainException.class, () -> {
            listOrdersUseCase.listOrdersByStatus(status, request, employeeId);
        });

        assertEquals(DomainErrorMessages.STATUS_IS_REQUIRED.getMessage(), ex.getMessage());

        verify(employeeClientPort, never()).getUserRestaurantId(anyLong());
        verify(orderPersistencePort, never()).listOrdersByRestaurantAndStatus(anyLong(), any(), any());
    }

    @Test
    void shouldThrowExceptionWhenEmployeeHasNoRestaurant() {
        Long employeeId = 1L;
        String status = "PENDIENTE";
        PaginationRequest request = new PaginationRequest(0, 10);

        when(employeeClientPort.getUserRestaurantId(employeeId)).thenReturn(null);

        DomainException ex = assertThrows(DomainException.class, () -> {
            listOrdersUseCase.listOrdersByStatus(status, request, employeeId);
        });

        assertEquals(DomainErrorMessages.EMPLOYEE_NOT_ASSIGNED.getMessage(), ex.getMessage());

        verify(employeeClientPort, times(1)).getUserRestaurantId(employeeId);
        verify(orderPersistencePort, never()).listOrdersByRestaurantAndStatus(anyLong(), any(), any());
    }

    @Test
    void shouldThrowExceptionWhenStatusIsInvalid() {
        Long employeeId = 1L;
        Long restaurantId = 10L;
        String invalidStatus = "INVALIDO";
        PaginationRequest request = new PaginationRequest(0, 10);

        when(employeeClientPort.getUserRestaurantId(employeeId)).thenReturn(restaurantId);

        DomainException ex = assertThrows(DomainException.class, () -> {
            listOrdersUseCase.listOrdersByStatus(invalidStatus, request, employeeId);
        });

        assertEquals(DomainErrorMessages.INVALID_STATUS.format(invalidStatus), ex.getMessage());

        verify(employeeClientPort, times(1)).getUserRestaurantId(employeeId);
        verify(orderPersistencePort, never()).listOrdersByRestaurantAndStatus(anyLong(), any(), any());
    }
}
