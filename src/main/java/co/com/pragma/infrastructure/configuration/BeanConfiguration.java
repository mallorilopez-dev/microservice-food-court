package co.com.pragma.infrastructure.configuration;

import co.com.pragma.domain.api.*;
import co.com.pragma.domain.spi.*;
import co.com.pragma.domain.usecase.*;
import co.com.pragma.domain.validation.CreateDishValidator;
import co.com.pragma.domain.validation.RestaurantValidator;
import co.com.pragma.domain.validation.UpdateDishValidator;
import co.com.pragma.infrastructure.out.feign.adapter.MessagingClientAdapter;
import co.com.pragma.infrastructure.out.feign.adapter.TraceabilityClientAdapter;
import co.com.pragma.infrastructure.out.feign.adapter.UserClientAdapter;
import co.com.pragma.infrastructure.out.feign.client.IMessagingFeignClient;
import co.com.pragma.infrastructure.out.feign.client.ITraceabilityFeignClient;
import co.com.pragma.infrastructure.out.feign.client.IUserFeignClient;
import co.com.pragma.infrastructure.out.feign.mapper.ITraceabilityMapper;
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
    private final IOrderPersistencePort iOrderPersistencePort;
    private final IMessagingFeignClient iMessagingFeignClient;
    private final ITraceabilityFeignClient traceabilityFeignClient;
    private final ITraceabilityMapper traceabilityMapper;


    @Bean
    public IRestaurantServicePort restaurantServicePort() {
        return new CreateRestaurantUseCase(restaurantPersistencePort(), userClientPort(iUserFeignClient), restaurantValidator());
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
    public ICreateDishServicePort iCreateDishServicePort() {
        return new CreateDishUseCase(dishPersistencePort(), restaurantPersistencePort(), categoryPersistencePort(), createDishValidator());
    }

    @Bean
    public IUpdateDishServicePort iUpdateDishServicePort() {
        return new UpdateDishUseCase(dishPersistencePort(), restaurantPersistencePort(), updateDishValidator());
    }

    @Bean
    public RestaurantValidator restaurantValidator() {
        return new RestaurantValidator();
    }

    @Bean
    public CreateDishValidator createDishValidator() {
        return new CreateDishValidator();
    }

    @Bean
    public UpdateDishValidator updateDishValidator() {
        return new UpdateDishValidator();
    }

    @Bean
    public IOwnerRestaurantServicePort ownerRestaurantServicePort() {
        return new OwnerRestaurantUseCase(restaurantPersistencePort());
    }

    @Bean
    public IUpdateStatusDishServicePort iUpdateStatusDishServicePort() {
        return new UpdateStatusDishUseCase(dishPersistencePort(), restaurantPersistencePort());
    }

    @Bean
    public IListRestaurantServicePort iListRestaurantServicePort() {
        return new ListRestaurantUseCase(restaurantPersistencePort());
    }

    @Bean
    public IListDishesServicePort iListDishesServicePort() {
        return new ListDishesUseCase(dishPersistencePort(), restaurantPersistencePort(), categoryPersistencePort());
    }

    @Bean
    public ICreateOrderServicePort createOrderServicePort(TraceabilityRecorder recorder) {
        return new CreateOrderUseCase(
                iOrderPersistencePort,
                restaurantPersistencePort(),
                dishPersistencePort(),
                recorder
        );
    }

    @Bean
    public IListOrdersServicePort iListOrdersServicePort() {
        return new ListOrdersUseCase(iOrderPersistencePort, userClientPort(iUserFeignClient) );
    }

    @Bean
    public IAssignOrderServicePort iAssignOrderServicePort(TraceabilityRecorder recorder) {
        return new AssignOrderUseCase(iOrderPersistencePort, userClientPort(iUserFeignClient), recorder);
    }

    @Bean
    public IMessagingClientPort messagingClientPort(IMessagingFeignClient messagingFeignClient) {
        return new MessagingClientAdapter(messagingFeignClient);
    }
    @Bean
    public IOrderReadyServicePort orderReadyServicePort(TraceabilityRecorder recorder) {
        return new OrderReadyUseCase(
                iOrderPersistencePort,
                userClientPort(iUserFeignClient),
                messagingClientPort(iMessagingFeignClient),
                recorder
        );
    }

    @Bean
    public IOrderDeliverServicePort iOrderDeliverServicePort(TraceabilityRecorder recorder) {
        return new OrderDeliverUseCase(iOrderPersistencePort, recorder);
    }

    @Bean
    public IOrderCancelServicePort orderCancelServicePort(TraceabilityRecorder recorder) {
        return new OrderCancelUseCase(
                iOrderPersistencePort,
                userClientPort(iUserFeignClient),
                messagingClientPort(iMessagingFeignClient),
                recorder
        );
    }

    @Bean
    public ITraceabilityClientPort traceabilityClientPort() {
        return new TraceabilityClientAdapter(traceabilityFeignClient, traceabilityMapper);
    }

    @Bean
    public TraceabilityRecorder traceabilityRecorder(IUserClientPort userClientPort,
                                                     ITraceabilityClientPort traceabilityClientPort) {
        return new TraceabilityRecorder(userClientPort, traceabilityClientPort);
    }

}