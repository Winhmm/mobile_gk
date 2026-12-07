package com.example.mobile_gk_final.mortgage;

/** Model khoản vay: tiền trả hằng tháng, tổng trả và tổng lãi. */
public class Mortgage {

    public static final double DEFAULT_AMOUNT = 100000;
    public static final double DEFAULT_RATE = 3.5;
    public static final int DEFAULT_YEARS = 30;
    public static final int MIN_YEARS = 1;
    public static final int MAX_YEARS = 50;
    public static final int[] QUICK_TERMS = {10, 15, 30};

    private double amount;
    private double rate;
    private int years;

    public Mortgage() {
        this(DEFAULT_AMOUNT, DEFAULT_RATE, DEFAULT_YEARS);
    }

    public Mortgage(double amount, double rate, int years) {
        setAmount(amount);
        setRate(rate);
        setYears(years);
    }

    public static boolean isValidAmount(double amount) {
        return isFinite(amount) && amount > 0;
    }

    public static boolean isValidRate(double rate) {
        return isFinite(rate) && rate >= 0 && rate <= 100;
    }

    public static boolean isValidYears(double years) {
        return isFinite(years) && years == Math.rint(years)
                && years >= MIN_YEARS && years <= MAX_YEARS;
    }

    public static boolean isQuickTerm(int years) {
        for (int term : QUICK_TERMS) {
            if (term == years) {
                return true;
            }
        }
        return false;
    }

    private static boolean isFinite(double value) {
        return !Double.isNaN(value) && !Double.isInfinite(value);
    }

    public void setAmount(double amount) {
        if (!isValidAmount(amount)) {
            throw new IllegalArgumentException("Tiền vay phải > 0");
        }
        this.amount = amount;
    }

    public void setRate(double rate) {
        if (!isValidRate(rate)) {
            throw new IllegalArgumentException("Lãi suất phải từ 0 đến 100");
        }
        this.rate = rate;
    }

    public void setYears(int years) {
        if (!isValidYears(years)) {
            throw new IllegalArgumentException("Kỳ hạn phải là số nguyên 1-50");
        }
        this.years = years;
    }

    public double getAmount() {
        return amount;
    }

    public double getRate() {
        return rate;
    }

    public int getYears() {
        return years;
    }

    public int getNumberOfMonths() {
        return years * 12;
    }

    public double getMonthlyRate() {
        return rate / 1200;
    }

    /** M = P × r / [1 − (1 + r)^(−N)]; nếu r = 0 thì M = P / N. */
    public double monthlyPayment() {
        int n = getNumberOfMonths();
        double r = getMonthlyRate();
        if (r == 0) {
            return amount / n;
        }
        return amount * r / (1 - Math.pow(1 + r, -n));
    }

    /** Tổng trả A = M × N. */
    public double totalPayment() {
        return monthlyPayment() * getNumberOfMonths();
    }

    /** Tổng lãi I = A − P. */
    public double totalInterest() {
        return totalPayment() - amount;
    }
}
