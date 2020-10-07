package ru.namibios.lineage.l2on_market_analysis.service.parse;

import org.jsoup.nodes.Element;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import ru.namibios.lineage.l2on_market_analysis.model.Data;
import ru.namibios.lineage.l2on_market_analysis.model.L2onItem;
import ru.namibios.lineage.l2on_market_analysis.model.L2onMarketItem;
import ru.namibios.lineage.l2on_market_analysis.model.Request;
import ru.namibios.lineage.l2on_market_analysis.utils.CalendarUtils;

import java.io.IOException;
import java.sql.Timestamp;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.HashMap;
import java.util.Map;

public class ParserProcessor {

    private static final Logger LOG = LoggerFactory.getLogger(ParserProcessor.class);

    private final L2onParser.Extractor<Map<String, String>> marketExtractor = element -> {
        var map = new HashMap<String, String>();

        map.put("price", element.get(1).text());
        map.put("mod", element.size() == 5 ? element.get(2).text() : "");
        map.put("time", element.size() == 5 ? getOrder(element.get(3)) : getOrder(element.get(2)));

        return map;
    };

    private String getOrder(Element element) {
        return element.attr("order");
    }

    public L2onMarketItem mapMarketItem(Request request){

        L2onMarketItem l2on = new L2onMarketItem();

        try {

            L2onParser parser = new L2onParser(request, L2onParser.Type.MARKET);

            l2on.setId(request.getEntity());
            l2on.setWorld(request.getWorld());
            l2on.setL2onItem(request.getL2onItem());

            LOG.info("парсим цены на продажу..");
            var groupSell = parser.getTable("group_sell", marketExtractor);
            if (groupSell.isEmpty()) {
                LOG.error(request.toString() + " отсутсвуют цены на продажу");
            }
            for (Map<String, String> saleItem : groupSell) {
                Data data = getData(request.getL2onItem().isStackable(), saleItem);
                if (request.getLastSale() == null) {
                    l2on.addSale(data);
                } else if (request.getLastSale().getTime() < data.getTime().getTime()) {
                    l2on.addSale(data);
                }
            }

            LOG.info("парсим цены на покупку..");
            var groupBuy = parser.getTable("group_buy", marketExtractor);
            if (groupBuy.isEmpty()) {
                LOG.error(request.toString() + " отсутсвуют цены на покупку");
            }
            for (Map<String, String> buyItem :groupBuy) {
                Data data = getData(request.getL2onItem().isStackable(), buyItem);
                if (request.getLastBuy() == null) {
                    l2on.addBuy(data);
                } else if (request.getLastBuy().getTime() < data.getTime().getTime()) {
                    l2on.addBuy(data);
                }
            }


        } catch (IOException e) {
            LOG.error(e.getMessage());
        }

        return l2on;
    }

    public L2onItem mapItem(Request request) {

        try {

            L2onParser parser = new L2onParser(request, L2onParser.Type.ITEMS);
            var item = parser.getItem();

            L2onItem l2onItem = new L2onItem();
            l2onItem.setId((Integer) item.get("id"));
            l2onItem.setName((String) item.get("name"));
            l2onItem.setCrystal((Long) item.get("crystal"));
            l2onItem.setShopPrice((Long) item.get("shop"));
            l2onItem.setGrade((String) item.get("grade"));

            parser = new L2onParser(request, L2onParser.Type.MARKET);
            var itemProperty = parser.getItemProperty();

            l2onItem.setPresent((boolean) itemProperty.get("present"));
            l2onItem.setEnchantable((boolean) itemProperty.get("enchantable"));
            l2onItem.setStackable((boolean) itemProperty.get("stackable"));

            return l2onItem;

        } catch (IOException e) {
            LOG.error(e.getMessage());
        }

        return null;
    }

    private Data getData(boolean isStackable, Map<String, String> dataItem) {

        String price = dataItem.get("price");
        String mod = dataItem.get("mod");
        String time = dataItem.get("time");

        Data data = new Data();
        if (isStackable) {
            data.setPrice(parsePrice(price));
            data.setTime(parseTimeOrder(time));

            // на новых серверах у стакаемых предметов отсутвует количество
            if (mod.isEmpty()) {
                mod = "1";
            }

            data.setCount(parseCount(mod));

        } else {

            data.setPrice(parsePrice(price));
            data.setTime(parseTimeOrder(time));

            // при скупке не стакающихся предметов столбец отсутвует
            if (!mod.isEmpty()) {
                data.setModification(parseModification(mod));
            }

        }

        return data;
    }

    private int parseModification(String val) {
        if (val.contains("—")) {
            return 0;
        } else {
            return Integer.parseInt(val.replaceAll("\\+", ""));
        }
    }

    private long parseCount(String val) {
        return Long.parseLong(val.replaceAll("\\s", ""));
    }

    private long parsePrice(String val) {
        return Long.parseLong(val.replaceAll("\\s", ""));
    }

    private int getTimeValue(String val) {
        return  Integer.parseInt(val.replaceAll("\\D", ""));
    }

    private Timestamp parseTimeOrder(String val) {
        var l = Long.parseLong(val) * 1000;
        return new Timestamp(l);
    }

    private Timestamp parseTime(String val) {
        var instance = Calendar.getInstance();

        if (val.contains("секунду")) {
            instance.add(Calendar.SECOND, -1);
        }

        else if (val.contains("секунд")) {
            int sec = getTimeValue(val);
            instance.add(Calendar.SECOND, -sec);
        }

        else if (val.contains("минуту")) {
            instance.add(Calendar.MINUTE, -1);
        }

        else if (val.contains("минут")) {
            int min = getTimeValue(val);
            instance.add(Calendar.MINUTE, -min);
        }

        else if (val.contains("часов")) {
            int hour = getTimeValue(val);
            instance.add(Calendar.HOUR, -hour);
        }

        else if (val.contains("часа")) {
            int hour = getTimeValue(val);
            instance.add(Calendar.HOUR, -hour);
        }

        else if (val.contains("час")) {
            if (val.startsWith("21")) {
                instance.add(Calendar.HOUR, -21);
            } else {
                instance.add(Calendar.HOUR, -1);
            }
        }

        else if (val.contains("вчера")) {

            val = val.replaceAll("вчера|,|\\s", "");

            int hour = CalendarUtils.getHourFromHHMM(val);
            int min = CalendarUtils.getMinuteFromHHMM(val);

            instance.add(Calendar.DAY_OF_MONTH, -1);
            instance.set(Calendar.HOUR, hour);
            instance.set(Calendar.MINUTE, min);
            instance.set(Calendar.SECOND, 0);

        } else {

            SimpleDateFormat df;
            if (val.split(" ").length == 3) {
                df = new SimpleDateFormat("dd MMMM, HH:mm");

                try {

                    var year = instance.get(Calendar.YEAR);

                    instance.setTime(df.parse(val));
                    instance.set(Calendar.YEAR, year);

                } catch (ParseException e) {
                    LOG.error(e.getMessage());
                }

            } else {

                df = new SimpleDateFormat("dd MMMM yyyy, HH:mm");

                try {

                    instance.setTime(df.parse(val));

                } catch (ParseException e) {
                    LOG.error(e.getMessage());
                }
            }

        }

        return new Timestamp(instance.getTimeInMillis());
    }

    public static void main(String[] args) {

        ParserProcessor parserProcessor = new ParserProcessor();

        for (int i = 1; i < 100; i++) {
            if (i != 52) {
                continue;
            }

            var request = new Request(i, 3502);

            L2onItem l2onItem = parserProcessor.mapItem(request);
            System.out.println(l2onItem);

        }

    }

}