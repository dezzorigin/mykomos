package model;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;

import model.exception.DataTidakDitemukanException;

/**
 * Pusat akses data aplikasi Mykomos.
 * <p>
 * Kelas ini menjadi jembatan antara file data dan model. UI tidak perlu membaca
 * file secara langsung; cukup melalui DataStore.
 * </p>
 */
public class DataStore {

    /** Path default file data barang (CSV). */
    public static final String DEFAULT_BARANG_CSV = "data/barang.csv";

    /**
     * Membuat DataStore baru.
     */
    public DataStore() {
        // Konstruktor default. Konfigurasi akun/login ditambahkan pada tahap model akun.
    }

    /**
     * Memuat katalog barang dari file CSV default ({@value #DEFAULT_BARANG_CSV}).
     *
     * @return ListBarang berisi data produk
     * @throws IOException                  jika file tidak bisa dibaca
     * @throws DataTidakDitemukanException jika data tidak valid/kosong
     */
    public ListBarang loadBarang() throws IOException, DataTidakDitemukanException {
        return loadBarang(DEFAULT_BARANG_CSV);
    }

    /**
     * Memuat katalog barang dari file CSV.
     * <p>
     * Format CSV yang diharapkan:
     * {@code id,nama,kategori,notes,harga,stok,foto}
     * </p>
     *
     * @param csvPath path file CSV
     * @return ListBarang berisi data produk
     * @throws IOException                  jika file tidak bisa dibaca
     * @throws DataTidakDitemukanException jika file kosong atau tidak berisi data barang
     */
    public ListBarang loadBarang(String csvPath) throws IOException, DataTidakDitemukanException {
        Path path = Paths.get(csvPath);
        if (!Files.exists(path)) {
            throw new IOException("File data barang tidak ditemukan: " + path.toAbsolutePath());
        }

        ListBarang listBarang = new ListBarang();
        try (BufferedReader reader = Files.newBufferedReader(path, StandardCharsets.UTF_8)) {
            String line;
            boolean header = true;
            while ((line = reader.readLine()) != null) {
                if (line.trim().isEmpty()) {
                    continue;
                }
                if (header) {
                    header = false;
                    // lewati baris header
                    if (line.toLowerCase().startsWith("id,")) {
                        continue;
                    }
                }
                Barang barang = parseBarangCsvLine(line);
                listBarang.tambah(barang);
            }
        }

        if (listBarang.isEmpty()) {
            throw new DataTidakDitemukanException("Data barang kosong pada file: " + csvPath);
        }
        return listBarang;
    }

    /**
     * Menyimpan katalog barang ke file CSV.
     *
     * @param listBarang daftar barang yang akan disimpan
     * @param csvPath    path file tujuan
     * @throws IOException jika file tidak bisa ditulis
     */
    public void simpanBarang(ListBarang listBarang, String csvPath) throws IOException {
        if (listBarang == null) {
            throw new IllegalArgumentException("ListBarang tidak boleh null.");
        }
        Path path = Paths.get(csvPath);
        Path parent = path.getParent();
        if (parent != null) {
            Files.createDirectories(parent);
        }

        try (BufferedWriter writer = Files.newBufferedWriter(path, StandardCharsets.UTF_8)) {
            writer.write("id,nama,kategori,notes,harga,stok,foto");
            writer.newLine();
            for (Barang b : listBarang.getSemua()) {
                writer.write(toCsvLine(b));
                writer.newLine();
            }
        }
    }

    /**
     * Mengurai satu baris CSV menjadi objek {@link Barang}.
     *
     * @param line baris CSV
     * @return objek Barang
     * @throws DataTidakDitemukanException jika format baris tidak valid
     */
    private Barang parseBarangCsvLine(String line) throws DataTidakDitemukanException {
        List<String> cols = parseCsvLine(line);
        if (cols.size() < 7) {
            throw new DataTidakDitemukanException("Format data barang tidak valid: " + line);
        }

        String id = cols.get(0).trim();
        String nama = cols.get(1).trim();
        String kategori = cols.get(2).trim();
        String notes = cols.get(3).trim();
        String hargaStr = cols.get(4).trim();
        String stokStr = cols.get(5).trim();
        String foto = cols.get(6).trim();

        if (id.isEmpty() || nama.isEmpty()) {
            throw new DataTidakDitemukanException("ID/nama barang tidak boleh kosong: " + line);
        }

        try {
            int harga = Integer.parseInt(hargaStr);
            int stok = Integer.parseInt(stokStr);
            return new Barang(id, nama, kategori, notes, harga, stok, foto);
        } catch (NumberFormatException e) {
            throw new DataTidakDitemukanException("Harga/stok barang tidak valid untuk id '" + id + "'.", e);
        }
    }

    /**
     * Parser CSV sederhana yang mendukung field dalam tanda kutip.
     *
     * @param line baris CSV
     * @return daftar kolom
     */
    private List<String> parseCsvLine(String line) {
        List<String> result = new ArrayList<>();
        StringBuilder current = new StringBuilder();
        boolean inQuotes = false;

        for (int i = 0; i < line.length(); i++) {
            char c = line.charAt(i);
            if (c == '"') {
                // handle escaped quote ""
                if (inQuotes && i + 1 < line.length() && line.charAt(i + 1) == '"') {
                    current.append('"');
                    i++;
                } else {
                    inQuotes = !inQuotes;
                }
            } else if (c == ',' && !inQuotes) {
                result.add(current.toString());
                current.setLength(0);
            } else {
                current.append(c);
            }
        }
        result.add(current.toString());
        return result;
    }

    /**
     * Mengubah objek Barang menjadi satu baris CSV.
     *
     * @param b barang
     * @return baris CSV
     */
    private String toCsvLine(Barang b) {
        return escapeCsv(b.getId()) + ","
                + escapeCsv(b.getNama()) + ","
                + escapeCsv(b.getKategori()) + ","
                + escapeCsv(b.getNotes()) + ","
                + b.getHarga() + ","
                + b.getStok() + ","
                + escapeCsv(b.getFoto());
    }

    /**
     * Meng-escape nilai untuk CSV.
     *
     * @param value nilai
     * @return nilai yang aman untuk CSV
     */
    private String escapeCsv(String value) {
        if (value == null) {
            return "";
        }
        boolean needQuotes = value.contains(",") || value.contains("\"") || value.contains("\n") || value.contains("\r");
        if (!needQuotes) {
            return value;
        }
        return "\"" + value.replace("\"", "\"\"") + "\"";
    }
}
