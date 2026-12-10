
-- =====================================================================
-- DUMMY DATA - RECIPE SHARING APP
-- =====================================================================

-- 1. USERS
-- Password dummy menggunakan BCrypt hash.
-- Password seluruh akun: password123

INSERT INTO users (username, full_name, password_hash, role) VALUES
('admin', 'Administrator', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 'admin'),
('budi', 'Budi Santoso', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 'user'),
('siti', 'Siti Rahmawati', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 'user'),
('andi', 'Andi Pratama', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 'user'),
('rina', 'Rina Amelia', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 'user'),
('dika', 'Dika Saputra', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 'user');

-- 2. CATEGORIES

INSERT INTO categories (name) VALUES
('Makanan Utama'),
('Makanan Ringan'),
('Dessert'),
('Minuman'),
('Tradisional'),
('Pedas'),
('Sehat'),
('Sarapan'),
('Seafood'),
('Vegetarian');

-- 3. RECIPES

INSERT INTO recipes
(user_id, title, photo_path, description, instructions)
VALUES
(2, 'Nasi Goreng Spesial', 'uploads/recipes/nasi-goreng.jpg',
 'Nasi goreng sederhana dengan telur dan ayam.',
 '1. Panaskan minyak. 2. Tumis bawang. 3. Masukkan telur dan ayam. 4. Masukkan nasi dan bumbu. 5. Aduk hingga matang.'),

(2, 'Ayam Rica-Rica', 'uploads/recipes/ayam-rica.jpg',
 'Ayam pedas khas Manado dengan bumbu rempah.',
 '1. Potong ayam. 2. Haluskan cabai dan rempah. 3. Tumis bumbu. 4. Masukkan ayam. 5. Masak hingga bumbu meresap.'),

(2, 'Mie Goreng Jawa', 'uploads/recipes/mie-goreng.jpg',
 'Mie goreng dengan bumbu khas Jawa.',
 '1. Rebus mie. 2. Tumis bumbu. 3. Masukkan sayuran dan telur. 4. Masukkan mie. 5. Aduk hingga matang.'),

(3, 'Rendang Daging', 'uploads/recipes/rendang.jpg',
 'Rendang daging sapi khas Sumatera Barat.',
 '1. Potong daging. 2. Siapkan santan dan bumbu. 3. Masak daging bersama bumbu. 4. Aduk hingga kuah mengering.'),

(3, 'Soto Ayam', 'uploads/recipes/soto-ayam.jpg',
 'Soto ayam berkuah kuning dengan rempah.',
 '1. Rebus ayam. 2. Tumis bumbu kuning. 3. Masukkan ke dalam kuah. 4. Sajikan dengan pelengkap.'),

(3, 'Pisang Goreng', 'uploads/recipes/pisang-goreng.jpg',
 'Pisang goreng renyah untuk camilan keluarga.',
 '1. Siapkan adonan tepung. 2. Celupkan pisang. 3. Goreng hingga keemasan.'),

(4, 'Capcay Sayur', 'uploads/recipes/capcay.jpg',
 'Olahan sayuran segar yang sehat dan bergizi.',
 '1. Potong sayuran. 2. Tumis bawang putih. 3. Masukkan sayuran. 4. Tambahkan bumbu dan air. 5. Masak hingga matang.'),

(4, 'Udang Saus Padang', 'uploads/recipes/udang-padang.jpg',
 'Udang segar dengan saus Padang pedas.',
 '1. Bersihkan udang. 2. Tumis bumbu. 3. Masukkan saus. 4. Tambahkan udang. 5. Masak hingga matang.'),

(4, 'Es Teh Lemon', 'uploads/recipes/es-teh-lemon.jpg',
 'Minuman teh segar dengan perasan lemon.',
 '1. Seduh teh. 2. Tambahkan gula. 3. Masukkan es batu. 4. Tambahkan perasan lemon.'),

(5, 'Pancake Cokelat', 'uploads/recipes/pancake.jpg',
 'Pancake lembut dengan topping cokelat.',
 '1. Campurkan tepung, telur, dan susu. 2. Aduk rata. 3. Tuang adonan ke wajan. 4. Masak kedua sisi. 5. Tambahkan cokelat.'),

(5, 'Gado-Gado', 'uploads/recipes/gado-gado.jpg',
 'Salad sayuran Indonesia dengan saus kacang.',
 '1. Rebus sayuran. 2. Siapkan tahu dan tempe. 3. Buat saus kacang. 4. Sajikan bersama kerupuk.'),

(5, 'Smoothie Pisang', 'uploads/recipes/smoothie.jpg',
 'Minuman sehat dari pisang dan susu.',
 '1. Potong pisang. 2. Masukkan ke blender. 3. Tambahkan susu dan madu. 4. Blender hingga halus.'),

(6, 'Ikan Bakar', 'uploads/recipes/ikan-bakar.jpg',
 'Ikan bakar dengan bumbu kecap dan rempah.',
 '1. Bersihkan ikan. 2. Lumuri bumbu. 3. Diamkan selama 30 menit. 4. Bakar hingga matang.'),

(6, 'Martabak Telur', 'uploads/recipes/martabak.jpg',
 'Martabak telur gurih dengan isian daging.',
 '1. Siapkan kulit martabak. 2. Campurkan telur dan daging. 3. Masukkan isian. 4. Goreng hingga kecokelatan.'),

(6, 'Sup Jagung', 'uploads/recipes/sup-jagung.jpg',
 'Sup jagung hangat dengan telur dan sayuran.',
 '1. Rebus jagung. 2. Tambahkan wortel. 3. Masukkan telur. 4. Tambahkan bumbu. 5. Masak hingga matang.');

-- 4. RECIPE CATEGORIES
-- Relasi satu resep bisa memiliki lebih dari satu kategori.

INSERT INTO recipe_categories (recipe_id, category_id) VALUES
(1, 1), (1, 8),
(2, 1), (2, 6),
(3, 1),
(4, 1), (4, 5),
(5, 1), (5, 5),
(6, 2), (6, 5),
(7, 1), (7, 7), (7, 10),
(8, 1), (8, 6), (8, 9),
(9, 4),
(10, 3), (10, 2),
(11, 1), (11, 5), (11, 7), (11, 10),
(12, 4), (12, 7),
(13, 1), (13, 9),
(14, 2),
(15, 1), (15, 7);

-- =====================================================================
-- SELESAI
-- =====================================================================
