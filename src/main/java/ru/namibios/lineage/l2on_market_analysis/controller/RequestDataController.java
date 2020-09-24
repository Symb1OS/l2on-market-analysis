package ru.namibios.lineage.l2on_market_analysis.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import ru.namibios.lineage.l2on_market_analysis.model.L2onItem;
import ru.namibios.lineage.l2on_market_analysis.model.L2onMarketItem;
import ru.namibios.lineage.l2on_market_analysis.model.Request;
import ru.namibios.lineage.l2on_market_analysis.service.FunpayService;
import ru.namibios.lineage.l2on_market_analysis.service.ItemService;
import ru.namibios.lineage.l2on_market_analysis.service.MarketService;
import ru.namibios.lineage.l2on_market_analysis.service.RequestService;
import ru.namibios.lineage.l2on_market_analysis.service.parse.ParserProcessor;

import java.sql.Timestamp;
import java.util.Date;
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

    @Autowired
    private FunpayService funpayService;

    @Scheduled(cron = "${app.cron.funpay}")
    @RequestMapping(value = "/funpay")
    public @ResponseBody ResponseEntity funpay() {

        Timestamp requestTime = new Timestamp(new Date().getTime());
        System.out.println(requestTime + " | запрашиваем стоимость адены funpay..");

        var items = funpayService.parseItems();
        if (items == null) {
            System.err.println("Что-то пошло не так");
            return ResponseEntity.ok("Что-то пошло не так");
        }

        funpayService.saveItems(items, requestTime);

        return ResponseEntity.ok("Обработано запросов " + items.size());
    }

    @Scheduled(cron = "${app.cron.market}")
    @RequestMapping(value = "/market")
    public @ResponseBody ResponseEntity market() {

        Timestamp requestTime = new Timestamp(new Date().getTime());
        System.out.println(requestTime + " | запрашиваем рыночную стоимость всех известных итемов..");

        var requests = requestService.getRequest();

        if (requests.size() == 0) {
            ResponseEntity.ok("Запросы отсутсвуют");
        }

        List<L2onItem> l2onItems = itemService.getItems(requests);

        List<L2onMarketItem> raw = marketService.getMarketItems(requests, l2onItems);

        marketService.saveMarketItems(raw, requestTime);

        System.out.println("Обработано запросов " + raw.size());

        return ResponseEntity.ok("Обработано запросов " + raw.size());
    }

    @RequestMapping("/items")
    public @ResponseBody ResponseEntity items(@RequestParam int start, @RequestParam int limit, @RequestParam int world) {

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

        return ResponseEntity.ok().build();
    }

}