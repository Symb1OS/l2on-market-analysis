package ru.namibios.lineage.l2on_market_analysis.model;

import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;

public class L2onMarketItem {

    private int id;

    private int world;

    private Timestamp requestTime;

    private List<Data> sale = new ArrayList<>();

    private List<Data> buy = new ArrayList<>();;

    private L2onItem l2onItem;

    public L2onItem getL2onItem() {
        return l2onItem;
    }

    public void setL2onItem(L2onItem l2onItem) {
        this.l2onItem = l2onItem;
    }

    public boolean addSale(Data data) {
        return sale.add(data);
    }

    public boolean addBuy(Data data) {
        return buy.add(data);
    }

    public List<Data> getSale() {
        return sale;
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
                ", requestTime=" + requestTime +
                ", sale=" + sale +
                ", buy=" + buy +
                ", l2onItem=" + l2onItem +
                '}';
    }
}