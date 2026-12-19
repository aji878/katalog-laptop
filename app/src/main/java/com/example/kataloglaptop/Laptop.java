package com.example.kataloglaptop;

/** Model data satu laptop di katalog. */
public class Laptop {

    public final int id;
    public final String name;
    public final String processor;
    public final int ramGb;
    public final String storageLabel;   // contoh: "SSD 512 GB"
    public final int storageGb;         // dipakai untuk membandingkan
    public final double screenInch;
    public final int batteryHours;
    public final double weightKg;
    public final int price;             // dalam rupiah
    public final int stock;
    public final boolean goodScreen;
    public final int thumbColor;
    /** Skor dasar kecocokan per kebutuhan: 0 Kuliah, 1 Gaming, 2 Desain & Video, 3 Kantor. */
    public final int[] needScores;
    /** Merek (diisi admin; kosong untuk data dari JSON awal). */
    public final String brand;
    /** Lokasi foto di server, relatif (mis. "uploads/ab12.jpg"); kosong = tanpa foto. */
    public final String photo;

    public Laptop(int id, String name, String processor, int ramGb, String storageLabel,
                  int storageGb, double screenInch, int batteryHours, double weightKg,
                  int price, int stock, boolean goodScreen, int thumbColor, int[] needScores) {
        this(id, name, "", processor, ramGb, storageLabel, storageGb, screenInch, batteryHours,
                weightKg, price, stock, goodScreen, thumbColor, needScores);
    }

    public Laptop(int id, String name, String brand, String processor, int ramGb,
                  String storageLabel, int storageGb, double screenInch, int batteryHours,
                  double weightKg, int price, int stock, boolean goodScreen, int thumbColor,
                  int[] needScores) {
        this(id, name, brand, processor, ramGb, storageLabel, storageGb, screenInch, batteryHours,
                weightKg, price, stock, goodScreen, thumbColor, needScores, "");
    }

    public Laptop(int id, String name, String brand, String processor, int ramGb,
                  String storageLabel, int storageGb, double screenInch, int batteryHours,
                  double weightKg, int price, int stock, boolean goodScreen, int thumbColor,
                  int[] needScores, String photo) {
        this.photo = photo == null ? "" : photo;
        this.brand = brand == null ? "" : brand;
        this.id = id;
        this.name = name;
        this.processor = processor;
        this.ramGb = ramGb;
        this.storageLabel = storageLabel;
        this.storageGb = storageGb;
        this.screenInch = screenInch;
        this.batteryHours = batteryHours;
        this.weightKg = weightKg;
        this.price = price;
        this.stock = stock;
        this.goodScreen = goodScreen;
        this.thumbColor = thumbColor;
        this.needScores = needScores;
    }

    /** Salinan laptop dengan stok baru. */
    public Laptop withStock(int newStock) {
        return new Laptop(id, name, brand, processor, ramGb, storageLabel, storageGb, screenInch,
                batteryHours, weightKg, price, Math.max(0, newStock), goodScreen, thumbColor,
                needScores, photo);
    }
}
