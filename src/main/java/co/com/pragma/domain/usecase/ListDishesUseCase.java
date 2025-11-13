package co.com.pragma.domain.usecase;


import co.com.pragma.domain.api.IListDishesServicePort;
import co.com.pragma.domain.exception.DomainException;
import co.com.pragma.domain.model.DishModel;
import co.com.pragma.domain.model.RestaurantModel;
import co.com.pragma.domain.model.pagination.PaginationRequest;
import co.com.pragma.domain.model.pagination.PaginationResponse;
import co.com.pragma.domain.spi.ICategoryPersistencePort;
import co.com.pragma.domain.spi.IDishPersistencePort;
import co.com.pragma.domain.spi.IRestaurantPersistencePort;

public class ListDishesUseCase implements IListDishesServicePort {

    private final IDishPersistencePort dishPersistencePort;
    private final IRestaurantPersistencePort iRestaurantPersistencePort;
    private final ICategoryPersistencePort iCategoryPersistencePort;


    public ListDishesUseCase(IDishPersistencePort dishPersistencePort, IRestaurantPersistencePort iRestaurantPersistencePort, ICategoryPersistencePort iCategoryPersistencePort) {
        this.dishPersistencePort = dishPersistencePort;
        this.iRestaurantPersistencePort = iRestaurantPersistencePort;
        this.iCategoryPersistencePort = iCategoryPersistencePort;
    }

    @Override
    public PaginationResponse<DishModel> listDishes(Long restaurantId, Long categoryId, PaginationRequest request) {

        RestaurantModel restaurant = iRestaurantPersistencePort.getRestaurantById(restaurantId);
        if (restaurant == null) {
            throw new DomainException("El restaurante asociado no existe");
        }

        if (categoryId != null) {
            Long catId = iCategoryPersistencePort.getCategoryIdById(categoryId);
            if (catId == null) {
                throw new DomainException("La categoria indicada no existe");
            }
            return dishPersistencePort.listDishesByRestaurantAndCategory(
                    restaurantId,
                    categoryId,
                    request
            );
        } else {
            return dishPersistencePort.listDishesByRestaurant(
                    restaurantId,
                    request
            );
        }
    }
}
