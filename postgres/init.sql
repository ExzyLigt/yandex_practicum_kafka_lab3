CREATE TABLE users (
    id int PRIMARY KEY,
    name varchar(255),
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    private_info VARCHAR
);

CREATE TABLE orders (
    id SERIAL PRIMARY KEY,
    user_id INT REFERENCES users(id),
    product_name VARCHAR(100),
    quantity INT,
    order_date TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

INSERT INTO users (id, name, private_info)
SELECT
   i,
  'Name_' || i || '_' || substring('abcdefghijklmnopqrstuvwxyz', (random() * 26)::integer + 1, 1),
 'Private_info_' || i || '_' || substring('abcdefghijklmnopqrstuvwxyz', (random() * 26)::integer + 1, 1)
FROM
   generate_series(1, 10000) AS i;

INSERT INTO orders (id, user_id, product_name, quantity)
SELECT i,
       i,
       'Product_Name_' || i || '_' || substring('abcdefghijklmnopqrstuvwxyz', (random() * 26) ::integer + 1, 1),
       (random() * 100)::integer + 1
FROM generate_series(1, 10000) AS i;