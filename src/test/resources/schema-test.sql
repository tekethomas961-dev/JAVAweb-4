DROP TABLE IF EXISTS outbound_record;
DROP TABLE IF EXISTS product;
DROP TABLE IF EXISTS category;

CREATE TABLE category (
  id INT PRIMARY KEY AUTO_INCREMENT,
  name VARCHAR(50) NOT NULL,
  description VARCHAR(200)
);

CREATE TABLE product (
  id INT PRIMARY KEY AUTO_INCREMENT,
  name VARCHAR(50) NOT NULL,
  stock INT NOT NULL,
  category_id INT,
  CONSTRAINT fk_product_category FOREIGN KEY (category_id) REFERENCES category(id)
);

CREATE TABLE outbound_record (
  id INT PRIMARY KEY AUTO_INCREMENT,
  product_id INT NOT NULL,
  quantity INT NOT NULL,
  out_time DATETIME NOT NULL,
  operator VARCHAR(50),
  CONSTRAINT fk_outbound_product FOREIGN KEY (product_id) REFERENCES product(id)
);

INSERT INTO category (id, name, description) VALUES
(1, '饮料', '各种饮品'),
(2, '零食', '休闲食品');

INSERT INTO product (id, name, stock, category_id) VALUES
(1, '可乐', 100, 1),
(2, '薯片', 50, 2),
(3, '雪碧', 80, 1);

INSERT INTO outbound_record (id, product_id, quantity, out_time, operator) VALUES
(1, 1, 10, '2025-04-01 10:00:00', '张三'),
(2, 1, 5, '2025-04-02 11:30:00', '李四'),
(3, 2, 8, '2025-04-03 09:15:00', '张三');
