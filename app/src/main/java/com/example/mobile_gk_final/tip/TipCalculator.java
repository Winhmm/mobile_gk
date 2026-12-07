package com.example.mobile_gk_final.tip;

/** Model TipCalculator: tính giảm giá, tiền tip, tổng thanh toán và tiền mỗi người. */
public class TipCalculator {

    public static final double DEFAULT_BILL = 0;
    public static final double DEFAULT_DISCOUNT_PERCENT = 0;
    public static final double DEFAULT_TIP_PERCENT = 10;
    public static final int DEFAULT_PEOPLE = 1;
    public static final int MIN_PEOPLE = 1;
    public static final int MAX_PEOPLE = 20;

    private double billAmount;
    private double discountPercent;
    private double tipPercent;
    private int numberOfPeople;

    public TipCalculator() {
        reset();
    }

    public static boolean isValidBill(double bill) {
        return isFinite(bill) && bill >= 0;
    }

    public static boolean isValidPercent(double percent) {
        return isFinite(percent) && percent >= 0 && percent <= 100;
    }

    public static boolean isValidPeople(double people) {
        return isFinite(people) && people == Math.rint(people)
                && people >= MIN_PEOPLE && people <= MAX_PEOPLE;
    }

    private static boolean isFinite(double value) {
        return !Double.isNaN(value) && !Double.isInfinite(value);
    }

    public void setBillAmount(double bill) {
        if (!isValidBill(bill)) {
            throw new IllegalArgumentException("Tiền hóa đơn phải >= 0");
        }
        billAmount = bill;
    }

    public void setDiscountPercent(double percent) {
        if (!isValidPercent(percent)) {
            throw new IllegalArgumentException("Giảm giá phải trong khoảng 0-100");
        }
        discountPercent = percent;
    }

    public void setTipPercent(double percent) {
        if (!isValidPercent(percent)) {
            throw new IllegalArgumentException("Tip phải trong khoảng 0-100");
        }
        tipPercent = percent;
    }

    public void setNumberOfPeople(int people) {
        if (!isValidPeople(people)) {
            throw new IllegalArgumentException("Số người phải là số nguyên 1-20");
        }
        numberOfPeople = people;
    }

    public void reset() {
        billAmount = DEFAULT_BILL;
        discountPercent = DEFAULT_DISCOUNT_PERCENT;
        tipPercent = DEFAULT_TIP_PERCENT;
        numberOfPeople = DEFAULT_PEOPLE;
    }

    public double getBillAmount() {
        return billAmount;
    }

    public double getDiscountPercent() {
        return discountPercent;
    }

    public double getTipPercent() {
        return tipPercent;
    }

    public int getNumberOfPeople() {
        return numberOfPeople;
    }

    /** Tiền giảm G = B × d / 100. */
    public double calculateDiscount() {
        return billAmount * discountPercent / 100;
    }

    /** Tiền sau giảm S = B − G. */
    public double calculateAfterDiscount() {
        return billAmount - calculateDiscount();
    }

    /** Tiền tip T = S × t / 100. */
    public double calculateTip() {
        return calculateAfterDiscount() * tipPercent / 100;
    }

    /** Tổng thanh toán H = S + T. */
    public double calculateTotal() {
        return calculateAfterDiscount() + calculateTip();
    }

    /** Tiền mỗi người C = H / k. */
    public double calculatePerPerson() {
        return calculateTotal() / numberOfPeople;
    }
}
