package com.example.smartwallet;

public class TransactionModel {
    private String key; // Firebase Database unique key
    private String title;
    private double amount;
    private String category;
    private String type; // "Income" or "Expense"
    private String date;

    // Required empty public constructor for Firebase deserialization
    public TransactionModel() {}

    public TransactionModel(String key, String title, double amount, String category, String type, String date) {
        this.key = key;
        this.title = title;
        this.amount = amount;
        this.category = category;
        this.type = type;
        this.date = date;
    }

    public TransactionModel(String title, double amount, String category, String type, String date) {
        this.title = title;
        this.amount = amount;
        this.category = category;
        this.type = type;
        this.date = date;
    }

    public String getKey() {
        return key;
    }

    public void setKey(String key) {
        this.key = key;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public double getAmount() {
        return amount;
    }

    public void setAmount(double amount) {
        this.amount = amount;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public String getDate() {
        return date;
    }

    public void setDate(String date) {
        this.date = date;
    }
}
