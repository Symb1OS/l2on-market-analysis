package ru.namibios.lineage.l2on_market_analysis.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import ru.namibios.lineage.l2on_market_analysis.dao.Dao;
import ru.namibios.lineage.l2on_market_analysis.model.NotificationRequest;

import java.net.URI;
import java.net.URISyntaxException;
import java.sql.Timestamp;
import java.text.DecimalFormat;
import java.util.*;

@Service
public class NotificationService {

    private static final Logger LOG = LoggerFactory.getLogger(NotificationService.class);

    @Autowired
    private Dao dao;

    public List<NotificationRequest> getNotifications(String user) {

        return dao.getNotification(user);

    }

    public NotificationRequest getNotification(String user, int item, int server) {

        try {

            return dao.getNotification(user, item, server);

        } catch (EmptyResultDataAccessException e) {
            return new NotificationRequest();
        }

    }

    public void send() {

        Timestamp requestTime = new Timestamp(new Date().getTime());

        var notificationRequest = dao.getNotificationRequest();

        Set<Integer> set = new HashSet<>();

        for (Map<String, Object> map : notificationRequest) {

            var user = map.get("USER");
            var id = map.get("id");
            var api_key = map.get("API_KEY");
            var name = map.get("NAME");
            var item = map.get("L2_ITEM_ID");
            var serverId = map.get("WORLD_ID");
            var server = map.get("SERVER");
            var stackable = (boolean) map.get("STACKABLE");
            var price = (long)map.get("PRICE");
            var amount = map.get("AMOUNT");
            var time = (Timestamp)map.get("TIME");

            time.setTime(time.getTime() + 1000 * 60 * 60 * 3);

            DecimalFormat format = new DecimalFormat("###,###,###");

            String message = "Предмет: " + name +
                    "%0AСервер: " + server +
                    "%0AЦена: " + format.format(price).replaceAll(" ", " ") +
                    (stackable ? "%0AКоличество: " : "%0AЗаточка: %2B") + amount +
                    "%0AДата: " + time +
                    "%0AРедактировать: http://la2-market.ru:8080/notification?username="+user+"%26item="+item+"%26server="+serverId;

            LOG.info("Send notification for " + user + ": " + message);

            try {

                RestTemplate restTemplate = new RestTemplate();
                var forEntity = restTemplate.getForEntity(
                        new URI(String.format("https://alarmerbot.ru/?key=%s&message=%s", api_key, message)
                                .replaceAll(" ", "%20")), String.class);

                var statusCode = forEntity.getStatusCode();
                if (statusCode == HttpStatus.OK) {
                    set.add((Integer) id);
                }

            } catch (URISyntaxException e) {
                LOG.error(e.getMessage());
            }

        }

        dao.updateNotificationStamp(requestTime, new ArrayList<>(set));

    }

    public void saveNotification(NotificationRequest notificationRequest) {

        if (notificationRequest.getId() == null) {
            LOG.info("INSERT " + notificationRequest);
            dao.insertNotification(notificationRequest);
        } else {
            LOG.info("UPDATE " + notificationRequest);
            dao.updateNotification(notificationRequest);
        }

    }

}