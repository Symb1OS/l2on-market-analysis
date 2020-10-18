package ru.namibios.lineage.l2on_market_analysis.controller;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import ru.namibios.lineage.l2on_market_analysis.model.NotificationRequest;
import ru.namibios.lineage.l2on_market_analysis.model.User;
import ru.namibios.lineage.l2on_market_analysis.service.NotificationService;
import ru.namibios.lineage.l2on_market_analysis.service.UserService;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.sql.Timestamp;
import java.util.Date;

@Controller
@RequestMapping(value = "/notification")
public class NotificationController {

    private static final Logger LOG = LoggerFactory.getLogger(NotificationController.class);

    @Autowired
    private NotificationService notificationService;

    @Autowired
    private UserService userService;

    @GetMapping(value = "/all")
    public String notifications(@RequestParam String username, Model model) {

        var notifications = notificationService.getNotifications(username);

        model.addAttribute("notifications", notifications);

        return "notifications";
    }

    @GetMapping("")
    public String notification(@RequestParam String username, @RequestParam int item, @RequestParam int server, Model model) {

        var user = userService.getUser(username);

        var notification = notificationService.getNotification(username, item, server);

        if (notification.getId() == null) {
            notification.setUser(username);
            notification.setItem(item);
            notification.setServer(server);
            notification.setStatus(false);
        }

        model.addAttribute(user);
        model.addAttribute(notification);

        return "notification";
    }

    @PostMapping("")
    public String update(HttpServletRequest request, HttpServletResponse response) {

        var notificationId = request.getParameter("notificationId");
        var username = request.getParameter("user");
        var server = request.getParameter("server");
        var api_key = request.getParameter("apiKey");
        var item = request.getParameter("item");
        var status = request.getParameter("status").equals("on");

        NotificationRequest notification = new NotificationRequest();
        if (notificationId != null && !notificationId.isEmpty()) {
            notification.setId(Integer.valueOf(notificationId));
        }

        userService.saveUser(new User(username, api_key));

        notification.setUser(username);
        notification.setItem(Integer.valueOf(item));
        notification.setServer(Integer.valueOf(server));
        notification.setStatus(status);
        notification.setLast(new Timestamp(new Date().getTime()));

        notificationService.saveNotification(notification);

        return "redirect:/notification/all?username="+username;

    }

    @Scheduled(cron = "${app.cron.alarmer}")
    @RequestMapping(value = "/alarmer")
    public @ResponseBody String alarm() {

        LOG.info("Start alarmer..");

        notificationService.send();

        return "ok";

    }

}