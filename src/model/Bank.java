package model;

/**
 * Metode pembayaran menggunakan transfer bank.
 */
public class Bank extends Pembayaran {

    /** Nama bank tujuan. */
    private final String namaBank;

    /** Nomor rekening tujuan. */
    private final String nomorRekening;

    /** Nama pemilik rekening. */
    private final String atasNama;

    /**
     * Membuat metode pembayaran bank dengan data default.
     */
    public Bank() {
        this("BCA", "1234567890", "Mykomos");
    }

    /**
     * Membuat metode pembayaran bank.
     *
     * @param namaBank      nama bank tujuan
     * @param nomorRekening nomor rekening tujuan
     * @param atasNama      nama pemilik rekening
     */
    public Bank(String namaBank, String nomorRekening, String atasNama) {
        this.namaBank = (namaBank == null || namaBank.trim().isEmpty()) ? "BCA" : namaBank.trim();
        this.nomorRekening = (nomorRekening == null || nomorRekening.trim().isEmpty()) ? "-" : nomorRekening.trim();
        this.atasNama = (atasNama == null || atasNama.trim().isEmpty()) ? "Mykomos" : atasNama.trim();
    }

    /**
     * Mengembalikan nama metode pembayaran.
     *
     * @return nama metode
     */
    @Override
    public String getNama() {
        return "Bank";
    }

    /**
     * Mengembalikan nama bank tujuan.
     *
     * @return nama bank
     */
    public String getNamaBank() {
        return namaBank;
    }

    /**
     * Mengembalikan nomor rekening tujuan.
     *
     * @return nomor rekening
     */
    public String getNomorRekening() {
        return nomorRekening;
    }

    /**
     * Mengembalikan nama pemilik rekening.
     *
     * @return atas nama
     */
    public String getAtasNama() {
        return atasNama;
    }

    /**
     * Mengembalikan instruksi pembayaran transfer bank.
     *
     * @param total total tagihan
     * @return instruksi pembayaran
     */
    @Override
    public String getInstruksi(int total) {
        return "Transfer ke " + namaBank + " " + nomorRekening + " a.n. " + atasNama
                + " sebesar Rp" + total + ".";
    }

    /**
     * Memproses pembayaran transfer bank.
     *
     * @param total total tagihan
     * @return {@code true} jika valid untuk diproses
     * @throws IllegalArgumentException jika total tidak valid
     */
    @Override
    public boolean proses(int total) {
        super.proses(total);
        return true;
    }
}
