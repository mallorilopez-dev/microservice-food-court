CREATE TABLE order_table (
    order_id BIGSERIAL NOT NULL,
    customer_id BIGINT NOT NULL,
    chef_id BIGINT NULL,
    restaurant_id BIGINT NOT NULL,
    date TIMESTAMP,
    status VARCHAR(50) NOT NULL,

    PRIMARY KEY (order_id),
    FOREIGN KEY (restaurant_id) REFERENCES restaurant_table(restaurant_id)
);