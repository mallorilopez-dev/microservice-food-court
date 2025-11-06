package co.com.pragma.infrastructure.configuration;

import co.com.pragma.domain.api.IRestaurantServicePort;
import co.com.pragma.domain.spi.IRestaurantPersistencePort;
import co.com.pragma.domain.spi.IUserClientPort;
import co.com.pragma.domain.usecase.RestaurantUseCase;
import co.com.pragma.domain.usecase.RestaurantValidator;
import co.com.pragma.infrastructure.out.feign.adapter.UserClientAdapter;
import co.com.pragma.infrastructure.out.feign.client.IUserFeignClient;
import co.com.pragma.infrastructure.out.jpa.adapter.RestaurantJpaAdapter;
import co.com.pragma.infrastructure.out.jpa.mapper.IRestaurantEntityMapper;
import co.com.pragma.infrastructure.out.jpa.repository.IRestaurantRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
@RequiredArgsConstructor
public class BeanConfiguration {

    private final IRestaurantRepository restaurantRepository;
    private final IRestaurantEntityMapper restaurantEntityMapper;
    private  final IUserFeignClient iUserFeignClient;



    @Bean
    public IRestaurantServicePort restaurantServicePort() {
        return new RestaurantUseCase(restaurantPersistencePort(), userClientPort(iUserFeignClient));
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
    public RestaurantValidator userValidator() {
        return new RestaurantValidator();
    }

}