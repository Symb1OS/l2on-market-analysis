package ru.namibios.lineage.l2on_market_analysis.model;

import java.sql.Timestamp;

public class NotificationRequest {

    private Integer id;
    private Integer item;
    private String itemName;
    private String user;
    private Integer server;
    private String serverName;
    private boolean status;
    private Timestamp last;

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public Integer getItem() {
        return item;
    }

    public void setItem(Integer item) {
        this.item = item;
    }

    public String getUser() {
        return user;
    }

    public void setUser(String user) {
        this.user = user;
    }

    public Integer getServer() {
        return server;
    }

    public void setServer(Integer server) {
        this.server = server;
    }

    public Timestamp getLast() {
        return last;
    }

    public void setLast(Timestamp last) {
        this.last = last;
    }

    public String getServerName() {
        return serverName;
    }

    public void setServerName(String serverName) {
        this.serverName = serverName;
    }

    public String getItemName() {
        return itemName;
    }

    public void setItemName(String itemName) {
        this.itemName = itemName;
    }

    public boolean isStatus() {
        return status;
    }

    public void setStatus(boolean status) {
        this.status = status;
    }

    @Override
    public String toString() {
        return "NotificationRequest{" +
                "id=" + id +
                ", item=" + item +
                ", itemName='" + itemName + '\'' +
                ", user='" + user + '\'' +
                ", server=" + server +
                ", serverName='" + serverName + '\'' +
                ", status=" + status +
                ", last=" + last +
                '}';
    }
}
