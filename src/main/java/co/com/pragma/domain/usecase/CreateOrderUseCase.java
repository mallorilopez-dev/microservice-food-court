package co.com.pragma.domain.usecase;


import co.com.pragma.domain.api.ICreateOrderServicePort;
import co.com.pragma.domain.exception.DomainErrorMessages;
import co.com.pragma.domain.exception.DomainException;
import co.com.pragma.domain.model.*;
import co.com.pragma.domain.spi.IDishPersistencePort;
import co.com.pragma.domain.spi.IOrderPersistencePort;
import co.com.pragma.domain.spi.IRestaurantPersistencePort;

import java.time.LocalDateTime;

public class CreateOrderUseCase implements ICreateOrderServicePort {

    private final IOrderPersistencePort iOrderPersistencePort;
    private final IRestaurantPersistencePort iRestaurantPersistencePort;
    private final IDishPersistencePort iDishPersistencePort;

    public CreateOrderUseCase(IOrderPersistencePort iOrderPersistencePort, IRestaurantPersistencePort iRestaurantPersistencePort, IDishPersistencePort iDishPersistencePort) {
        this.iOrderPersistencePort = iOrderPersistencePort;
        this.iRestaurantPersistencePort = iRestaurantPersistencePort;
        this.iDishPersistencePort = iDishPersistencePort;
    }

    @Override
    public OrderModel saveOrder(OrderModel orderModel) {

        if (iOrderPersistencePort.existsActiveOrderForCustomer(orderModel.getCustomerId())) {
            throw new DomainException(DomainErrorMessages.CUSTOMER_HAS_ACTIVE_ORDER.getMessage());
        }

        RestaurantModel restaurant = iRestaurantPersistencePort.getRestaurantById(orderModel.getRestaurantId());
        if (restaurant == null) {
            throw new DomainException(DomainErrorMessages.RESTAURANT_NOT_FOUND.getMessage());
        }

        for (OrderItemModel item : orderModel.getItems()) {
            DishModel dish = iDishPersistencePort.getDishById(item.getDishId());

            if (dish == null) {
                throw new DomainException(DomainErrorMessages.DISH_NOT_FOUND.format(item.getDishId()));
            }
            if (Boolean.FALSE.equals(dish.getActive())) {
                throw new DomainException(DomainErrorMessages.DISH_NOT_ACTIVE.format(dish.getName()));
            }
            if (!dish.getRestaurantId().equals(orderModel.getRestaurantId())) {
                throw new DomainException(DomainErrorMessages.DISH_DOES_NOT_BELONG_TO_RESTAURANT.format(
                        dish.getId(),
                        dish.getName()
                ));
            }
        }

        orderModel.setStatus(OrderStatus.PENDIENTE);
        orderModel.setDate(LocalDateTime.now());

        return iOrderPersistencePort.saveOrder(orderModel);
    }
}
