package ru.namibios.lineage.l2on_market_analysis.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import ru.namibios.lineage.l2on_market_analysis.dao.Dao;
import ru.namibios.lineage.l2on_market_analysis.model.L2onItem;
import ru.namibios.lineage.l2on_market_analysis.model.L2onMarketItem;
import ru.namibios.lineage.l2on_market_analysis.model.Request;
import ru.namibios.lineage.l2on_market_analysis.service.parse.ParserProcessor;

import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;

@Service
public class MarketService {

    @Autowired
    private Dao dao;

    private ParserProcessor parserService = new ParserProcessor();

    public List<L2onMarketItem> getMarketItems(List<Request> requests, List<L2onItem> l2onItems) {
        List<L2onMarketItem> list = new ArrayList<>();

        for (Request request : requests) {
            System.out.println("обработка " + request);

            for (L2onItem l2onItem : l2onItems) {
                if (request.getEntity() == l2onItem.getId()) {

                    if (!l2onItem.isPresent()) {
                        System.err.println("нет данных " + l2onItem);
                        continue;
                    }

                    var marketItem = parserService.mapMarketItem(request, l2onItem);
                    list.add(marketItem);
                }
            }
        }

        return list;
    }

    public void saveMarketItems(List<L2onMarketItem> items, Timestamp requestTime) {

        System.out.println("сохраняю данные..");

        dao.insertMarketItems(items, requestTime);

    }
}
