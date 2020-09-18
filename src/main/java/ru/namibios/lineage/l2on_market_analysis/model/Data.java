package ru.namibios.lineage.l2on_market_analysis.model;

import java.sql.Timestamp;

public class Data {

    private long price;

    private Timestamp time;

    private boolean isStackable;

    private long modification;

    private long count;

    public long getPrice() {
        return price;
    }

    public void setPrice(long price) {
        this.price = price;
    }

    public Timestamp getTime() {
        return time;
    }

    public void setTime(Timestamp time) {
        this.time = time;
    }

    public boolean isStackable() {
        return isStackable;
    }

    public void setStackable(boolean stackable) {
        isStackable = stackable;
    }

    public long getModification() {
        return modification;
    }

    public void setModification(long modification) {
        this.modification = modification;
    }

    public long getCount() {
        return count;
    }

    public void setCount(long count) {
        this.count = count;
    }

    @Override
    public String toString() {
        return "Data{" +
                "price=" + price +
                ", time=" + time +
                ", isStackable=" + isStackable +
                ", modification=" + modification +
                ", count=" + count +
                '}';
    }
}