-- membuat tabel barang
CREATE TABLE barang (
	kode VARCHAR(10) PRIMARY KEY,
	nama VARCHAR(100) NOT NULL,
	kategori VARCHAR(50),
	hargabeli NUMERIC(12,2),
	hargajual NUMERIC(12,2),
	stok INT 
);

-- mengisi data awal sesuai contoh praktikum
INSERT INTO barang VALUES
('B001', 'Televisi Hitachi 14 Inchi', 'Elektronik', 800000, 900000, 20),
('B002',  'Kulkas 2 Pintu Samsung', 'Elektronik', 2800000, 3000000,15);

-- cek apakah data sudah masuk
SELECT * FROM barang;

