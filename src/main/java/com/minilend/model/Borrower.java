package com.minilend.model;

import java.math.BigDecimal;
import java.util.Objects;
import java.util.UUID;

/**
 * A borrower on the marketplace (the end user applying for credit via a DLA).
 */
public class Borrower {

    private final String id;
    private String name;
    private String phone;
    private String email;
    private String panNumber;
    private int creditScore;
    private BigDecimal monthlyIncome;
    private boolean kycVerified;

    public Borrower(String name, String phone, String email, String panNumber,
                     int creditScore, BigDecimal monthlyIncome, boolean kycVerified) {
        this.id = UUID.randomUUID().toString();
        this.name = name;
        this.phone = phone;
        this.email = email;
        this.panNumber = panNumber;
        this.creditScore = creditScore;
        this.monthlyIncome = monthlyIncome;
        this.kycVerified = kycVerified;
    }

    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getPhone() {
        return phone;
    }

    public String getEmail() {
        return email;
    }

    public String getPanNumber() {
        return panNumber;
    }

    public int getCreditScore() {
        return creditScore;
    }

    public BigDecimal getMonthlyIncome() {
        return monthlyIncome;
    }

    public boolean isKycVerified() {
        return kycVerified;
    }

    public void setCreditScore(int creditScore) {
        this.creditScore = creditScore;
    }

    public void setKycVerified(boolean kycVerified) {
        this.kycVerified = kycVerified;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Borrower)) return false;
        Borrower borrower = (Borrower) o;
        return Objects.equals(id, borrower.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    @Override
    public String toString() {
        return "Borrower{id='" + id + "', name='" + name + "', creditScore=" + creditScore + "}";
    }
}
