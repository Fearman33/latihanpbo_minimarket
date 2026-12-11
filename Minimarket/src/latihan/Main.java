package latihan;

import java.util.Scanner;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.text.NumberFormat;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

public class Main {

    public static void main(String[] args) {

        Scanner input = new Scanner(System.in);

        NumberFormat rupiah = NumberFormat.getInstance(
                new Locale("id", "ID")
        );

        DateTimeFormatter tanggalFormat
                = DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm:ss");

        int menu;
        int nomorTransaksi = 1;

        do {

            System.out.println("\n=== MENU UTAMA ===");
            System.out.println("1. Tambah Barang");
            System.out.println("2. Transaksi Penjualan");
            System.out.println("3. Keluar");
            System.out.print("Pilih Menu: ");

            try {
                menu = Integer.parseInt(input.nextLine().trim());
            } catch (NumberFormatException e) {
                System.out.println("Masukkan angka yang benar!");
                menu = 0;
                continue;
            }

            switch (menu) {

                // =================================
                // 1. TAMBAH BARANG
                // =================================
                case 1:

                    System.out.println("\n=== INPUT DATA BARANG ===");

                    System.out.print("ID Barang   : ");
                    String id = input.nextLine();

                    System.out.print("Nama Barang : ");
                    String nama = input.nextLine();

                    double harga;
                    int stok;

                    try {
                        System.out.print("Harga       : ");
                        harga = Double.parseDouble(input.nextLine());

                        System.out.print("Stok        : ");
                        stok = Integer.parseInt(input.nextLine());

                        if (harga < 0 || stok < 0) {
                            System.out.println("Harga dan stok tidak boleh negatif!");
                            break;
                        }

                    } catch (NumberFormatException e) {
                        System.out.println("Harga dan stok harus berupa angka!");
                        break;
                    }

                    try {

                        Connection conn = KoneksiDB.getConnection();

                        String sql = "INSERT INTO barang "
                                + "(id_barang, nama_barang, harga, stok) "
                                + "VALUES (?, ?, ?, ?)";

                        PreparedStatement ps
                                = conn.prepareStatement(sql);

                        ps.setString(1, id);
                        ps.setString(2, nama);
                        ps.setDouble(3, harga);
                        ps.setInt(4, stok);

                        ps.executeUpdate();

                        System.out.println("\nID Barang   : " + id);
                        System.out.println("Nama Barang : " + nama);
                        System.out.println("Harga       : Rp " + rupiah.format(harga));
                        System.out.println("Stok        : " + stok);

                        System.out.println("Data barang berhasil disimpan!");

                        ps.close();
                        conn.close();

                    } catch (SQLException e) {
                        System.out.println("Gagal menyimpan data: " + e.getMessage());
                    }

                    break;

                // =================================
                // 2. TRANSAKSI PENJUALAN
                // =================================
                case 2:

                    System.out.println("\n=== TRANSAKSI PENJUALAN ===");

                    System.out.print("Pilih Paket Bundling? (Y/T): ");
                    String bundling = input.nextLine();

                    String item = "";
                    String paket = "-";
                    double total = 0;
                    int jumlah = 1;

                    String idBarang = "";

                    try {

                        Connection conn = KoneksiDB.getConnection();

                        // =================================
                        // PILIH BUNDLING
                        // =================================
                        if (bundling.equalsIgnoreCase("Y")) {

                            System.out.println("\n=== MENU PAKET BUNDLING ===");
                            System.out.println("1. Hemat Sehat (Aqua + Roti) - Rp 8.000");

                            System.out.print("Pilih Paket: ");
                            int pilihanPaket = Integer.parseInt(input.nextLine());

                            if (pilihanPaket == 1) {

                                paket = "Hemat Sehat";
                                item = "Aqua + Roti";
                                total = 8000;

                            } else {

                                System.out.println("Paket tidak tersedia!");
                                conn.close();
                                break;
                            }

                        } // =================================
                        // PILIH BARANG BIASA
                        // =================================
                        else if (bundling.equalsIgnoreCase("T")) {

                            String sql = "SELECT * FROM barang ORDER BY id_barang";

                            PreparedStatement ps = conn.prepareStatement(sql);
                            ResultSet rs = ps.executeQuery();

                            System.out.println("\n=== DAFTAR BARANG ===");

                            System.out.printf(
                                    "%-5s %-12s %-20s %-15s %-10s%n",
                                    "No", "ID Barang", "Nama Barang", "Harga", "Stok"
                            );

                            System.out.println(
                                    "----------------------------------------------------------------"
                            );

                            int nomor = 1;

                            while (rs.next()) {

                                System.out.printf(
                                        "%-5d %-12s %-20s %-15s %-10d%n",
                                        nomor,
                                        rs.getString("id_barang"),
                                        rs.getString("nama_barang"),
                                        rupiah.format(rs.getDouble("harga")),
                                        rs.getInt("stok")
                                );

                                nomor++;
                            }

                            rs.close();
                            ps.close();

                            if (nomor == 1) {
                                System.out.println("Belum ada barang!");
                                conn.close();
                                break;
                            }

                            System.out.print("\nPilih Barang: ");
                            int pilihan = Integer.parseInt(input.nextLine());

                            if (pilihan < 1 || pilihan >= nomor) {
                                System.out.println("Pilihan tidak tersedia!");
                                conn.close();
                                break;
                            }

                            sql = "SELECT * FROM barang ORDER BY id_barang LIMIT 1 OFFSET ?";

                            ps = conn.prepareStatement(sql);
                            ps.setInt(1, pilihan - 1);

                            rs = ps.executeQuery();

                            rs.next();

                            idBarang = rs.getString("id_barang");
                            String namaBarang = rs.getString("nama_barang");
                            double hargaBarang = rs.getDouble("harga");
                            int stokBarang = rs.getInt("stok");

                            rs.close();
                            ps.close();

                            System.out.println("\nBarang Dipilih : " + namaBarang);
                            System.out.println("Harga          : Rp " + rupiah.format(hargaBarang));
                            System.out.println("Stok           : " + stokBarang);

                            System.out.print("Jumlah Beli    : ");
                            jumlah = Integer.parseInt(input.nextLine());

                            if (jumlah <= 0 || jumlah > stokBarang) {
                                System.out.println("Jumlah tidak valid atau stok tidak cukup!");
                                conn.close();
                                break;
                            }

                            item = namaBarang + " x " + jumlah;
                            total = hargaBarang * jumlah;

                        } else {

                            System.out.println("Pilihan hanya Y atau T!");
                            conn.close();
                            break;
                        }

                        // =================================
                        // MEMBER DAN DISKON
                        // =================================
                        System.out.print("\nKode Member (kosong jika non-member): ");
                        String member = input.nextLine();

                        double diskon = 0;

                        if (!member.isEmpty()) {
                            diskon = total * 0.10;
                        }

                        double totalBayar = total - diskon;

                        System.out.println("\n=== RINCIAN PEMBAYARAN ===");
                        System.out.println("Item          : " + item);
                        System.out.println("Paket         : " + paket);
                        System.out.println("Total Belanja : Rp " + rupiah.format(total));
                        System.out.println("Diskon Member : Rp " + rupiah.format(diskon));
                        System.out.println("Total Bayar   : Rp " + rupiah.format(totalBayar));

                        System.out.print("Metode Bayar (Tunai/Transfer): ");
                        String metode = input.nextLine();

                        // =================================
                        // UPDATE STOK BARANG BIASA
                        // =================================
                        if (bundling.equalsIgnoreCase("T")) {

                            String sql = "UPDATE barang SET stok = stok - ? "
                                    + "WHERE id_barang = ? AND stok >= ?";

                            PreparedStatement ps = conn.prepareStatement(sql);

                            ps.setInt(1, jumlah);
                            ps.setString(2, idBarang);
                            ps.setInt(3, jumlah);

                            int berhasil = ps.executeUpdate();

                            ps.close();

                            if (berhasil == 0) {
                                System.out.println("Gagal memperbarui stok!");
                                conn.close();
                                break;
                            }
                        }

                        conn.close();

                        // =================================
                        // STRUK TRANSAKSI
                        // =================================
                        System.out.println("\n=== STRUK TRANSAKSI ===");

                        System.out.println(
                                "No. Transaksi : TRS"
                                + String.format("%03d", nomorTransaksi)
                        );

                        System.out.println(
                                "Tanggal       : "
                                + LocalDateTime.now().format(tanggalFormat)
                        );

                        System.out.println(
                                "Member        : "
                                + (member.isEmpty() ? "Non-member" : member)
                        );

                        System.out.println("Item          : " + item);
                        System.out.println("Paket         : " + paket);
                        System.out.println("Total         : Rp " + rupiah.format(total));
                        System.out.println("Diskon        : Rp " + rupiah.format(diskon));
                        System.out.println("Bayar         : Rp " + rupiah.format(totalBayar));
                        System.out.println("Metode Bayar  : " + metode);

                        System.out.println("Terima Kasih...!");

                        nomorTransaksi++;

                    } catch (SQLException e) {

                        System.out.println("Kesalahan database: " + e.getMessage());

                    } catch (NumberFormatException e) {

                        System.out.println("Input angka tidak valid!");
                    }

                    break;

                // =================================
                // 3. KELUAR
                // =================================
                case 3:

                    System.out.println("Terima kasih, program selesai.");
                    break;

                default:

                    System.out.println("Pilihan tidak tersedia!");
            }

        } while (menu != 3);

        input.close();
    }
}
