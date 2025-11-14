CREATE TABLE orders_dishes (
    order_dish_id BIGSERIAL NOT NULL,
    dish_id BIGINT NOT NULL,
    quantity INT NOT NULL,
    order_id BIGINT NOT NULL,

    PRIMARY KEY (order_dish_id),
    FOREIGN KEY (dish_id) REFERENCES dish_table(dish_id),
    FOREIGN KEY (order_id) REFERENCES order_table(order_id)
);