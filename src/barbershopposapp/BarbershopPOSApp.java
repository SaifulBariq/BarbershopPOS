package barbershopposapp;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * BarbershopPOSApp - Aplikasi Kasir Barbershop (Java Swing + MySQL XAMPP)
 * Konsep OOP: Inheritance (TransaksiBarber extends Layanan)
 * Fitur: Dashboard, Barber, Layanan, Pelanggan, Transaksi + Cetak Struk, Laporan
 */
public class BarbershopPOSApp extends JFrame {

    // Konfigurasi Database MySQL (XAMPP default)
    private static final String DB_URL = "jdbc:mysql://localhost:3306/db_barbershop";
    private static final String DB_USER = "root";
    private static final String DB_PASS = "";

    // ========================================================
    // KONSEP OOP: INHERITANCE (Parent Class & Child Class)
    // ========================================================
    static class Layanan {
        protected String namaLayanan;
        protected double harga;

        public Layanan(String namaLayanan, double harga) {
            this.namaLayanan = namaLayanan;
            this.harga = harga;
        }

        public String getNamaLayanan() {
            return namaLayanan;
        }

        public double getHarga() {
            return harga;
        }
    }

    // Child Class mewarisi (extends) Parent Class Layanan
    static class TransaksiBarber extends Layanan {
        private String kodeTransaksi;
        private String namaPelanggan;
        private String namaBarber;
        private String metodeBayar;
        private LocalDateTime waktu;

        public TransaksiBarber(String kodeTransaksi, String namaPelanggan, String namaBarber,
                               String namaLayanan, double harga, String metodeBayar) {
            super(namaLayanan, harga);
            this.kodeTransaksi = kodeTransaksi;
            this.namaPelanggan = namaPelanggan;
            this.namaBarber = namaBarber;
            this.metodeBayar = metodeBayar;
            this.waktu = LocalDateTime.now();
        }

        public String buatTeksStruk() {
            DateTimeFormatter fmt = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss");
            return String.format(
                "==========================================\n" +
                "           BARBERHUB BARBERSHOP           \n" +
                "==========================================\n" +
                "No. Transaksi : %s\n" +
                "Tanggal       : %s\n" +
                "Pelanggan     : %s\n" +
                "Barber        : %s\n" +
                "------------------------------------------\n" +
                "%-26s Rp %,.0f\n" +
                "------------------------------------------\n" +
                "%-26s Rp %,.0f\n" +
                "%-26s %s\n" +
                "==========================================\n" +
                "   Terima kasih atas kunjungan Anda!      \n" +
                "==========================================\n",
                kodeTransaksi, waktu.format(fmt), namaPelanggan, namaBarber,
                namaLayanan, harga, "TOTAL BAYAR", harga, "Metode Bayar", metodeBayar
            );
        }
    }

    // Warna Tema
    private final Color COLOR_DARK = new Color(33, 37, 41);
    private final Color COLOR_SIDEBAR = new Color(43, 48, 53);
    private final Color COLOR_PRIMARY = new Color(13, 110, 253);
    private final Color COLOR_SUCCESS = new Color(25, 135, 84);
    private final Color COLOR_WARNING = new Color(255, 193, 7);
    private final Color COLOR_DANGER = new Color(220, 53, 69);
    private final Color COLOR_BG = new Color(244, 246, 249);

    // CardLayout untuk navigasi antar halaman
    private CardLayout cardLayout;
    private JPanel mainContent;

    // Label Dashboard
    private JLabel lblTotalBarber, lblTotalLayanan, lblTotalPelanggan, lblTotalTransaksi, lblTotalPendapatan;

    // Tabel Model setiap menu
    private DefaultTableModel modelBarber, modelLayanan, modelPelanggan, modelTransaksi, modelLaporan;

    // Komponen Form Transaksi
    private JComboBox<String> cbTransPelanggan, cbTransBarber, cbTransLayanan, cbTransMetode;
    private JLabel lblTransHarga;
    private JTextArea txtStruk;

    // Komponen Form Barber
    private JTextField txtBarberNama, txtBarberTelp, txtBarberSpesialis;
    // Komponen Form Layanan
    private JTextField txtLayananNama, txtLayananHarga, txtLayananDurasi;
    // Komponen Form Pelanggan
    private JTextField txtPelangganNama, txtPelangganTelp, txtPelangganAlamat;

    // Label Total di Laporan
    private JLabel lblLaporanTotal;

