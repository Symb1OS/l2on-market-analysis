package ru.namibios.lineage.l2on_market_analysis.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestMapping;
import ru.namibios.lineage.l2on_market_analysis.model.L2onMarketItem;
import ru.namibios.lineage.l2on_market_analysis.model.Request;
import ru.namibios.lineage.l2on_market_analysis.service.MarketService;
import ru.namibios.lineage.l2on_market_analysis.service.ParserService;
import ru.namibios.lineage.l2on_market_analysis.service.RequestService;

import java.util.ArrayList;
import java.util.List;

@Controller
@RequestMapping("/request")
public class RequestDataController {

    @Autowired
    private RequestService requestService;

    @Autowired
    private MarketService marketService;

    @RequestMapping(value = "/item")
    public void item() {

        System.out.println("запрос данных по которым хотим парсить..");

        List<L2onMarketItem> raw = new ArrayList<>();

        var requests = requestService.getRequest();
        for (Request request : requests) {
            System.out.println("обрабатываю: " + request);

            ParserService parserService = new ParserService();
            raw.add(parserService.processing(request));

        }

        System.out.println("обработано " + raw.size());

        marketService.saveMarketItems(raw);

    }
}