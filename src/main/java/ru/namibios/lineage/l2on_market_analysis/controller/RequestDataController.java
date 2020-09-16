package ru.namibios.lineage.l2on_market_analysis.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import ru.namibios.lineage.l2on_market_analysis.model.L2onItem;
import ru.namibios.lineage.l2on_market_analysis.model.L2onMarketItem;
import ru.namibios.lineage.l2on_market_analysis.model.Request;
import ru.namibios.lineage.l2on_market_analysis.service.ItemService;
import ru.namibios.lineage.l2on_market_analysis.service.MarketService;
import ru.namibios.lineage.l2on_market_analysis.service.RequestService;
import ru.namibios.lineage.l2on_market_analysis.service.parse.ParserProcessor;

import java.util.ArrayList;
import java.util.List;

@Controller
@RequestMapping("/l2on")
public class RequestDataController {

    @Autowired
    private RequestService requestService;

    @Autowired
    private MarketService marketService;

    @Autowired
    private ItemService itemService;

//    @Scheduled(fixedDelay = 1000 * 60 * 5)
    @RequestMapping(value = "/market")
    public @ResponseBody ResponseEntity market() {

        System.out.println("запрашиваем рыночную стоимость всех известных итемов..");

        List<L2onMarketItem> raw = new ArrayList<>();

        var requests = requestService.getRequest();

        List<L2onItem> l2onItems = itemService.getItems(requests);

        if (requests.size() != l2onItems.size()) {
            System.err.println("в запросе есть неизвестные итемы");
        }

        for (Request request : requests) {
            System.out.println("обработка " + request);

            for (L2onItem l2onItem : l2onItems) {
                if (request.getEntity() == l2onItem.getId()) {

                    if (!l2onItem.isPresent()) {
                        System.err.println("нет данных " + l2onItem);
                        continue;
                    }

                    ParserProcessor parserService = new ParserProcessor();
                    var marketItem = parserService.mapMarketItem(request, l2onItem);
                    raw.add(marketItem);
                }
            }
        }

        marketService.saveMarketItems(raw);

        System.out.println("Обработано запросов " + raw.size());

        return ResponseEntity.ok().build();
    }

    @RequestMapping("/items")
    public void items(@RequestParam int start, @RequestParam int limit, @RequestParam int world) {

        // max 94025
        System.out.println("запрос на парсинг итемов");
        System.out.println("стартовая позиция: " + start);
        System.out.println("лимит: " + limit);
        System.out.println("поиск по миру: " + world);

        ParserProcessor parserService = new ParserProcessor();

        for (int index = start; index <= limit; index++) {
            Request request = new Request(index, world);

            var l2onItem = parserService.mapItem(request);

            try {

                itemService.saveItem(l2onItem);

            } catch (Exception e) {
                System.err.println(e.getMessage());
            }

            System.out.println(String.format("обработано: %s/%s", index, limit));

        }

    }

}