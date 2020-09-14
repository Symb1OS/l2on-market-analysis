package ru.namibios.lineage.l2on_market_analysis.service;

import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.jsoup.nodes.Element;
import org.jsoup.select.Elements;
import ru.namibios.lineage.l2on_market_analysis.model.Request;

import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class Parser {

    private Document doc;

    private Request request;

    public Parser(Request request) throws IOException {
        this.request = request;

        var formatUrl = String.format("http://l2on.net/en/?language=ru&c=market&a=item&id=%s&setworld=%s", request.getEntity(), request.getWorld());
        doc = Jsoup.connect(formatUrl).get();
    }

    public List<Map<String, String>> getSaleItems(){
        return getTable("group_sell", (element) -> {

            var map = new HashMap<String, String>();

            map.put("id", String.valueOf(request.getEntity()));
            map.put("world", String.valueOf(request.getWorld()));
            map.put("price", element.get(1).text());
            map.put("mod", element.get(2).text());
            map.put("time", element.get(3).text());

            return map;
        });
    }

    public List<Map<String, String>> getBuyItems(){
        return getTable("group_buy", (element) -> {

            var map = new HashMap<String, String>();

            map.put("id", String.valueOf(request.getEntity()));
            map.put("world", String.valueOf(request.getWorld()));
            map.put("price", element.get(1).text());
            map.put("mod", element.size() == 5 ? element.get(2).text() : "");
            map.put("time", element.size() == 5 ? element.get(3).text() : element.get(2).text());

            return map;

        });
    }

    private List<Map<String, String>> getTable(String id, Extractor<Map<String, String>> extractor) {

        var list = new ArrayList<Map<String, String>>();

        var sell = doc.body().getElementById(id);
        var table = sell.select("table").get(0);

        var rows = table.select("tr");
        for (Element row : rows) {

            var cols = row.select("td");
            if (cols.size() <= 0) {
                continue;
            }

            list.add(extractor.rowMap(cols));
        }

        return list;
    }

}

interface Extractor<T> {

    T rowMap(Elements element);

}