package ru.namibios.lineage.l2on_market_analysis.controller;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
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

    private static final Logger LOG = LoggerFactory.getLogger(RequestDataController.class);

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
    public @ResponseBody ResponseEntity<String> funpay() {

        Timestamp requestTime = new Timestamp(new Date().getTime());
        LOG.info("запрашиваем стоимость адены funpay..");

        var items = funpayService.parseItems();
        if (items == null) {
            LOG.error("Что-то пошло не так");
            return ResponseEntity.ok("Что-то пошло не так");
        }

        funpayService.saveItems(items, requestTime);

        return ResponseEntity.ok("Обработано запросов " + items.size());
    }

    @Scheduled(cron = "${app.cron.market}")
    @RequestMapping(value = "/market")
    public @ResponseBody ResponseEntity<String> market() {

        Timestamp requestTime = new Timestamp(new Date().getTime());
        LOG.info("запрашиваем рыночную стоимость всех известных итемов..");

        var requests = requestService.getRequestByType();

        if (requests.size() == 0) {
            ResponseEntity.ok("Запросы отсутсвуют");
        }

        List<L2onItem> l2onItems = itemService.getItems(requests);

        List<L2onMarketItem> raw = marketService.getMarketItems(requests, l2onItems);

        marketService.saveMarketItems(raw, requestTime);

        LOG.info("Обработано запросов " + raw.size());

        return ResponseEntity.ok("Обработано запросов " + raw.size());
    }

    @RequestMapping("/items")
    public @ResponseBody ResponseEntity<String> items(@RequestParam int start, @RequestParam int limit, @RequestParam int world) {

        LOG.info("запрос на парсинг итемов");
        LOG.info("стартовая позиция: " + start);
        LOG.info("лимит: " + limit);
        LOG.info("поиск по миру: " + world);

        ParserProcessor parserService = new ParserProcessor();

        for (int index = start; index <= limit; index++) {
            Request request = new Request(index, world);

            var l2onItem = parserService.mapItem(request);

            try {

                itemService.saveItem(l2onItem);

            } catch (Exception e) {
                LOG.error(e.getMessage());
            }

            LOG.info(String.format("обработано: %s/%s", index, limit));

        }

        return ResponseEntity.ok().build();
    }

    @RequestMapping("/request")
    public @ResponseBody ResponseEntity<String> requst(@RequestParam int item, @RequestParam int world) {

        var request = new Request(item, world);
        LOG.info("Запрос на отслеживание предмета " + request);

        var items = itemService.getItems(List.of(request));
        if (items.isEmpty()) {
            LOG.info("Нет данных о предмете");
            return ResponseEntity.ok("Нет данных о предмете");
        }

        var l2onItem = items.get(0);
        if (!l2onItem.isPresent()) {
            LOG.info("По данному предмету отсутвуют торги / требуется обновить список предметов");
            return ResponseEntity.ok("По данному предмету отсутвуют торги / требуется обновить список предметов");
        }

        var added = requestService.add(request);
        if (!added) {
            return ResponseEntity.ok("Предмет не добавлен");
        }

        LOG.info("Предмет добавлен в отслеживаемые");
        return ResponseEntity.ok("Предмет добавлен в отслеживаемые");

    }

}