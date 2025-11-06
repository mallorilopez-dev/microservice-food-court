-- Migration to create category_table and dish_table

CREATE TABLE IF NOT EXISTS category_table (
    category_id BIGSERIAL PRIMARY KEY,
    name VARCHAR(50) NOT NULL UNIQUE,
    description VARCHAR(255)
);

CREATE TABLE IF NOT EXISTS dish_table (
    dish_id BIGSERIAL PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    price INT NOT NULL,
    description VARCHAR(500) NOT NULL,
    url_image VARCHAR(255) NOT NULL,
    category VARCHAR(50) NOT NULL,
    category_id BIGINT,
    restaurant_id BIGINT NOT NULL,
    active BOOLEAN NOT NULL DEFAULT TRUE,
    CONSTRAINT fk_category FOREIGN KEY (category_id) REFERENCES category_table(category_id)
);

