-- Database Katalog Laptop (MySQL / MariaDB)
-- Cara impor: phpMyAdmin > Import > pilih file ini. Atau: mysql -u root < database.sql

CREATE DATABASE IF NOT EXISTS katalog_laptop CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE katalog_laptop;

DROP TABLE IF EXISTS peminat_stok;
DROP TABLE IF EXISTS permintaan;
DROP TABLE IF EXISTS pengaturan;
DROP TABLE IF EXISTS laptop;
DROP TABLE IF EXISTS users;

CREATE TABLE users (
  id            INT AUTO_INCREMENT PRIMARY KEY,
  nama          VARCHAR(60)  NOT NULL,
  email         VARCHAR(100) NOT NULL UNIQUE,
  password_hash VARCHAR(255) NOT NULL,
  role          ENUM('pembeli','admin') NOT NULL DEFAULT 'pembeli',
  token         VARCHAR(64)  NULL
) ENGINE=InnoDB;

CREATE TABLE laptop (
  id           INT PRIMARY KEY,
  nama         VARCHAR(100) NOT NULL,
  merek        VARCHAR(40)  NOT NULL DEFAULT '',
  prosesor     VARCHAR(60)  NOT NULL,
  ram_gb       INT          NOT NULL,
  simpan_label VARCHAR(40)  NOT NULL,
  simpan_gb    INT          NOT NULL,
  layar_inci   DECIMAL(4,1) NOT NULL,
  baterai_jam  INT          NOT NULL,
  berat_kg     DECIMAL(4,2) NOT NULL,
  harga        INT          NOT NULL,
  stok         INT          NOT NULL DEFAULT 0,
  layar_bagus  TINYINT(1)   NOT NULL DEFAULT 0,
  warna_thumb  VARCHAR(9)   NOT NULL DEFAULT '#E3D5BE',
  skor_kuliah  INT NOT NULL DEFAULT 50,
  skor_gaming  INT NOT NULL DEFAULT 50,
  skor_desain  INT NOT NULL DEFAULT 50,
  skor_kantor  INT NOT NULL DEFAULT 50,
  dilihat      INT NOT NULL DEFAULT 0,
  foto         VARCHAR(255) NOT NULL DEFAULT ''
) ENGINE=InnoDB;

CREATE TABLE permintaan (
  id            INT AUTO_INCREMENT PRIMARY KEY,
  nama_pembeli  VARCHAR(60)  NOT NULL,
  isi           VARCHAR(255) NOT NULL,
  status        TINYINT      NOT NULL DEFAULT 0,   -- 0 baru, 1 diproses, 2 selesai
  dibuat_pada   BIGINT       NOT NULL              -- milidetik sejak 1970
) ENGINE=InnoDB;

CREATE TABLE peminat_stok (
  id            INT AUTO_INCREMENT PRIMARY KEY,
  laptop_id     INT         NOT NULL,
  nama_pembeli  VARCHAR(60) NOT NULL,
  UNIQUE KEY uq_peminat (laptop_id, nama_pembeli),
  FOREIGN KEY (laptop_id) REFERENCES laptop(id) ON DELETE CASCADE
) ENGINE=InnoDB;

CREATE TABLE pengaturan (
  kunci VARCHAR(40) PRIMARY KEY,
  nilai VARCHAR(100) NOT NULL
) ENGINE=InnoDB;

-- Akun contoh: admin@toko.com / admin123  dan  pembeli@email.com / pembeli123
INSERT INTO users (nama, email, password_hash, role) VALUES
 ('Admin Toko', 'admin@toko.com', '$2y$10$CC88UmRdo.UZlBStbR3N.eFG5GYd8VDiyOBpkG8e.lddaTNGvzxty', 'admin'),
 ('Pembeli', 'pembeli@email.com', '$2y$10$0D9pCF78nGsXdlLaLbImB.pLjklTJ9efMtmAOoO0SoAw1zEFw3nc2', 'pembeli');

INSERT INTO pengaturan (kunci, nilai) VALUES ('batas_stok_menipis', '2');

