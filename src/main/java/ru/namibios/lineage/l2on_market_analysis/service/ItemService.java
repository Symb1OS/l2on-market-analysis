package ru.namibios.lineage.l2on_market_analysis.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import ru.namibios.lineage.l2on_market_analysis.dao.Dao;
import ru.namibios.lineage.l2on_market_analysis.model.L2onItem;
import ru.namibios.lineage.l2on_market_analysis.model.Request;

import java.util.List;

@Service
public class ItemService {

    @Autowired
    private Dao dao;

    public List<L2onItem> getItems() {
        return dao.getItems();
    }

    public List<L2onItem> getItems(List<Request> list) {
        return dao.getItems(list);
    }

    public void saveItem(L2onItem l2onItem, boolean update) {

        if (update) {
            dao.updateItem(l2onItem);
        } else {
            dao.insertItem(l2onItem);
        }

    }

}