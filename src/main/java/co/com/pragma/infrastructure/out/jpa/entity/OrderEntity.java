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

    // --- LA RELACIÓN (Tus notas de "onetomany") ---
    // Esta es la forma en que JPA maneja tu tabla "PEDIDOS_PLATOS"
    // 'mappedBy = "order"': Le dice a JPA que la entidad 'OrderItemEntity' es dueña de la relación.
    // 'cascade = CascadeType.ALL': Si guardo un Pedido, guarda los Items. Si borro un Pedido, borra los Items.
    // 'orphanRemoval = true': Si quito un Item de esta lista, bórralo de la BD.
    @OneToMany(
            mappedBy = "order",
            cascade = CascadeType.ALL,
            orphanRemoval = true,
            fetch = FetchType.LAZY
    )
    private List<OrderItemEntity> items = new ArrayList<>();
}
