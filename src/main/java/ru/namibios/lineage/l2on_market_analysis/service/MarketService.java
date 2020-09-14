package ru.namibios.lineage.l2on_market_analysis.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import ru.namibios.lineage.l2on_market_analysis.dao.Dao;
import ru.namibios.lineage.l2on_market_analysis.model.L2onMarketItem;

import java.util.List;

@Service
public class MarketService {

    @Autowired
    private Dao dao;

    public void saveMarketItems(List<L2onMarketItem> items) {

        System.out.println("сохраняю данные..");

        dao.insertMarketItems(items);

    }
}