INSERT INTO laptop (id, nama, merek, prosesor, ram_gb, simpan_label, simpan_gb, layar_inci, baterai_jam, berat_kg, harga, stok, layar_bagus, warna_thumb, skor_kuliah, skor_gaming, skor_desain, skor_kantor, dilihat) VALUES
(1,'MacBook Air 13 M2','Apple','Apple M2',8,'SSD 256 GB',256,13.6,15,1.24,16999000,2,1,'#CFE0D0',95,54,93,91,126),
(2,'MacBook Air 13 M3','Apple','Apple M3',16,'SSD 512 GB',512,13.6,15,1.24,21999000,1,1,'#EBCFC3',97,56,96,95,94),
(3,'MacBook Air 15 M3','Apple','Apple M3',16,'SSD 512 GB',512,15.3,15,1.51,25999000,8,1,'#F0E1B5',93,57,94,91,61),
(4,'MacBook Air 13 M4','Apple','Apple M4',16,'SSD 256 GB',256,13.6,16,1.24,18999000,8,1,'#D9DCEB',96,56,95,91,38),
(5,'MacBook Pro 14 M3','Apple','Apple M3',8,'SSD 512 GB',512,14.2,17,1.55,29999000,1,1,'#E0CFCF',89,57,90,92,25),
(6,'MacBook Pro 14 M3 Pro','Apple','Apple M3 Pro',18,'SSD 512 GB',512,14.2,17,1.6,36999000,4,1,'#E3D5BE',93,60,97,91,12),
(7,'MacBook Pro 16 M3 Max','Apple','Apple M3 Max',36,'SSD 1 TB',1024,16.2,18,2.14,59999000,8,1,'#CFE0D0',89,60,98,93,3),
(8,'MacBook Pro 14 M4','Apple','Apple M4',16,'SSD 512 GB',512,14.2,17,1.55,28999000,5,1,'#EBCFC3',90,60,94,95,20),
(9,'ASUS Vivobook Go 14','ASUS','Ryzen 3',8,'SSD 256 GB',256,14,8,1.38,5499000,4,0,'#F0E1B5',79,21,26,78,20),
(10,'ASUS Vivobook 14 A1405','ASUS','Core i5',16,'SSD 512 GB',512,14,9,1.4,8999000,1,0,'#D9DCEB',78,36,51,88,3),
(11,'ASUS Vivobook S 14 OLED','ASUS','Core Ultra 5',16,'SSD 512 GB',512,14,10,1.3,12999000,8,1,'#E0CFCF',87,72,98,83,8),
(12,'ASUS Vivobook 15 X1504','ASUS','Core i3',8,'SSD 512 GB',512,15.6,7,1.7,6299000,6,0,'#E3D5BE',78,36,47,91,20),
(13,'ASUS Zenbook 14 OLED','ASUS','Core Ultra 7',16,'SSD 1 TB',1024,14,12,1.2,19999000,2,1,'#CFE0D0',95,47,63,92,12),
(14,'ASUS Zenbook S 13 OLED','ASUS','Core Ultra 7',32,'SSD 1 TB',1024,13.3,14,1.0,26999000,6,1,'#EBCFC3',97,48,69,94,35),
(15,'ASUS ProArt P16','ASUS','Ryzen AI 9',32,'SSD 1 TB',1024,16,10,1.85,38999000,2,1,'#F0E1B5',69,83,98,76,20),
(16,'ASUS TUF Gaming F15','ASUS','Core i5',16,'SSD 512 GB',512,15.6,6,2.2,12999000,3,1,'#D9DCEB',60,96,85,62,0),
(17,'ASUS TUF Gaming A15','ASUS','Ryzen 7',16,'SSD 512 GB',512,15.6,7,2.3,14999000,0,1,'#E0CFCF',59,96,84,60,20),
(18,'ASUS TUF Gaming A17','ASUS','Ryzen 7',16,'SSD 1 TB',1024,17.3,6,2.6,17999000,6,1,'#E3D5BE',60,97,86,62,0),
(19,'ASUS ROG Strix G16','ASUS','Core i7',16,'SSD 1 TB',1024,16,5,2.5,24999000,2,1,'#CFE0D0',54,96,88,63,61),
(20,'ASUS ROG Strix Scar 16','ASUS','Core i9',32,'SSD 2 TB',2048,16,5,2.65,44999000,1,1,'#EBCFC3',50,95,90,60,12),
(21,'ASUS ROG Zephyrus G14','ASUS','Ryzen 9',32,'SSD 1 TB',1024,14,10,1.5,34999000,8,1,'#F0E1B5',61,97,90,65,8),
(22,'ASUS ROG Flow X13','ASUS','Ryzen 9',16,'SSD 1 TB',1024,13.4,10,1.3,29999000,3,1,'#D9DCEB',65,93,87,65,20),
(23,'Lenovo IdeaPad Slim 3 14','Lenovo','Ryzen 5',8,'SSD 512 GB',512,14,8,1.4,6999000,4,0,'#E0CFCF',80,33,46,88,3),
(24,'Lenovo IdeaPad 1 15','Lenovo','Ryzen 3',8,'SSD 256 GB',256,15.6,7,1.6,4999000,8,0,'#E3D5BE',77,21,27,77,3),
(25,'Lenovo IdeaPad Slim 5 14','Lenovo','Core i5',16,'SSD 512 GB',512,14,10,1.45,10499000,8,1,'#CFE0D0',92,46,63,94,35),
(26,'Lenovo Yoga Slim 7i','Lenovo','Core Ultra 7',16,'SSD 1 TB',1024,14,12,1.3,18999000,5,1,'#EBCFC3',97,48,63,94,12),
(27,'Lenovo ThinkPad E14','Lenovo','Core i5',16,'SSD 512 GB',512,14,9,1.4,12999000,3,0,'#F0E1B5',79,38,50,89,20),
(28,'Lenovo ThinkPad X1 Carbon','Lenovo','Core Ultra 7',32,'SSD 1 TB',1024,14,14,1.09,32999000,4,1,'#D9DCEB',93,47,66,92,61),
(29,'Lenovo LOQ 15','Lenovo','Core i5',16,'SSD 512 GB',512,15.6,6,2.4,13499000,5,1,'#E0CFCF',56,96,88,61,20),
(30,'Lenovo Legion 5i','Lenovo','Core i7',16,'SSD 1 TB',1024,15.6,6,2.4,19999000,6,1,'#E3D5BE',58,93,85,63,12),
(31,'Lenovo Legion Pro 7i','Lenovo','Core i9',32,'SSD 2 TB',2048,16,5,2.8,42999000,1,1,'#CFE0D0',54,97,89,61,12),
(32,'HP 14s','HP','Core i3',8,'SSD 256 GB',256,14,8,1.4,5599000,8,0,'#EBCFC3',78,24,29,77,35),
(33,'HP Pavilion 14','HP','Core i5',16,'SSD 512 GB',512,14,9,1.4,9999000,1,0,'#F0E1B5',79,36,50,91,61),
(34,'HP Pavilion Plus 14','HP','Core i7',16,'SSD 512 GB',512,14,10,1.4,14999000,0,1,'#D9DCEB',80,71,97,82,3),
(35,'HP Envy x360 14','HP','Ryzen 7',16,'SSD 512 GB',512,14,11,1.4,14499000,1,1,'#E0CFCF',90,46,64,95,3),
(36,'HP Spectre x360 14','HP','Core Ultra 7',32,'SSD 1 TB',1024,14,13,1.4,29999000,2,1,'#E3D5BE',89,46,69,92,35),
(37,'HP EliteBook 840 G10','HP','Core i7',16,'SSD 512 GB',512,14,12,1.4,22999000,4,0,'#CFE0D0',81,40,47,91,3),
(38,'HP Victus 15','HP','Ryzen 5',16,'SSD 512 GB',512,15.6,6,2.3,11999000,6,1,'#EBCFC3',60,96,85,62,61),
(39,'HP OMEN 16','HP','Core i7',16,'SSD 1 TB',1024,16.1,6,2.4,23999000,2,1,'#F0E1B5',60,95,87,60,20),
(40,'Dell Inspiron 14','Dell','Core i5',8,'SSD 512 GB',512,14,8,1.5,8499000,5,0,'#D9DCEB',79,36,46,91,12),
(41,'Dell Inspiron 15 3520','Dell','Core i3',8,'SSD 256 GB',256,15.6,6,1.65,5999000,5,0,'#E0CFCF',75,21,26,76,35),
(42,'Dell Vostro 3430','Dell','Core i5',8,'SSD 512 GB',512,14,8,1.6,9199000,4,0,'#E3D5BE',79,34,47,88,0),
(43,'Dell XPS 13','Dell','Core Ultra 7',16,'SSD 512 GB',512,13.4,14,1.2,25999000,1,1,'#CFE0D0',97,48,63,95,35),
(44,'Dell XPS 15','Dell','Core i7',32,'SSD 1 TB',1024,15.6,10,1.92,36999000,6,1,'#EBCFC3',70,83,98,78,61),
(45,'Dell G15 Gaming','Dell','Ryzen 7',16,'SSD 512 GB',512,15.6,6,2.5,15999000,6,1,'#F0E1B5',57,95,85,64,0),
(46,'Dell Alienware m16','Dell','Core i9',32,'SSD 1 TB',1024,16,5,3.0,39999000,8,1,'#D9DCEB',51,97,88,61,3),
(47,'Acer Aspire 3 14','Acer','Core i3',8,'SSD 256 GB',256,14,7,1.4,5199000,6,0,'#E0CFCF',76,21,30,77,61),
(48,'Acer Aspire 5 15','Acer','Core i5',8,'SSD 512 GB',512,15.6,8,1.8,8299000,5,0,'#E3D5BE',76,33,45,91,20),
(49,'Acer Swift Go 14','Acer','Core Ultra 5',16,'SSD 512 GB',512,14,11,1.3,12499000,6,1,'#CFE0D0',94,50,64,94,0),
(50,'Acer Swift 14 AI','Acer','Core Ultra 7',32,'SSD 1 TB',1024,14,13,1.3,20999000,4,1,'#EBCFC3',95,46,66,91,8),
(51,'Acer Nitro V 15','Acer','Core i5',16,'SSD 512 GB',512,15.6,6,2.1,12499000,0,1,'#F0E1B5',59,94,86,61,61),
(52,'Acer Nitro 5 AN515','Acer','Core i7',16,'SSD 1 TB',1024,15.6,6,2.5,16999000,10,1,'#D9DCEB',59,97,88,60,0),
(53,'Acer Predator Helios Neo 16','Acer','Core i7',16,'SSD 1 TB',1024,16,6,2.6,21999000,4,1,'#E0CFCF',58,93,84,63,61),
(54,'MSI Modern 14','MSI','Core i5',16,'SSD 512 GB',512,14,9,1.4,8499000,2,0,'#E3D5BE',79,37,50,90,61),
(55,'MSI Prestige 14 AI','MSI','Core Ultra 7',32,'SSD 1 TB',1024,14,13,1.3,21999000,3,1,'#CFE0D0',96,49,68,91,8),
(56,'MSI Thin GF63','MSI','Core i5',16,'SSD 512 GB',512,15.6,6,1.86,11499000,10,1,'#EBCFC3',57,94,84,61,12),
(57,'MSI Katana 15','MSI','Core i7',16,'SSD 1 TB',1024,15.6,6,2.25,17999000,6,1,'#F0E1B5',57,97,88,63,20),
(58,'MSI Raider GE78 HX','MSI','Core i9',64,'SSD 2 TB',2048,17,4,3.1,59999000,1,1,'#D9DCEB',51,97,91,61,35),
(59,'Axioo Hype 5 AMD','Axioo','Ryzen 5',8,'SSD 256 GB',256,14,7,1.4,5999000,8,0,'#E0CFCF',75,20,30,75,12),
(60,'Axioo MyBook 14','Axioo','Core i3',8,'SSD 256 GB',256,14,7,1.4,4799000,4,0,'#E3D5BE',76,21,26,76,35),
(61,'Axioo Hype 7','Axioo','Ryzen 7',16,'SSD 512 GB',512,15.6,7,1.7,9499000,6,1,'#CFE0D0',78,40,48,92,61),
(62,'Samsung Galaxy Book4','Samsung','Core i5',16,'SSD 512 GB',512,15.6,12,1.55,11999000,1,1,'#EBCFC3',81,40,50,92,12),
(63,'Samsung Galaxy Book4 Pro 14','Samsung','Core Ultra 7',16,'SSD 512 GB',512,14,14,1.23,22999000,8,1,'#F0E1B5',95,49,66,95,12),
(64,'Microsoft Surface Laptop 5','Microsoft','Core i5',16,'SSD 512 GB',512,13.5,15,1.27,19999000,1,1,'#D9DCEB',97,47,66,92,35);

-- Data contoh permintaan pembeli
INSERT INTO permintaan (nama_pembeli, isi, status, dibuat_pada) VALUES
 ('Dimas', 'RAM 16 GB untuk edit video', 0, UNIX_TIMESTAMP(NOW() - INTERVAL 2 HOUR) * 1000),
 ('Sari',  'Laptop ringan di bawah Rp 6 jt', 0, UNIX_TIMESTAMP(NOW() - INTERVAL 1 DAY) * 1000),
 ('Rani',  'Laptop gaming murah', 1, UNIX_TIMESTAMP(NOW() - INTERVAL 2 DAY) * 1000);

-- Peminat untuk laptop yang stoknya habis
INSERT INTO peminat_stok (laptop_id, nama_pembeli) VALUES
(17,'Dimas'),
(17,'Sari'),
(17,'Rani'),
(17,'Budi');
