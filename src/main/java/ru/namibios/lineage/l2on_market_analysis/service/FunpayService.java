package ru.namibios.lineage.l2on_market_analysis.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import ru.namibios.lineage.l2on_market_analysis.dao.Dao;
import ru.namibios.lineage.l2on_market_analysis.model.Funpay;
import ru.namibios.lineage.l2on_market_analysis.service.parse.FunpayParser;

import java.io.IOException;
import java.sql.Timestamp;
import java.util.List;

@Service
public class FunpayService {

    @Autowired
    private Dao dao;

    public List<Funpay> parseItems() {

        try {

            FunpayParser funpayParser = new FunpayParser();

            return funpayParser.getItems();

        } catch (IOException e) {
            System.err.println(e.getMessage());
        }

        return null;
    }

    public void saveItems(List<Funpay> list, Timestamp requestTime) {
        dao.insertItem(list, requestTime);
    }
}