    public BarbershopPOSApp() {
        setTitle("BarberHub POS - Java Swing & MySQL (PBO 2)");
        setSize(1100, 680);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        // --- Sidebar Navigasi ---
        JPanel sidebar = new JPanel();
        sidebar.setBackground(COLOR_DARK);
        sidebar.setPreferredSize(new Dimension(210, 0));
        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));
        sidebar.setBorder(new EmptyBorder(20, 12, 20, 12));

        JLabel lblBrand = new JLabel("BARBERHUB");
        lblBrand.setForeground(Color.WHITE);
        lblBrand.setFont(new Font("SansSerif", Font.BOLD, 22));
        lblBrand.setAlignmentX(Component.CENTER_ALIGNMENT);
        sidebar.add(lblBrand);

        JLabel lblSub = new JLabel("Barbershop POS System");
        lblSub.setForeground(new Color(173, 181, 189));
        lblSub.setFont(new Font("SansSerif", Font.PLAIN, 12));
        lblSub.setAlignmentX(Component.CENTER_ALIGNMENT);
        sidebar.add(lblSub);
        sidebar.add(Box.createVerticalStrut(30));

        sidebar.add(buatTombolMenu("Dashboard", "DASHBOARD"));
        sidebar.add(Box.createVerticalStrut(8));
        sidebar.add(buatTombolMenu("Data Barber", "BARBER"));
        sidebar.add(Box.createVerticalStrut(8));
        sidebar.add(buatTombolMenu("Data Layanan", "LAYANAN"));
        sidebar.add(Box.createVerticalStrut(8));
        sidebar.add(buatTombolMenu("Data Pelanggan", "PELANGGAN"));
        sidebar.add(Box.createVerticalStrut(8));
        sidebar.add(buatTombolMenu("Transaksi & Struk", "TRANSAKSI"));
        sidebar.add(Box.createVerticalStrut(8));
        sidebar.add(buatTombolMenu("Laporan Keuangan", "LAPORAN"));

        add(sidebar, BorderLayout.WEST);

        // --- Konten Utama (CardLayout) ---
        cardLayout = new CardLayout();
        mainContent = new JPanel(cardLayout);
        mainContent.setBackground(COLOR_BG);

        mainContent.add(buatPanelDashboard(), "DASHBOARD");
        mainContent.add(buatPanelBarber(), "BARBER");
        mainContent.add(buatPanelLayanan(), "LAYANAN");
        mainContent.add(buatPanelPelanggan(), "PELANGGAN");
        mainContent.add(buatPanelTransaksi(), "TRANSAKSI");
        mainContent.add(buatPanelLaporan(), "LAPORAN");

        add(mainContent, BorderLayout.CENTER);

        // Muat data awal dari MySQL
        initDataJikaTersedia();
    }

    private JButton buatTombolMenu(String teks, String cardName) {
        JButton btn = new JButton(teks);
        btn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        btn.setForeground(Color.WHITE);
        btn.setBackground(COLOR_SIDEBAR);
        btn.setFont(new Font("SansSerif", Font.PLAIN, 14));
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.addActionListener(e -> {
            cardLayout.show(mainContent, cardName);
            refreshHalaman(cardName);
        });
        return btn;
    }

    private void refreshHalaman(String cardName) {
        switch (cardName) {
            case "DASHBOARD": muatDashboard(); break;
            case "BARBER": muatDataBarber(); break;
            case "LAYANAN": muatDataLayanan(); break;
            case "PELANGGAN": muatDataPelanggan(); break;
            case "TRANSAKSI":
                isiComboTransaksi();
                muatDataTransaksi();
                break;
            case "LAPORAN": muatLaporan(); break;
        }
    }

    // ========================================================
    // KONEKSI DATABASE MYSQL (XAMPP)
    // ========================================================
    private static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(DB_URL, DB_USER, DB_PASS);
    }

    private void initDataJikaTersedia() {
        muatDashboard();
        muatDataBarber();
        muatDataLayanan();
        muatDataPelanggan();
        isiComboTransaksi();
        muatDataTransaksi();
        muatLaporan();
    }

    // ========================================================
    // 1. PANEL DASHBOARD (Pengganti index.php)
    // ========================================================
    private JPanel buatPanelDashboard() {
        JPanel panel = new JPanel(new BorderLayout(15, 15));
        panel.setBackground(COLOR_BG);
        panel.setBorder(new EmptyBorder(20, 25, 20, 25));

        JLabel title = new JLabel("Dashboard Ringkasan");
        title.setFont(new Font("SansSerif", Font.BOLD, 24));
        panel.add(title, BorderLayout.NORTH);

        JPanel grid = new JPanel(new GridLayout(2, 3, 15, 15));
        grid.setBackground(COLOR_BG);

        lblTotalBarber = new JLabel("0");
        lblTotalLayanan = new JLabel("0");
        lblTotalPelanggan = new JLabel("0");
        lblTotalTransaksi = new JLabel("0");
        lblTotalPendapatan = new JLabel("Rp 0");

        grid.add(buatKartu("Total Barber", lblTotalBarber, COLOR_PRIMARY));
        grid.add(buatKartu("Total Layanan", lblTotalLayanan, COLOR_SUCCESS));
        grid.add(buatKartu("Total Pelanggan", lblTotalPelanggan, COLOR_WARNING));
        grid.add(buatKartu("Total Transaksi", lblTotalTransaksi, new Color(111, 66, 193)));
        grid.add(buatKartu("Total Pendapatan", lblTotalPendapatan, new Color(13, 202, 240)));

        JPanel wrapper = new JPanel(new BorderLayout());
        wrapper.setBackground(COLOR_BG);
        wrapper.add(grid, BorderLayout.NORTH);

        panel.add(wrapper, BorderLayout.CENTER);
        return panel;
    }

    private JPanel buatKartu(String judul, JLabel labelAngka, Color warnaAksen) {
        JPanel card = new JPanel(new BorderLayout(5, 5));
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 5, 0, 0, warnaAksen),
                new EmptyBorder(20, 20, 20, 20)
        ));
        JLabel lblJudul = new JLabel(judul);
        lblJudul.setFont(new Font("SansSerif", Font.PLAIN, 14));
        lblJudul.setForeground(Color.GRAY);

        labelAngka.setFont(new Font("SansSerif", Font.BOLD, 26));
        labelAngka.setForeground(COLOR_DARK);

        card.add(lblJudul, BorderLayout.NORTH);
        card.add(labelAngka, BorderLayout.CENTER);
        return card;
    }

    private void muatDashboard() {
        try (Connection conn = getConnection(); Statement stmt = conn.createStatement()) {
            ResultSet rs;
            rs = stmt.executeQuery("SELECT COUNT(*) FROM barber");
            if (rs.next()) lblTotalBarber.setText(String.valueOf(rs.getInt(1)));

            rs = stmt.executeQuery("SELECT COUNT(*) FROM layanan");
            if (rs.next()) lblTotalLayanan.setText(String.valueOf(rs.getInt(1)));

            rs = stmt.executeQuery("SELECT COUNT(*) FROM pelanggan");
            if (rs.next()) lblTotalPelanggan.setText(String.valueOf(rs.getInt(1)));

            rs = stmt.executeQuery("SELECT COUNT(*), COALESCE(SUM(harga),0) FROM transaksi");
            if (rs.next()) {
                lblTotalTransaksi.setText(String.valueOf(rs.getInt(1)));
                lblTotalPendapatan.setText(String.format("Rp %,.0f", rs.getDouble(2)));
            }
        } catch (SQLException e) {
            System.out.println("Info Dashboard (MySQL): " + e.getMessage());
        }
    }

    // ========================================================
    // 2. PANEL BARBER (Pengganti barber.php)
    // ========================================================
    private JPanel buatPanelBarber() {
        JPanel panel = new JPanel(new BorderLayout(15, 15));
        panel.setBackground(COLOR_BG);
        panel.setBorder(new EmptyBorder(20, 25, 20, 25));

        JLabel title = new JLabel("Data Barber");
        title.setFont(new Font("SansSerif", Font.BOLD, 22));
        panel.add(title, BorderLayout.NORTH);

        JPanel form = new JPanel(new GridLayout(2, 4, 10, 10));
        form.setBackground(Color.WHITE);
        form.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createTitledBorder("Tambah Barber Baru"),
                new EmptyBorder(10, 10, 10, 10)
        ));

        txtBarberNama = new JTextField();
        txtBarberTelp = new JTextField();
        txtBarberSpesialis = new JTextField();
        JButton btnTambah = new JButton("Simpan Barber");
        btnTambah.setBackground(COLOR_PRIMARY);
        btnTambah.setForeground(Color.WHITE);

        form.add(new JLabel("Nama Barber:"));
        form.add(new JLabel("No. HP:"));
        form.add(new JLabel("Spesialis:"));
        form.add(new JLabel(""));
        form.add(txtBarberNama);
        form.add(txtBarberTelp);
        form.add(txtBarberSpesialis);
        form.add(btnTambah);

        modelBarber = new DefaultTableModel(new String[]{"ID", "Nama Barber", "No. HP", "Spesialis"}, 0);
        JTable table = new JTable(modelBarber);

        JButton btnHapus = new JButton("Hapus Baris Terpilih");
        btnHapus.setBackground(COLOR_DANGER);
        btnHapus.setForeground(Color.WHITE);

        btnTambah.addActionListener(e -> {
            String nama = txtBarberNama.getText().trim();
            if (nama.isEmpty()) { JOptionPane.showMessageDialog(this, "Nama barber wajib diisi!"); return; }
            try (Connection conn = getConnection();
                 PreparedStatement ps = conn.prepareStatement("INSERT INTO barber (nama_barber, no_hp, spesialis) VALUES (?, ?, ?)")) {
                ps.setString(1, nama);
                ps.setString(2, txtBarberTelp.getText().trim());
                ps.setString(3, txtBarberSpesialis.getText().trim());
                ps.executeUpdate();
                txtBarberNama.setText(""); txtBarberTelp.setText(""); txtBarberSpesialis.setText("");
                muatDataBarber();
            } catch (SQLException ex) {
                tampilErrorDB(ex);
            }
        });

        btnHapus.addActionListener(e -> {
            int row = table.getSelectedRow();
            if (row == -1) return;
            int id = Integer.parseInt(modelBarber.getValueAt(row, 0).toString());
            try (Connection conn = getConnection();
                 PreparedStatement ps = conn.prepareStatement("DELETE FROM barber WHERE id = ?")) {
                ps.setInt(1, id);
                ps.executeUpdate();
                muatDataBarber();
            } catch (SQLException ex) {
                tampilErrorDB(ex);
            }
        });

        JPanel center = new JPanel(new BorderLayout(10, 10));
        center.setBackground(COLOR_BG);
        center.add(form, BorderLayout.NORTH);
        center.add(new JScrollPane(table), BorderLayout.CENTER);
        center.add(btnHapus, BorderLayout.SOUTH);

        panel.add(center, BorderLayout.CENTER);
        return panel;
    }

    private void muatDataBarber() {
        modelBarber.setRowCount(0);
        try (Connection conn = getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery("SELECT * FROM barber ORDER BY id DESC")) {
            while (rs.next()) {
                modelBarber.addRow(new Object[]{
                        rs.getInt("id"),
                        rs.getString("nama_barber"),
                        rs.getString("no_hp"),
                        rs.getString("spesialis")
                });
            }
        } catch (SQLException e) {
            System.out.println("Info Barber: " + e.getMessage());
        }
    }

    // ========================================================
    // 3. PANEL LAYANAN (Pengganti layanan.php)
    // ========================================================
    private JPanel buatPanelLayanan() {
        JPanel panel = new JPanel(new BorderLayout(15, 15));
        panel.setBackground(COLOR_BG);
        panel.setBorder(new EmptyBorder(20, 25, 20, 25));

        JLabel title = new JLabel("Data Layanan");
        title.setFont(new Font("SansSerif", Font.BOLD, 22));
        panel.add(title, BorderLayout.NORTH);

        JPanel form = new JPanel(new GridLayout(2, 4, 10, 10));
        form.setBackground(Color.WHITE);
        form.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createTitledBorder("Tambah Layanan Baru"),
                new EmptyBorder(10, 10, 10, 10)
        ));

        txtLayananNama = new JTextField();
        txtLayananHarga = new JTextField();
        txtLayananDurasi = new JTextField();
        JButton btnTambah = new JButton("Simpan Layanan");
        btnTambah.setBackground(COLOR_SUCCESS);
        btnTambah.setForeground(Color.WHITE);

        form.add(new JLabel("Nama Layanan:"));
        form.add(new JLabel("Harga (Rp):"));
        form.add(new JLabel("Durasi (Menit):"));
        form.add(new JLabel(""));
        form.add(txtLayananNama);
        form.add(txtLayananHarga);
        form.add(txtLayananDurasi);
        form.add(btnTambah);

        modelLayanan = new DefaultTableModel(new String[]{"ID", "Nama Layanan", "Harga (Rp)", "Durasi (Menit)"}, 0);
        JTable table = new JTable(modelLayanan);

        JButton btnHapus = new JButton("Hapus Baris Terpilih");
        btnHapus.setBackground(COLOR_DANGER);
        btnHapus.setForeground(Color.WHITE);

        btnTambah.addActionListener(e -> {
            String nama = txtLayananNama.getText().trim();
            if (nama.isEmpty()) { JOptionPane.showMessageDialog(this, "Nama layanan wajib diisi!"); return; }
            try {
                double harga = Double.parseDouble(txtLayananHarga.getText().trim());
                int durasi = Integer.parseInt(txtLayananDurasi.getText().trim());
                try (Connection conn = getConnection();
                     PreparedStatement ps = conn.prepareStatement("INSERT INTO layanan (nama_layanan, harga, durasi_menit) VALUES (?, ?, ?)")) {
                    ps.setString(1, nama);
                    ps.setDouble(2, harga);
                    ps.setInt(3, durasi);
                    ps.executeUpdate();
                    txtLayananNama.setText(""); txtLayananHarga.setText(""); txtLayananDurasi.setText("");
                    muatDataLayanan();
                }
            } catch (NumberFormatException nfe) {
                JOptionPane.showMessageDialog(this, "Harga dan Durasi harus berupa angka!");
            } catch (SQLException ex) {
                tampilErrorDB(ex);
            }
        });

        btnHapus.addActionListener(e -> {
            int row = table.getSelectedRow();
            if (row == -1) return;
            int id = Integer.parseInt(modelLayanan.getValueAt(row, 0).toString());
            try (Connection conn = getConnection();
                 PreparedStatement ps = conn.prepareStatement("DELETE FROM layanan WHERE id = ?")) {
                ps.setInt(1, id);
                ps.executeUpdate();
                muatDataLayanan();
            } catch (SQLException ex) {
                tampilErrorDB(ex);
            }
        });

        JPanel center = new JPanel(new BorderLayout(10, 10));
        center.setBackground(COLOR_BG);
        center.add(form, BorderLayout.NORTH);
        center.add(new JScrollPane(table), BorderLayout.CENTER);
        center.add(btnHapus, BorderLayout.SOUTH);

        panel.add(center, BorderLayout.CENTER);
        return panel;
    }

    private void muatDataLayanan() {
        modelLayanan.setRowCount(0);
        try (Connection conn = getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery("SELECT * FROM layanan ORDER BY id DESC")) {
            while (rs.next()) {
                modelLayanan.addRow(new Object[]{
                        rs.getInt("id"),
                        rs.getString("nama_layanan"),
                        String.format("%,.0f", rs.getDouble("harga")),
                        rs.getInt("durasi_menit")
                });
            }
        } catch (SQLException e) {
            System.out.println("Info Layanan: " + e.getMessage());
        }
    }

    // ========================================================
    // 4. PANEL PELANGGAN (Pengganti pelanggan.php)
    // ========================================================
    private JPanel buatPanelPelanggan() {
        JPanel panel = new JPanel(new BorderLayout(15, 15));
        panel.setBackground(COLOR_BG);
        panel.setBorder(new EmptyBorder(20, 25, 20, 25));

        JLabel title = new JLabel("Data Pelanggan");
        title.setFont(new Font("SansSerif", Font.BOLD, 22));
        panel.add(title, BorderLayout.NORTH);

        JPanel form = new JPanel(new GridLayout(2, 4, 10, 10));
        form.setBackground(Color.WHITE);
        form.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createTitledBorder("Tambah Pelanggan Baru"),
                new EmptyBorder(10, 10, 10, 10)
        ));

        txtPelangganNama = new JTextField();
        txtPelangganTelp = new JTextField();
        txtPelangganAlamat = new JTextField();
        JButton btnTambah = new JButton("Simpan Pelanggan");
        btnTambah.setBackground(COLOR_PRIMARY);
        btnTambah.setForeground(Color.WHITE);

        form.add(new JLabel("Nama Pelanggan:"));
        form.add(new JLabel("No. HP:"));
        form.add(new JLabel("Alamat:"));
        form.add(new JLabel(""));
        form.add(txtPelangganNama);
        form.add(txtPelangganTelp);
        form.add(txtPelangganAlamat);
        form.add(btnTambah);

        modelPelanggan = new DefaultTableModel(new String[]{"ID", "Nama Pelanggan", "No. HP", "Alamat"}, 0);
        JTable table = new JTable(modelPelanggan);

        JButton btnHapus = new JButton("Hapus Baris Terpilih");
        btnHapus.setBackground(COLOR_DANGER);
        btnHapus.setForeground(Color.WHITE);

        btnTambah.addActionListener(e -> {
            String nama = txtPelangganNama.getText().trim();
            if (nama.isEmpty()) { JOptionPane.showMessageDialog(this, "Nama pelanggan wajib diisi!"); return; }
            try (Connection conn = getConnection();
                 PreparedStatement ps = conn.prepareStatement("INSERT INTO pelanggan (nama_pelanggan, no_hp, alamat) VALUES (?, ?, ?)")) {
                ps.setString(1, nama);
                ps.setString(2, txtPelangganTelp.getText().trim());
                ps.setString(3, txtPelangganAlamat.getText().trim());
                ps.executeUpdate();
                txtPelangganNama.setText(""); txtPelangganTelp.setText(""); txtPelangganAlamat.setText("");
                muatDataPelanggan();
            } catch (SQLException ex) {
                tampilErrorDB(ex);
            }
        });

        btnHapus.addActionListener(e -> {
            int row = table.getSelectedRow();
            if (row == -1) return;
            int id = Integer.parseInt(modelPelanggan.getValueAt(row, 0).toString());
            try (Connection conn = getConnection();
                 PreparedStatement ps = conn.prepareStatement("DELETE FROM pelanggan WHERE id = ?")) {
                ps.setInt(1, id);
                ps.executeUpdate();
                muatDataPelanggan();
            } catch (SQLException ex) {
                tampilErrorDB(ex);
            }
        });

        JPanel center = new JPanel(new BorderLayout(10, 10));
        center.setBackground(COLOR_BG);
        center.add(form, BorderLayout.NORTH);
        center.add(new JScrollPane(table), BorderLayout.CENTER);
        center.add(btnHapus, BorderLayout.SOUTH);

        panel.add(center, BorderLayout.CENTER);
        return panel;
    }

    private void muatDataPelanggan() {
        modelPelanggan.setRowCount(0);
        try (Connection conn = getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery("SELECT * FROM pelanggan ORDER BY id DESC")) {
            while (rs.next()) {
                modelPelanggan.addRow(new Object[]{
                        rs.getInt("id"),
                        rs.getString("nama_pelanggan"),
                        rs.getString("no_hp"),
                        rs.getString("alamat")
                });
            }
        } catch (SQLException e) {
            System.out.println("Info Pelanggan: " + e.getMessage());
        }
    }

    // ========================================================
    // 5. PANEL TRANSAKSI & CETAK STRUK (Pengganti transaksi.php)
    // ========================================================
    private JPanel buatPanelTransaksi() {
        JPanel panel = new JPanel(new BorderLayout(15, 15));
        panel.setBackground(COLOR_BG);
        panel.setBorder(new EmptyBorder(20, 25, 20, 25));

        JLabel title = new JLabel("Transaksi & Cetak Struk");
        title.setFont(new Font("SansSerif", Font.BOLD, 22));
        panel.add(title, BorderLayout.NORTH);

        JPanel topGrid = new JPanel(new GridLayout(1, 2, 15, 0));
        topGrid.setBackground(COLOR_BG);

        // Form Input
        JPanel form = new JPanel(new GridBagLayout());
        form.setBackground(Color.WHITE);
        form.setBorder(BorderFactory.createTitledBorder("Input Transaksi"));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 8, 6, 8);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        cbTransPelanggan = new JComboBox<>();
        cbTransBarber = new JComboBox<>();
        cbTransLayanan = new JComboBox<>();
        cbTransMetode = new JComboBox<>(new String[]{"Cash", "QRIS", "Transfer"});
        lblTransHarga = new JLabel("Rp 0");
        lblTransHarga.setFont(new Font("SansSerif", Font.BOLD, 16));
        lblTransHarga.setForeground(COLOR_SUCCESS);

        gbc.gridx = 0; gbc.gridy = 0; form.add(new JLabel("Pelanggan:"), gbc);
        gbc.gridx = 1; form.add(cbTransPelanggan, gbc);

        gbc.gridx = 0; gbc.gridy = 1; form.add(new JLabel("Barber:"), gbc);
        gbc.gridx = 1; form.add(cbTransBarber, gbc);

        gbc.gridx = 0; gbc.gridy = 2; form.add(new JLabel("Layanan:"), gbc);
        gbc.gridx = 1; form.add(cbTransLayanan, gbc);

        gbc.gridx = 0; gbc.gridy = 3; form.add(new JLabel("Metode Bayar:"), gbc);
        gbc.gridx = 1; form.add(cbTransMetode, gbc);

        gbc.gridx = 0; gbc.gridy = 4; form.add(new JLabel("Total Harga:"), gbc);
        gbc.gridx = 1; form.add(lblTransHarga, gbc);

        JButton btnProses = new JButton("Proses & Cetak Struk");
        btnProses.setBackground(COLOR_PRIMARY);
        btnProses.setForeground(Color.WHITE);
        gbc.gridx = 0; gbc.gridy = 5; gbc.gridwidth = 2;
        form.add(btnProses, gbc);

        cbTransLayanan.addActionListener(e -> updateHargaTerpilih());
        btnProses.addActionListener(e -> prosesTransaksi());

        // Struk
        JPanel strukPanel = new JPanel(new BorderLayout());
        strukPanel.setBackground(Color.WHITE);
        strukPanel.setBorder(BorderFactory.createTitledBorder("Preview Struk Pembayaran"));
        txtStruk = new JTextArea();
        txtStruk.setEditable(false);
        txtStruk.setFont(new Font("Monospaced", Font.PLAIN, 12));
        strukPanel.add(new JScrollPane(txtStruk), BorderLayout.CENTER);

        topGrid.add(form);
        topGrid.add(strukPanel);

        // Tabel Transaksi
        modelTransaksi = new DefaultTableModel(new String[]{"Kode", "Pelanggan", "Barber", "Layanan", "Harga (Rp)", "Metode", "Tanggal"}, 0);
        JTable tblTrans = new JTable(modelTransaksi);
        JScrollPane scroll = new JScrollPane(tblTrans);
        scroll.setPreferredSize(new Dimension(0, 200));
        scroll.setBorder(BorderFactory.createTitledBorder("Daftar Transaksi Terbaru"));

        panel.add(topGrid, BorderLayout.CENTER);
        panel.add(scroll, BorderLayout.SOUTH);
        return panel;
    }

    private void isiComboTransaksi() {
        cbTransPelanggan.removeAllItems();
        cbTransBarber.removeAllItems();
        cbTransLayanan.removeAllItems();
        try (Connection conn = getConnection(); Statement stmt = conn.createStatement()) {
            ResultSet rs = stmt.executeQuery("SELECT nama_pelanggan FROM pelanggan ORDER BY nama_pelanggan");
            while (rs.next()) cbTransPelanggan.addItem(rs.getString(1));

            rs = stmt.executeQuery("SELECT nama_barber FROM barber ORDER BY nama_barber");
            while (rs.next()) cbTransBarber.addItem(rs.getString(1));

            rs = stmt.executeQuery("SELECT nama_layanan, harga FROM layanan ORDER BY nama_layanan");
            while (rs.next()) {
                cbTransLayanan.addItem(rs.getString(1) + " - " + (long) rs.getDouble(2));
            }
            updateHargaTerpilih();
        } catch (SQLException e) {
            System.out.println("Info Combo: " + e.getMessage());
        }
    }

    private void updateHargaTerpilih() {
        Object sel = cbTransLayanan.getSelectedItem();
        if (sel != null && sel.toString().contains(" - ")) {
            String[] parts = sel.toString().split(" - ");
            double harga = Double.parseDouble(parts[1]);
            lblTransHarga.setText(String.format("Rp %,.0f", harga));
        } else {
            lblTransHarga.setText("Rp 0");
        }
    }

    private void prosesTransaksi() {
        if (cbTransPelanggan.getSelectedItem() == null || cbTransBarber.getSelectedItem() == null || cbTransLayanan.getSelectedItem() == null) {
            JOptionPane.showMessageDialog(this, "Pastikan data Pelanggan, Barber, dan Layanan sudah tersedia di database!");
            return;
        }
        String pelanggan = cbTransPelanggan.getSelectedItem().toString();
        String barber = cbTransBarber.getSelectedItem().toString();
        String[] layParts = cbTransLayanan.getSelectedItem().toString().split(" - ");
        String layanan = layParts[0];
        double harga = Double.parseDouble(layParts[1]);
        String metode = cbTransMetode.getSelectedItem().toString();
        String kode = "TRX-" + System.currentTimeMillis() % 100000;

        TransaksiBarber trx = new TransaksiBarber(kode, pelanggan, barber, layanan, harga, metode);
        txtStruk.setText(trx.buatTeksStruk());

        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(
                     "INSERT INTO transaksi (kode_transaksi, nama_pelanggan, nama_barber, layanan, harga, metode_bayar) VALUES (?, ?, ?, ?, ?, ?)")) {
            ps.setString(1, kode);
            ps.setString(2, pelanggan);
            ps.setString(3, barber);
            ps.setString(4, layanan);
            ps.setDouble(5, harga);
            ps.setString(6, metode);
            ps.executeUpdate();
            JOptionPane.showMessageDialog(this, "Transaksi berhasil disimpan & struk dicetak!");
            muatDataTransaksi();
        } catch (SQLException ex) {
            tampilErrorDB(ex);
        }
    }

    private void muatDataTransaksi() {
        modelTransaksi.setRowCount(0);
        try (Connection conn = getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery("SELECT * FROM transaksi ORDER BY id DESC")) {
            while (rs.next()) {
                modelTransaksi.addRow(new Object[]{
                        rs.getString("kode_transaksi"),
                        rs.getString("nama_pelanggan"),
                        rs.getString("nama_barber"),
                        rs.getString("layanan"),
                        String.format("%,.0f", rs.getDouble("harga")),
                        rs.getString("metode_bayar"),
                        rs.getString("tanggal")
                });
            }
        } catch (SQLException e) {
            System.out.println("Info Transaksi: " + e.getMessage());
        }
    }

    // ========================================================
    // 6. PANEL LAPORAN KEUANGAN (Pengganti laporan.php)
    // ========================================================
    private JPanel buatPanelLaporan() {
        JPanel panel = new JPanel(new BorderLayout(15, 15));
        panel.setBackground(COLOR_BG);
        panel.setBorder(new EmptyBorder(20, 25, 20, 25));

        JLabel title = new JLabel("Laporan Keuangan");
        title.setFont(new Font("SansSerif", Font.BOLD, 22));
        panel.add(title, BorderLayout.NORTH);

        modelLaporan = new DefaultTableModel(new String[]{"Kode", "Tanggal", "Pelanggan", "Barber", "Layanan", "Metode", "Harga (Rp)"}, 0);
        JTable table = new JTable(modelLaporan);

        lblLaporanTotal = new JLabel("Total Pendapatan: Rp 0");
        lblLaporanTotal.setFont(new Font("SansSerif", Font.BOLD, 20));
        lblLaporanTotal.setForeground(COLOR_SUCCESS);
        lblLaporanTotal.setHorizontalAlignment(SwingConstants.RIGHT);

        JButton btnRefresh = new JButton("Refresh Laporan");
        btnRefresh.addActionListener(e -> muatLaporan());

        JPanel footer = new JPanel(new BorderLayout());
        footer.setBackground(COLOR_BG);
        footer.add(btnRefresh, BorderLayout.WEST);
        footer.add(lblLaporanTotal, BorderLayout.EAST);

        panel.add(new JScrollPane(table), BorderLayout.CENTER);
        panel.add(footer, BorderLayout.SOUTH);
        return panel;
    }

    private void muatLaporan() {
        modelLaporan.setRowCount(0);
        double total = 0;
        try (Connection conn = getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery("SELECT * FROM transaksi ORDER BY id DESC")) {
            while (rs.next()) {
                double harga = rs.getDouble("harga");
                total += harga;
                modelLaporan.addRow(new Object[]{
                        rs.getString("kode_transaksi"),
                        rs.getString("tanggal"),
                        rs.getString("nama_pelanggan"),
                        rs.getString("nama_barber"),
                        rs.getString("layanan"),
                        rs.getString("metode_bayar"),
                        String.format("%,.0f", harga)
                });
            }
            lblLaporanTotal.setText(String.format("Total Pendapatan: Rp %,.0f", total));
        } catch (SQLException e) {
            System.out.println("Info Laporan: " + e.getMessage());
        }
    }

    private void tampilErrorDB(SQLException ex) {
        JOptionPane.showMessageDialog(this, "Database Error:\n" + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            new BarbershopPOSApp().setVisible(true);
        });
    }
}
