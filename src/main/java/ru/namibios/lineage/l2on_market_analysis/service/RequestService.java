package ru.namibios.lineage.l2on_market_analysis.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import ru.namibios.lineage.l2on_market_analysis.dao.Dao;
import ru.namibios.lineage.l2on_market_analysis.model.Request;

import java.util.List;

@Service
public class RequestService {

    private static final Logger LOG = LoggerFactory.getLogger(RequestService.class);

    @Autowired
    private Dao dao;

    public List<Request> getRequest() {
        return dao.getRequests();
    }

    public List<Request> getRequestByType() {
        return dao.getRequestByType();
    }

    public boolean add(Request request) {

        try {

            dao.insertRequest(request);

        } catch (Exception e) {
            LOG.error(e.getMessage());
            return false;
        }

        return true;
    }

}