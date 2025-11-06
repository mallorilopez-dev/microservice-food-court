ALTER TABLE dish_table
DROP COLUMN category;

ALTER TABLE dish_table
ALTER COLUMN category_id SET NOT NULL;

ALTER TABLE dish_table
ADD CONSTRAINT fk_restaurant
FOREIGN KEY (restaurant_id) REFERENCES restaurant_table(restaurant_id);