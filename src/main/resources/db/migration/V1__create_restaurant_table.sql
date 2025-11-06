CREATE TABLE IF NOT EXISTS restaurant_table (
    restaurant_id BIGSERIAL PRIMARY KEY,
    name VARCHAR(50) NOT NULL,
    nit VARCHAR(20) NOT NULL UNIQUE,
    address VARCHAR(150) NOT NULL,
    phone VARCHAR(20) NOT NULL,
    url_logo VARCHAR(255) NOT NULL,
    owner_id BIGINT NOT NULL
);

