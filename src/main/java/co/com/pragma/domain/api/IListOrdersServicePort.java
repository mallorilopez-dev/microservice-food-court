package co.com.pragma.domain.api;

import co.com.pragma.domain.model.OrderModel;
import co.com.pragma.domain.model.pagination.PaginationRequest;
import co.com.pragma.domain.model.pagination.PaginationResponse;

public interface IListOrdersServicePort {
    PaginationResponse<OrderModel> listOrdersByStatus(
            String status,
            PaginationRequest request,
            Long employeeIdFromToken
    );
}
