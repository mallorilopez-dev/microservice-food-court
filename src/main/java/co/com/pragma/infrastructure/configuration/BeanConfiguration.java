package co.com.pragma.infrastructure.configuration;

import co.com.pragma.domain.api.IDishServicePort;
import co.com.pragma.domain.api.IRestaurantServicePort;
import co.com.pragma.domain.spi.IRestaurantPersistencePort;
import co.com.pragma.domain.spi.IUserClientPort;
import co.com.pragma.domain.spi.ICategoryPersistencePort;
import co.com.pragma.domain.spi.IDishPersistencePort;
import co.com.pragma.domain.usecase.DishUseCase;
import co.com.pragma.domain.usecase.RestaurantUseCase;
import co.com.pragma.infrastructure.out.feign.adapter.UserClientAdapter;
import co.com.pragma.infrastructure.out.feign.client.IUserFeignClient;
import co.com.pragma.infrastructure.out.jpa.adapter.RestaurantJpaAdapter;
import co.com.pragma.infrastructure.out.jpa.adapter.DishJpaAdapter;
import co.com.pragma.infrastructure.out.jpa.adapter.CategoryJpaAdapter;
import co.com.pragma.infrastructure.out.jpa.mapper.IRestaurantEntityMapper;
import co.com.pragma.infrastructure.out.jpa.mapper.IDishEntityMapper;
import co.com.pragma.infrastructure.out.jpa.repository.IRestaurantRepository;
import co.com.pragma.infrastructure.out.jpa.repository.IDishRepository;
import co.com.pragma.infrastructure.out.jpa.repository.ICategoryRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
@RequiredArgsConstructor
public class BeanConfiguration {

    private final IRestaurantRepository restaurantRepository;
    private final IRestaurantEntityMapper restaurantEntityMapper;
    private final IDishRepository dishRepository;
    private final IDishEntityMapper dishEntityMapper;
    private final ICategoryRepository categoryRepository;
    private final IUserFeignClient iUserFeignClient;

    @Bean
    public IRestaurantServicePort restaurantServicePort() {
        return new RestaurantUseCase(restaurantPersistencePort(), userClientPort(iUserFeignClient), restaurantValidator());
    }

    @Bean
    public IRestaurantPersistencePort restaurantPersistencePort() {
        return new RestaurantJpaAdapter(restaurantRepository, restaurantEntityMapper);
    }

    @Bean
    public IUserClientPort userClientPort(IUserFeignClient userFeignClient) {
        return new UserClientAdapter(userFeignClient);
    }

    @Bean
    public ICategoryPersistencePort categoryPersistencePort() {
        return new CategoryJpaAdapter(categoryRepository);
    }

    @Bean
    public IDishPersistencePort dishPersistencePort() {
        return new DishJpaAdapter(dishRepository, dishEntityMapper);
    }

    @Bean
    public IDishServicePort dishServicePort() {
        return new DishUseCase(dishPersistencePort(), restaurantPersistencePort(), categoryPersistencePort(), userClientPort(iUserFeignClient), dishValidator());
    }

    @Bean
    public co.com.pragma.domain.usecase.DishValidator dishValidator() {
        return new co.com.pragma.domain.usecase.DishValidator();
    }

    @Bean
    public co.com.pragma.domain.usecase.RestaurantValidator restaurantValidator() {
        return new co.com.pragma.domain.usecase.RestaurantValidator();
    }

}