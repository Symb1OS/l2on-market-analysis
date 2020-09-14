package ru.namibios.lineage.l2on_market_analysis.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import ru.namibios.lineage.l2on_market_analysis.dao.Dao;
import ru.namibios.lineage.l2on_market_analysis.model.Request;

import java.util.List;

@Service
public class RequestService {

    @Autowired
    private Dao dao;

    public List<Request> getRequest() {
        return dao.getRequests();
    }

}