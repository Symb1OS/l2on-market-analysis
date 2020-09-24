package ru.namibios.lineage.l2on_market_analysis.model;

import java.sql.Timestamp;

public class Funpay {

    private long id;

    private String server;

    private String name;

    private boolean isOnline;

    private long amount;

    private double price;

    private Timestamp time;

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public String getServer() {
        return server;
    }

    public void setServer(String server) {
        this.server = server;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public boolean isOnline() {
        return isOnline;
    }

    public void setOnline(boolean online) {
        isOnline = online;
    }

    public long getAmount() {
        return amount;
    }

    public void setAmount(long amount) {
        this.amount = amount;
    }

    public double getPrice() {
        return price;
    }

    public void setPrice(double price) {
        this.price = price;
    }

    public Timestamp getTime() {
        return time;
    }

    public void setTime(Timestamp time) {
        this.time = time;
    }

    @Override
    public String toString() {
        return "Funpay{" +
                "id=" + id +
                ", server='" + server + '\'' +
                ", name='" + name + '\'' +
                ", isOnline=" + isOnline +
                ", amount=" + amount +
                ", price=" + price +
                ", time=" + time +
                '}';
    }
}