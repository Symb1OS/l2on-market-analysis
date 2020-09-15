package ru.namibios.lineage.l2on_market_analysis.service;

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
import java.util.Date;
import java.util.Map;

public class ParserService {

    public L2onMarketItem getMarketItem(Request request){

        L2onMarketItem l2on = new L2onMarketItem();

        Timestamp timestamp = new Timestamp(new Date().getTime());

        try {

            Parser parser = new Parser(request);

            l2on.setId(request.getEntity());
            l2on.setWorld(request.getWorld());
            l2on.setRequestTime(timestamp);

            System.out.println("парсим цены на продажу..");
            var saleItems = parser.getSaleItems();

            l2on.setStackable(Boolean.parseBoolean(saleItems.get(0).get("stackable")));
            l2on.setEnchantable(Boolean.parseBoolean(saleItems.get(0).get("enchantable")));

            for (Map<String, String> saleItem : saleItems) {
                Data data = getData(l2on.isStackable(), saleItem);
                l2on.addSale(data);
            }

            System.out.println("парсим цены на покупку..");
            for (Map<String, String> buyItem : parser.getBuyItems()) {
                Data data = getData(l2on.isStackable(), buyItem);
                l2on.addBuy(data);
            }

        } catch (IOException e) {
            e.printStackTrace();
        }

        return l2on;
    }

    public L2onItem getItem(Request request) {

        try {

            Parser parser = new Parser(request, "items");
            var item = parser.getItem();

            L2onItem l2onItem = new L2onItem();
            l2onItem.setId((Integer) item.get("id"));
            l2onItem.setName((String) item.get("name"));

            return l2onItem;

        } catch (IOException e) {
            e.printStackTrace();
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
            data.setTime(parseTime(time));
            data.setCount(parseCount(mod));

        } else {

            data.setPrice(parsePrice(price));
            data.setTime(parseTime(time));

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

    private int parseCount(String val) {
        return Integer.parseInt(val);
    }

    private Integer parsePrice(String val) {
        return Integer.parseInt(val.replaceAll("\\s", ""));
    }


    private int getTimeValue(String val) {
        return  Integer.parseInt(val.replaceAll("\\D", ""));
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
            instance.add(Calendar.HOUR, -1);
        }

        else if (val.contains("вчера")) {

            val = val.replaceAll("вчера|,|\\s", "");

            SimpleDateFormat dateFormat = new SimpleDateFormat("HH:mm");
            int hour = CalendarUtils.getHourFromHHMM(val);
            int min = CalendarUtils.getMinuteFromHHMM(val);

            instance.add(Calendar.DAY_OF_MONTH, -1);
            instance.set(Calendar.HOUR, hour);
            instance.set(Calendar.MINUTE, min);
            instance.set(Calendar.SECOND, 0);

        } else {

            SimpleDateFormat df = new SimpleDateFormat("dd MMMM, HH:mm");

            try {

                var year = instance.get(Calendar.YEAR);

                instance.setTime(df.parse(val));
                instance.set(Calendar.YEAR, year);

            } catch (ParseException e) {
                e.printStackTrace();
            }

        }

        return new Timestamp(instance.getTimeInMillis());
    }

}