package ru.namibios.lineage.l2on_market_analysis.model;

import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;

public class L2onMarketItem {

    private int id;

    private int world;

    private boolean isStackable;

    private boolean isEnchantable;

    private Timestamp requestTime;

    private List<Data> sale = new ArrayList<>();

    private List<Data> buy = new ArrayList<>();;

    public boolean addSale(Data data) {
        return sale.add(data);
    }

    public boolean addBuy(Data data) {
        return buy.add(data);
    }

    public List<Data> getSale() {
        return sale;
    }

    public boolean isEnchantable() {
        return isEnchantable;
    }

    public void setEnchantable(boolean enchantable) {
        isEnchantable = enchantable;
    }

    public List<Data> getBuy() {
        return buy;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getWorld() {
        return world;
    }

    public void setWorld(int world) {
        this.world = world;
    }

    public boolean isStackable() {
        return isStackable;
    }

    public void setStackable(boolean stackable) {
        isStackable = stackable;
    }

    public Timestamp getRequestTime() {
        return requestTime;
    }

    public void setRequestTime(Timestamp requestTime) {
        this.requestTime = requestTime;
    }

    @Override
    public String toString() {
        return "L2onMarketItem{" +
                "id=" + id +
                ", world=" + world +
                ", isStackable=" + isStackable +
                ", isEnchantable=" + isEnchantable +
                ", requestTime=" + requestTime +
                ", sale=" + sale +
                ", buy=" + buy +
                '}';
    }
}