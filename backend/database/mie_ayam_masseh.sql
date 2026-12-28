-- =====================================================================
-- Database  : mie_ayam_masseh
-- Aplikasi  : Mie Ayam Masseh (Tugas Besar PAB - Kelompok 09)
-- Cara pakai: import file ini lewat phpMyAdmin / HeidiSQL (Laragon).
--             Database mie_ayam_masseh dibuat otomatis kalau belum ada.
-- Akun demo : admin@mieayammasseh.com / admin123      (role admin)
--             budi@gmail.com          / customer123   (role customer)
-- =====================================================================

CREATE DATABASE IF NOT EXISTS mie_ayam_masseh
  DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci;
USE mie_ayam_masseh;

SET NAMES utf8mb4;
SET FOREIGN_KEY_CHECKS = 0;

DROP TABLE IF EXISTS payments;
DROP TABLE IF EXISTS order_items;
DROP TABLE IF EXISTS orders;
DROP TABLE IF EXISTS cart_items;
DROP TABLE IF EXISTS carts;
DROP TABLE IF EXISTS products;
DROP TABLE IF EXISTS categories;
DROP TABLE IF EXISTS users;

SET FOREIGN_KEY_CHECKS = 1;

-- ---------------------------------------------------------------------
-- 1. users : akun admin dan customer
-- ---------------------------------------------------------------------
CREATE TABLE users (
  id               INT AUTO_INCREMENT PRIMARY KEY,
  name             VARCHAR(100) NOT NULL,
  email            VARCHAR(100) NOT NULL UNIQUE,
  phone            VARCHAR(20)  NOT NULL,
  password         VARCHAR(255) NOT NULL,          -- hash bcrypt
  address          TEXT NULL,
  avatar           VARCHAR(255) NULL,
  role             ENUM('admin','customer') NOT NULL DEFAULT 'customer',
  api_token        VARCHAR(64) NULL UNIQUE,
  token_expires_at DATETIME NULL,
  created_at       TIMESTAMP DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- ---------------------------------------------------------------------
-- 2. categories : kategori menu
-- ---------------------------------------------------------------------
CREATE TABLE categories (
  id            INT AUTO_INCREMENT PRIMARY KEY,
  category_name VARCHAR(100) NOT NULL,
  description   TEXT NULL,
  created_at    TIMESTAMP DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- ---------------------------------------------------------------------
-- 3. products : menu yang dijual
--    Kategori tidak bisa dihapus selama masih punya produk (RESTRICT).
-- ---------------------------------------------------------------------
CREATE TABLE products (
  id           INT AUTO_INCREMENT PRIMARY KEY,
  category_id  INT NOT NULL,
  product_name VARCHAR(150) NOT NULL,
  description  TEXT NULL,
  price        DECIMAL(10,2) NOT NULL,
  image        VARCHAR(255) NULL,
  stock        INT NOT NULL DEFAULT 0,
  is_available TINYINT(1) NOT NULL DEFAULT 1,
  created_at   TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  CONSTRAINT fk_products_category FOREIGN KEY (category_id)
    REFERENCES categories(id) ON DELETE RESTRICT
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- ---------------------------------------------------------------------
-- 4. carts : satu keranjang per customer
-- ---------------------------------------------------------------------
CREATE TABLE carts (
  id         INT AUTO_INCREMENT PRIMARY KEY,
  user_id    INT NOT NULL UNIQUE,
  created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  CONSTRAINT fk_carts_user FOREIGN KEY (user_id)
    REFERENCES users(id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- ---------------------------------------------------------------------
-- 5. cart_items : isi keranjang
-- ---------------------------------------------------------------------
CREATE TABLE cart_items (
  id         INT AUTO_INCREMENT PRIMARY KEY,
  cart_id    INT NOT NULL,
  product_id INT NOT NULL,
  quantity   INT NOT NULL DEFAULT 1,
  notes      VARCHAR(255) NULL,
  CONSTRAINT fk_cart_items_cart FOREIGN KEY (cart_id)
    REFERENCES carts(id) ON DELETE CASCADE,
  CONSTRAINT fk_cart_items_product FOREIGN KEY (product_id)
    REFERENCES products(id) ON DELETE CASCADE,
  UNIQUE KEY uq_cart_product (cart_id, product_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- ---------------------------------------------------------------------
-- 6. orders : pesanan
--    Alur status:
--    menunggu_pembayaran -> menunggu_verifikasi -> diproses -> siap -> selesai
--    (bisa dibatalkan selama belum diproses)
-- ---------------------------------------------------------------------
CREATE TABLE orders (
  id               INT AUTO_INCREMENT PRIMARY KEY,
  user_id          INT NOT NULL,
  order_number     VARCHAR(30) NOT NULL UNIQUE,
  total_price      DECIMAL(12,2) NOT NULL,
  order_type       ENUM('antar','ambil') NOT NULL DEFAULT 'ambil',
  delivery_address TEXT NULL,
  payment_method   ENUM('transfer','qris') NOT NULL,
  order_status     ENUM('menunggu_pembayaran','menunggu_verifikasi','diproses',
                        'siap','selesai','dibatalkan')
                   NOT NULL DEFAULT 'menunggu_pembayaran',
  notes            TEXT NULL,
  created_at       TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  updated_at       TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  CONSTRAINT fk_orders_user FOREIGN KEY (user_id)
    REFERENCES users(id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- ---------------------------------------------------------------------
-- 7. order_items : detail pesanan
--    Nama & harga disalin saat checkout supaya riwayat tidak berubah
--    walaupun produknya diedit/dihapus admin.
-- ---------------------------------------------------------------------
CREATE TABLE order_items (
  id           INT AUTO_INCREMENT PRIMARY KEY,
  order_id     INT NOT NULL,
  product_id   INT NULL,
  product_name VARCHAR(150) NOT NULL,
  price        DECIMAL(10,2) NOT NULL,
  quantity     INT NOT NULL,
  subtotal     DECIMAL(12,2) NOT NULL,
  notes        VARCHAR(255) NULL,
  CONSTRAINT fk_order_items_order FOREIGN KEY (order_id)
    REFERENCES orders(id) ON DELETE CASCADE,
  CONSTRAINT fk_order_items_product FOREIGN KEY (product_id)
    REFERENCES products(id) ON DELETE SET NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- ---------------------------------------------------------------------
-- 8. payments : bukti pembayaran (1 pesanan = 1 data pembayaran)
-- ---------------------------------------------------------------------
CREATE TABLE payments (
  id             INT AUTO_INCREMENT PRIMARY KEY,
  order_id       INT NOT NULL UNIQUE,
  amount         DECIMAL(12,2) NOT NULL,
  proof_image    VARCHAR(255) NOT NULL,
  payment_status ENUM('menunggu','diterima','ditolak') NOT NULL DEFAULT 'menunggu',
  admin_note     VARCHAR(255) NULL,
  verified_by    INT NULL,
  uploaded_at    TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  verified_at    DATETIME NULL,
  CONSTRAINT fk_payments_order FOREIGN KEY (order_id)
    REFERENCES orders(id) ON DELETE CASCADE,
  CONSTRAINT fk_payments_admin FOREIGN KEY (verified_by)
    REFERENCES users(id) ON DELETE SET NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- =====================================================================
-- DATA AWAL
-- =====================================================================

INSERT INTO users (id, name, email, phone, password, address, role) VALUES
(1, 'Admin Masseh', 'admin@mieayammasseh.com', '081234567890',
 '$2y$10$sAyZBZujda1Ai7MAwvMYdef0aWBMtSwOm4UkvjO0WtalfMkmclWnO', 'Warung Mie Ayam Masseh', 'admin'),
(2, 'Budi Santoso', 'budi@gmail.com', '081298765432',
 '$2y$10$HwSxg7foAko90Qlrs/TVUOna02wGWLpFdg3mESxLfIQUakwhkplo.', 'Jl. Halimun Raya No. 2, Jakarta', 'customer');

INSERT INTO carts (user_id) VALUES (2);

INSERT INTO categories (id, category_name, description) VALUES
(1, 'Mie Ayam', 'Variasi menu mie ayam khas Masseh'),
(2, 'Sate, Gorengan & Pangsit', 'Aneka sate, gorengan, dan pangsit rebus'),
(3, 'Minuman', 'Minuman segar es dan hangat');

-- Foto menu disimpan di folder uploads/products/
INSERT INTO products (id, category_id, product_name, description, price, image, stock, is_available) VALUES
(1,  1, 'Mie Ayam',          'Mie ayam dengan bumbu khas Masseh',                 11000, 'mie-ayam.jpg',         50, 1),
(2,  1, 'Mie Ayam Bakso',    'Mie ayam dengan bakso sapi',                        14000, 'mie-ayam-bakso.jpg',   50, 1),
(3,  1, 'Mie Ayam Pangsit',  'Mie ayam dengan pangsit goreng',                    13000, 'mie-ayam-pangsit.jpg', 50, 1),
(4,  1, 'Mie Yamin',         'Mie yamin manis gurih',                             11000, 'mie-yamin.jpg',        50, 1),
(5,  1, 'Mie Ayam Ceker',    'Mie ayam dengan ceker empuk',                       13000, 'mie-ayam-ceker.jpg',   50, 1),
(6,  1, 'Mie Ayam Komplit',  'Mie ayam + bakso 2, pangsit 1, ceker 2',            18000, 'mie-ayam-komplit.jpg', 30, 1),
(7,  2, 'Sate Usus',         'Sate usus ayam bumbu gurih',                         3000, 'sate-usus.jpg',        40, 1),
(8,  2, 'Aneka Gorengan',    'Gorengan hangat',                                    2000, 'gorengan.jpg',         40, 1),
(9,  2, 'Sate Telur Puyuh',  'Sate telur puyuh manis gurih',                       3000, 'sate-telur-puyuh.jpg', 40, 1),
(10, 2, 'Pangsit Rebus Isi 6','Pangsit rebus isi 6',                              12000, 'pangsit-rebus.jpg',    30, 1),
(11, 2, 'Sate Ampela',       'Sate ati ampela berbumbu',                           3000, 'sate-ampela.jpg',      40, 1),
(12, 3, 'Es Teh Manis',      'Es teh manis',                                       4000, 'es-teh-manis.jpg',     100, 1),
(13, 3, 'Teh Manis Hangat',  'Teh manis hangat',                                   4000, 'teh-manis-hangat.jpg', 100, 1),
(14, 3, 'Teh Tawar',         'Teh tawar, es atau hangat',                          3000, 'teh-tawar.jpg',        100, 1),
(15, 3, 'Jeruk Peras',       'Jeruk peras, es atau hangat',                        5000, 'jeruk-peras.jpg',      100, 1);