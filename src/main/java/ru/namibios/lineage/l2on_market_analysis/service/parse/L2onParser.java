package ru.namibios.lineage.l2on_market_analysis.service.parse;

import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.jsoup.nodes.Element;
import org.jsoup.select.Elements;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import ru.namibios.lineage.l2on_market_analysis.model.Request;

import java.io.IOException;
import java.util.*;

public class L2onParser {

    private static final Logger LOG = LoggerFactory.getLogger(L2onParser.class);

    enum Type {

        MARKET("market"),

        ITEMS("items");

        private String name;

        Type(String name) {
            this.name = name;
        }

        public String getName() {
            return name;
        }

    }

    private Document doc;

    private Request request;

    public L2onParser(Request request, Type type) throws IOException {
        this.request = request;

        var formatUrl = String.format("http://l2on.net/en/?language=ru&c=%s&a=item&id=%s&setworld=%s", type.getName(), request.getEntity(), request.getWorld());
        doc = Jsoup.connect(formatUrl).get();
    }

    public List<Map<String, String>> getTable(String id, Extractor<Map<String, String>> extractor) {

        var list = new ArrayList<Map<String, String>>();

        var element = doc.body().getElementById(id);
        if (element == null) {
            LOG.error(id + " отсутвует");
            return list;
        }

        var table = element.select("table").get(0);

        var rows = table.select("tr");
        for (Element row : rows) {

            var cols = row.select("td");
            if (cols.size() <= 0) {
                continue;
            }

            var map  = extractor.rowMap(cols);

            list.add(map);
        }

        return list;
    }

    public Map getItem() {

        var map = new HashMap<>();

        Elements select = doc.getElementById("content").select("h1");
        String grade = select.select("img").attr("src");
        if (grade != null && !grade.isEmpty()) {
            grade = grade.replace("/img/grade/", "").replace(".gif", "");
            map.put("grade", grade);
        }

        map.put("id", request.getEntity());
        map.put("name", select.text().replace(select.select("sup").text(), "").trim());

        var item_stats = doc.getElementById("item_stats");
        if (item_stats != null) {

            Elements span = item_stats.select("span");
            String[] statNames = span.text()
                    .replaceAll("\\d", "")
                    .replaceAll("\\s", "")
                    .split(":");

            List<String> statValues = span.select("i").eachText();

            int namesSize = statNames.length;
            int valuesSize = statValues.size();

            if (namesSize != valuesSize) {
                LOG.error("Incorrect size" + "statNames.length:" + statNames.length + " | " + "statValues.length:" + statValues.size());
                return map;
            }

            int index = 0;
            while (index < namesSize) {
                String statName = statNames[index];

                if (statName.equals("Кристаллов")) {
                    map.put("crystal", Long.parseLong(statValues.get(index).replaceAll("\\s", "")));
                }

                if (statName.equals("Ценапродаживмагазин")) {
                    map.put("shop", Long.parseLong(statValues.get(index).replaceAll("\\s", "")));
                }

                index++;
            }

        }

        return map;
    }

    public Map getItemProperty() {

        Map<String, Object> map = new HashMap<>();

        var groupBuy = doc.getElementById("group_buy");
        var groupSell = doc.getElementById("group_sell");

        if (groupBuy == null && groupSell == null) {

            map.put("present", false);
            map.put("enchantable", false);
            map.put("stackable", false);

        } else {

            map.put("present", true);

            var table = groupSell != null
                    ? groupSell.select("table").get(0)
                    : groupBuy.select("table").get(0);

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

            map.put("enchantable", enchantable);
            map.put("stackable", stackable);

        }

        return map;
    }

    interface Extractor<T> {
        T rowMap(Elements col);
    }

    public static void main(String[] args) throws IOException {

        Set<String> general = new HashSet<>();

        for (int i = 1; i < 500; i++) {
//            if (i != 96) {
//                continue;
//            }

            var request = new Request(i, 3502);

            L2onParser parser = new L2onParser(request, Type.ITEMS);
            var item = parser.getItem();
            System.out.println("item = " + item);

        }

        System.out.println(general);

    }

}