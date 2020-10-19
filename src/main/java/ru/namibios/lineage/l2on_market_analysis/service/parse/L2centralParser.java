package ru.namibios.lineage.l2on_market_analysis.service.parse;

import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.jsoup.nodes.Element;
import org.jsoup.select.Elements;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class L2centralParser {

    private static final Logger LOG = LoggerFactory.getLogger(L2centralParser.class);

    private Document doc;

    public L2centralParser(String name) throws IOException {
        doc = Jsoup.connect("https://l2central.info/essence/"+ name).get();
    }

    public HashMap<String, Object> getInfo() {

        HashMap<String, Object> map = new HashMap<>();

        Element briefInfo = doc.body().getElementById("item_brief_info_2");
        Elements tr = briefInfo.select("tr");
        for (Element element : tr) {
            if (element.getAllElements().size() != 2) {
                Elements td = element.select("td");
                if (td.size() == 2) {
                    Element key = td.get(0);
                    Element value = td.get(1);
                    map.put(key.text().replaceAll("\\s", "").replaceAll(":",""), value.text());
                }
            }
        }

        return map;

    }

    public List<Map<String, Object>> getCrystallization() {
        Elements tabbertab = doc.body().getElementsByClass("tabbertab");
        List<Map<String, Object>> list = new ArrayList<>();
        HashMap<String, Object> map = new HashMap<>();

        for (Element tab : tabbertab) {
            if (tab.attr("title").equals("Кристаллизация")) {
                Elements tr = tab.select("tr");
                for (Element element : tr) {
                    for (Element allElement : element.getAllElements()) {
                        String width = allElement.attr("width");
                        if (width.equals("70")) {
                            map = new HashMap<>();
                            map.put("enchant", allElement.text());
                        }
                        if (width.equals("100")) {
                            map.put("cry", allElement.text());
                        }
                        if (width.equals("150")) {
                            map.put("broken", allElement.text());
                            list.add(map);
                        }
                    }
                }
            }
        }

        return list;
    }

}