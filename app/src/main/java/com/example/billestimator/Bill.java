package com.example.billestimator;

/** Model untuk satu rekod bil dalam database. */
public class Bill {

    private long id;
    private String month;
    private int monthNo;      // 1 = January ... 12 = December (untuk susun ikut bulan)
    private int unit;
    private double rebate;    // dalam peratus, contoh 5.0 = 5%
    private double totalCharges;
    private double finalCost;

    /** Untuk rekod baru (belum ada id). */
    public Bill(String month, int monthNo, int unit, double rebate,
                double totalCharges, double finalCost) {
        this(-1, month, monthNo, unit, rebate, totalCharges, finalCost);
    }

    /** Untuk rekod yang dibaca dari database. */
    public Bill(long id, String month, int monthNo, int unit, double rebate,
                double totalCharges, double finalCost) {
        this.id = id;
        this.month = month;
        this.monthNo = monthNo;
        this.unit = unit;
        this.rebate = rebate;
        this.totalCharges = totalCharges;
        this.finalCost = finalCost;
    }

    /** Kemas kini semua nilai sekali gus (digunakan di DetailActivity). */
    public void update(String month, int monthNo, int unit, double rebate,
                       double totalCharges, double finalCost) {
        this.month = month;
        this.monthNo = monthNo;
        this.unit = unit;
        this.rebate = rebate;
        this.totalCharges = totalCharges;
        this.finalCost = finalCost;
    }

    public long getId() { return id; }
    public String getMonth() { return month; }
    public int getMonthNo() { return monthNo; }
    public int getUnit() { return unit; }
    public double getRebate() { return rebate; }
    public double getTotalCharges() { return totalCharges; }
    public double getFinalCost() { return finalCost; }
}
