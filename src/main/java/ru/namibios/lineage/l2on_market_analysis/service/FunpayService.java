package ru.namibios.lineage.l2on_market_analysis.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import ru.namibios.lineage.l2on_market_analysis.dao.Dao;
import ru.namibios.lineage.l2on_market_analysis.model.Funpay;
import ru.namibios.lineage.l2on_market_analysis.service.parse.FunpayParser;

import java.io.IOException;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;

@Service
public class FunpayService {

    private static final Logger LOG = LoggerFactory.getLogger(FunpayService.class);

    @Autowired
    private Dao dao;

    @Value("${app.funpay.url}")
    private String[] urls;

    public List<Funpay> parseItems() {

        List<Funpay> list = new ArrayList<>();

        try {

            for (String url : urls) {
                FunpayParser funpayParser = new FunpayParser(url);
                list.addAll(funpayParser.getItems());
            }

        } catch (IOException e) {
            LOG.error(e.getMessage());
        }

        return list;
    }

    public void saveItems(List<Funpay> list, Timestamp requestTime) {
        dao.insertItem(list, requestTime);
    }
}
