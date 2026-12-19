-- Jalankan SEKALI di phpMyAdmin (tab SQL) bila database sudah terlanjur diimpor sebelum fitur foto ada.
USE katalog_laptop;
ALTER TABLE laptop ADD COLUMN foto VARCHAR(255) NOT NULL DEFAULT '';
