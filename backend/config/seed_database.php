<?php
require_once __DIR__ . '/database.php';

function runSeedDatabase($forceReseed = false) {
    $database = new Database();
    $db = $database->getConnection();

    try {
        $db->exec("SET FOREIGN_KEY_CHECKS = 0");

        // Create categories table if not exists
        $db->exec("CREATE TABLE IF NOT EXISTS categories (
            id INT AUTO_INCREMENT PRIMARY KEY,
            category_name VARCHAR(100) NOT NULL,
            description TEXT NULL,
            created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
        ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4");

        // Create products table if not exists
        $db->exec("CREATE TABLE IF NOT EXISTS products (
            id INT AUTO_INCREMENT PRIMARY KEY,
            category_id INT NOT NULL,
            product_name VARCHAR(150) NOT NULL,
            description TEXT NULL,
            price DECIMAL(10,2) NOT NULL,
            image VARCHAR(255) DEFAULT 'default_food.jpg',
            stock INT DEFAULT 100,
            is_available TINYINT(1) DEFAULT 1,
            created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
            FOREIGN KEY (category_id) REFERENCES categories(id) ON DELETE CASCADE
        ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4");

        $db->exec("SET FOREIGN_KEY_CHECKS = 1");

        // Check if seeding is required
        $stmtCat = $db->query("SELECT COUNT(*) as cnt FROM categories");
        $catCount = $stmtCat->fetch(PDO::FETCH_ASSOC)['cnt'];

        $stmtNutri = $db->query("SELECT COUNT(*) as cnt FROM products WHERE product_name LIKE '%Nutrisari%'");
        $nutriCount = $stmtNutri->fetch(PDO::FETCH_ASSOC)['cnt'];

        $stmtProd = $db->query("SELECT COUNT(*) as cnt FROM products");
        $prodCount = $stmtProd->fetch(PDO::FETCH_ASSOC)['cnt'];

        // If force flag is set, or table empty, or Nutrisari found, or product count != 15, do full reset & re-seed
        if ($forceReseed || $catCount == 0 || $prodCount != 15 || $nutriCount > 0) {
            $db->exec("SET FOREIGN_KEY_CHECKS = 0");
            $db->exec("DELETE FROM products");
            $db->exec("DELETE FROM categories");
            $db->exec("ALTER TABLE categories AUTO_INCREMENT = 1");
            $db->exec("ALTER TABLE products AUTO_INCREMENT = 1");
            $db->exec("SET FOREIGN_KEY_CHECKS = 1");

            // Insert 3 Categories
            $categories = [
                ['id' => 1, 'name' => 'MIE AYAM', 'desc' => 'Variasi menu mie ayam khas Masseh'],
                ['id' => 2, 'name' => 'SATE, GORENGAN & PANGSIT', 'desc' => 'Aneka sate, gorengan, dan pangsit rebus'],
                ['id' => 3, 'name' => 'MINUMAN', 'desc' => 'Minuman segar es dan hangat']
            ];

            $stmtInsCat = $db->prepare("INSERT INTO categories (id, category_name, description) VALUES (?, ?, ?)");
            foreach ($categories as $c) {
                $stmtInsCat->execute([$c['id'], $c['name'], $c['desc']]);
            }

            // Insert 15 Fixed Products
            $products = [
                // MIE AYAM
                [1, 1, 'Mie Ayam', 'Mie Ayam lezat dengan bumbu khas Masseh', 11000.00, 'mie_ayam.jpg', 100, 1],
                [2, 1, 'Mie Ayam Bakso', 'Mie Ayam disajikan dengan bakso sapi pilihan', 14000.00, 'mie_ayam_bakso.jpg', 100, 1],
                [3, 1, 'Mie Ayam Pangsit', 'Mie Ayam disajikan dengan pangsit gurih', 13000.00, 'mie_ayam_pangsit.jpg', 100, 1],
                [4, 1, 'Mie Yamin', 'Mie Yamin khas Masseh rasa manis gurih', 11000.00, 'mie_yamin.jpg', 100, 1],
                [5, 1, 'Mie Ayam Ceker', 'Mie Ayam dengan ceker empuk bumbu meresap', 13000.00, 'mie_ayam_ceker.jpg', 100, 1],
                [6, 1, 'Mie Ayam Komplit (Bakso 2 + Pangsit 1 + Ceker 2)', 'Mie Ayam paket komplit dengan Bakso 2, Pangsit 1, dan Ceker 2', 18000.00, 'mie_ayam_komplit.jpg', 100, 1],

                // SATE, GORENGAN & PANGSIT
                [7, 2, 'Sate Usus', 'Sate usus ayam bumbu gurih meresap', 3000.00, 'sate_usus.jpg', 100, 1],
                [8, 2, 'Aneka Gorengan', 'Gorengan hangat renyah dan nikmat', 2000.00, 'aneka_gorengan.jpg', 100, 1],
                [9, 2, 'Sate Telur Puyuh', 'Sate telur puyuh manis gurih', 3000.00, 'sate_telur_puyuh.jpg', 100, 1],
                [10, 2, 'Pangsit Rebus Isi 6', 'Pangsit rebus isi 6 pcs lembut dan lezat', 12000.00, 'pangsit_rebus.jpg', 100, 1],
                [11, 2, 'Sate Ampela', 'Sate ati ampela gurih berbumbu', 3000.00, 'sate_ampela.jpg', 100, 1],

                // MINUMAN
                [12, 3, 'Es Teh Manis', 'Es teh manis segar penyejuk dahaga', 4000.00, 'es_teh_manis.jpg', 100, 1],
                [13, 3, 'Teh Manis Anget', 'Teh manis hangat menenangkan', 4000.00, 'teh_manis_anget.jpg', 100, 1],
                [14, 3, 'Teh Tawar (Es/Anget)', 'Teh tawar segar pilihan es atau hangat', 3000.00, 'teh_tawar.jpg', 100, 1],
                [15, 3, 'Jeruk Peras (Es/Anget)', 'Es atau hangat jeruk peras asli kaya vitamin C', 5000.00, 'jeruk_peras.jpg', 100, 1]
            ];

            $stmtInsProd = $db->prepare("INSERT INTO products (id, category_id, product_name, description, price, image, stock, is_available) VALUES (?, ?, ?, ?, ?, ?, ?, ?)");
            foreach ($products as $p) {
                $stmtInsProd->execute($p);
            }

            return ["status" => true, "message" => "Database berhasil di-reset dan di-seed dengan 3 kategori & 15 menu fix (tanpa Nutrisari)."];
        }

        return ["status" => true, "message" => "Database sudah berisi data menu fix."];
    } catch (PDOException $e) {
        return ["status" => false, "message" => "Error seeding database: " . $e->getMessage()];
    }
}
?>