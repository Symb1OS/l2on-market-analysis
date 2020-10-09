package ru.namibios.lineage.l2on_market_analysis.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import ru.namibios.lineage.l2on_market_analysis.dao.Dao;
import ru.namibios.lineage.l2on_market_analysis.model.User;

import java.util.List;

@Service
public class UserService {

    private static final Logger LOG = LoggerFactory.getLogger(UserService.class);

    @Autowired
    private Dao dao;

    public User getUser(String name) {

        List<User> users = dao.getUser(name);

        if (users.isEmpty()) {
            var user = new User(name, "");
            LOG.info("INSERT " + name);
            users = dao.insertUser(user);

        }

        return users.get(0);

    }

    public void saveUser(User user) {
        LOG.info("UPDATE " + user);
        dao.updateUser(user);
    }

}