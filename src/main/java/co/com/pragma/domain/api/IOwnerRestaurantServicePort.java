package co.com.pragma.domain.api;

public interface IOwnerRestaurantServicePort {
    boolean existsByOwnerIdAndRestaurantId(Long ownerId, Long restaurantId);

}
