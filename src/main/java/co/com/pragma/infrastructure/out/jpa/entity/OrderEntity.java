package co.com.pragma.infrastructure.out.jpa.entity;

import co.com.pragma.domain.model.OrderStatus; // Asegúrate de importar tu Enum del Dominio
import lombok.Getter;
import lombok.Setter;

import javax.persistence.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "order_table")
@Getter
@Setter
public class OrderEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "order_id")
    private Long id;

    @Column(name = "customer_id")
    private Long customerId;

    @Column(name = "chef_id")
    private Long chefId;

    @Column(name = "restaurant_id")
    private Long restaurantId;

    private LocalDateTime date;

    @Enumerated(EnumType.STRING)
    private OrderStatus status;

    @OneToMany(
            mappedBy = "order",
            cascade = CascadeType.ALL,
            orphanRemoval = true,
            fetch = FetchType.LAZY
    )
    private List<OrderItemEntity> items = new ArrayList<>();

    @Column(name = "security_pin")
    private String securityPin;
}
