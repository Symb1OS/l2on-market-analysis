package ru.namibios.lineage.l2on_market_analysis.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import ru.namibios.lineage.l2on_market_analysis.model.L2onMarketItem;
import ru.namibios.lineage.l2on_market_analysis.model.Request;
import ru.namibios.lineage.l2on_market_analysis.service.ItemService;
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

    @Autowired
    private ItemService itemService;

    @Scheduled(fixedDelay = 1000 * 60 * 5)
    @RequestMapping(value = "/item")
    public @ResponseBody ResponseEntity item() {

        System.out.println("запрашиваем рыночную стоимость всех известных итемов..");

        List<L2onMarketItem> raw = new ArrayList<>();

        var requests = requestService.getRequest();
        for (Request request : requests) {

            System.out.println("обрабатываю: " + request);

            ParserService parserService = new ParserService();
            raw.add(parserService.getMarketItem(request));
        }

        marketService.saveMarketItems(raw);

        return ResponseEntity.ok().build();
    }

    @RequestMapping("/entity/{id}/world/{world}")
    public void getEntity(@PathVariable int id, @PathVariable int world){

        System.out.println("запрос на парсинг итема " + id);

        ParserService parserService = new ParserService();

        Request request = new Request(id, world);

        var l2onItem = parserService.getItem(request);
        itemService.saveItem(l2onItem);

    }

    @RequestMapping("/entity")
    public void getEntitys(@RequestParam int start, @RequestParam int limit) throws InterruptedException {

        // max 94025
        System.out.println("запрос на парсинг итемов");
        System.out.println("стартовая позиция: " + start);
        System.out.println("лимит: " + limit);

        ParserService parserService = new ParserService();

        for (int index = 1; index <= limit; index++) {
            Request request = new Request(index);

            var l2onItem = parserService.getItem(request);
            itemService.saveItem(l2onItem);

            System.out.println(String.format("обработано: %s/%s", index, limit));
        }

        Thread.sleep(20);

    }

}