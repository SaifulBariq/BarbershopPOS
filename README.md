# BarbershopPOS (Java Swing + MySQL)

Aplikasi Point of Sale (POS) Barbershop berbasis desktop menggunakan **Java Swing (GUI)** dan database **MySQL (XAMPP)** untuk memenuhi tugas mata kuliah Pemrograman Berorientasi Objek (PBO 2).

## Fitur Utama
- **Dashboard Ringkasan:** Menampilkan total barber, layanan, pelanggan, transaksi, dan total pendapatan.
- **Data Barber:** Tambah dan hapus data kapster/barber.
- **Data Layanan:** Kelola daftar layanan potong rambut, harga, dan durasi.
- **Data Pelanggan:** Kelola data pelanggan barbershop.
- **Transaksi & Cetak Struk:** Input transaksi dengan dropdown otomatis dari database, perhitungan harga otomatis, dan preview struk pembayaran.
- **Laporan Keuangan:** Riwayat seluruh transaksi dan total pendapatan.

## Konsep OOP yang Diterapkan
- **Inheritance (Pewarisan):** Class `TransaksiBarber` mewarisi (`extends`) class `Layanan` untuk mengelola data layanan dan harga pada setiap transaksi.

## Teknologi yang Digunakan
- Java (JDK 21) & Java Swing (GUI)
- Apache NetBeans IDE
- MySQL (XAMPP) & JDBC Driver (`mysql-connector-j`)
