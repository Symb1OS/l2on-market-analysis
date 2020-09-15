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

    public Parser(Request request, String type) throws IOException {
        this.request = request;

        var formatUrl = String.format("http://l2on.net/en/?language=ru&c=%s&a=item&id=%s&setworld=%s", type, request.getEntity(), request.getWorld());
        doc = Jsoup.connect(formatUrl).get();
    }

    public List<Map<String, String>> getSaleItems(){
        return getTable("group_sell", (header, element) -> {

            var map = new HashMap<String, String>();

            map.put("id", String.valueOf(request.getEntity()));
            map.put("world", String.valueOf(request.getWorld()));
            map.put("type", "S");
            map.put("price", element.get(1).text());
            map.put("mod", element.size() == 5 ? element.get(2).text() : "");
            map.put("time", element.size() == 5 ? element.get(3).text() : element.get(2).text());

            return map;
        });
    }

    public List<Map<String, String>> getBuyItems(){
        return getTable("group_buy", (header, element)-> {

            var map = new HashMap<String, String>();

            map.put("id", String.valueOf(request.getEntity()));
            map.put("world", String.valueOf(request.getWorld()));
            map.put("type", "B");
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

        var header = table.select("th");

        boolean stackable = false;
        boolean enchantable = false;

        for (Element el : header) {
            var head = el.text().toLowerCase();
            if (head.equals("кол-во")) {
                stackable = true;
            }
            if (head.equals("мод.")) {
                enchantable = true;
            }
        }

        var rows = table.select("tr");
        for (Element row : rows) {

            var cols = row.select("td");
            if (cols.size() <= 0) {
                continue;
            }

            var map  = extractor.rowMap(header, cols);

            map.put("stackable", Boolean.toString(stackable));
            map.put("enchantable", Boolean.toString(enchantable));

            list.add(map);
        }

        return list;
    }

    public Map getItem() {

        var map = new HashMap<>();

        var name = doc.getElementById("content").select("h1").text();
        map.put("id", request.getEntity());
        map.put("name", name);

        return map;
    }

    public static void main(String[] args) throws IOException {

        var request = new Request();
        request.setEntity(93256);
        request.setWorld(3502);

        Parser parser = new Parser(request);

        var buyItems = parser.getBuyItems();
        System.out.println(buyItems.get(0).get("stackable"));
        System.out.println(buyItems.get(0).get("enchantable"));

    }

}

interface Extractor<T> {

    T rowMap(Elements header, Elements col);

}