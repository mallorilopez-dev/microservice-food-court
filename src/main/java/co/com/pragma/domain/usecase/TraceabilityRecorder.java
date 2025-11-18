package co.com.pragma.domain.usecase;

import co.com.pragma.domain.model.OrderModel;
import co.com.pragma.domain.model.TraceabilitySummaryModel;
import co.com.pragma.domain.model.UserSummaryModel;
import co.com.pragma.domain.spi.ITraceabilityClientPort;
import co.com.pragma.domain.spi.IUserClientPort;
import lombok.RequiredArgsConstructor;

import java.time.LocalDateTime;

@RequiredArgsConstructor
public class TraceabilityRecorder {

    private final IUserClientPort userClientPort;
    private final ITraceabilityClientPort traceabilityPort;

    /**
     * Registra la trazabilidad de un cambio de estado.
     * * @param order El pedido con el estado YA actualizado.
     * @param previousStatus El estado que tenía antes del cambio.
     * @param employeeId El ID del empleado que hizo la acción (puede ser null si fue el cliente).
     */
    public void recordTrace(OrderModel order, String previousStatus, Long employeeId) {

        UserSummaryModel customer = userClientPort.getUserById(order.getCustomerId());

        UserSummaryModel employee = null;
        if (employeeId != null) {
            employee = userClientPort.getUserById(employeeId);
        }

        TraceabilitySummaryModel trace = new TraceabilitySummaryModel();
        trace.setOrderId(order.getId());
        trace.setCustomerId(order.getCustomerId());
        trace.setCustomerEmail(customer != null ? customer.getEmail() : null);
        trace.setDate(LocalDateTime.now());
        trace.setPreviousStatus(previousStatus);
        trace.setNewStatus(order.getStatus().toString());
        if (employee != null) {
            trace.setEmployeeId(employeeId);
            trace.setEmployeeEmail(employee.getEmail());
        }
        trace.setRestaurantId(order.getRestaurantId());

        traceabilityPort.saveTrace(trace);
    }
}
