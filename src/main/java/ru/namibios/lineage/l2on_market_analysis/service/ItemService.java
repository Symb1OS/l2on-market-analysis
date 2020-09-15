package ru.namibios.lineage.l2on_market_analysis.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import ru.namibios.lineage.l2on_market_analysis.dao.Dao;
import ru.namibios.lineage.l2on_market_analysis.model.L2onItem;

@Service
public class ItemService {

    @Autowired
    private Dao dao;

    public void saveItem(L2onItem l2onItem) {
        dao.insertItem(l2onItem);
    }

}
