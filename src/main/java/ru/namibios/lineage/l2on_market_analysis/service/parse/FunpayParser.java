package ru.namibios.lineage.l2on_market_analysis.service.parse;

import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.jsoup.nodes.Element;
import ru.namibios.lineage.l2on_market_analysis.model.Funpay;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public class FunpayParser {

    private Document doc;

    public FunpayParser() throws IOException {
        String url = "https://funpay.ru/chips/111/";
        doc = Jsoup.connect(url).get();
    }

    interface Extractor<T, V> {
        T rowMap(V col);
    }

    private Extractor<Funpay, Element> extractor = element -> {

        var server = element.getElementsByClass("tc-server hidden-xxs");
        var serverId = element.attr("data-server");
        var online = element.attr("data-online");
        var user = element.getElementsByClass("media-user-name");
        var amount = element.getElementsByClass("tc-amount");
        var price = element.getElementsByClass("tc-price");

        Funpay funpay = new Funpay();
        funpay.setOnline(!online.isEmpty());
        funpay.setServer(server.text());
        funpay.setName(user.text());

        var unit = amount.get(0).getElementsByClass("unit").text();
        var tmpAmount = amount.text().replaceAll(unit, "").replaceAll("\\s", "");

        int unitValue = 1;
        switch (unit) {
            case "к":
                unitValue = 1000; break;

            case "кк":
                unitValue= 1000000; break;
        }

        funpay.setAmount(Long.parseLong(tmpAmount) * unitValue);

        unit = price.get(0).getElementsByClass("unit").text();
        var tmpPrice = price.text().replaceAll(unit, "").replaceAll("\\s", "");

        funpay.setPrice(Double.parseDouble(tmpPrice));

        return funpay;
    };

    public List<Funpay> getItems() {
        var list = new ArrayList<Funpay>();

        var items = doc.getElementsByClass("tc-item");
        var hiddenItems = doc.getElementsByClass("tc-item lazyload-hidden");

        for (Element item : items) {
            list.add(extractor.rowMap(item));
        }

        for (Element hiddenItem : hiddenItems) {
            list.add(extractor.rowMap(hiddenItem));
        }

        return list;
    }

}