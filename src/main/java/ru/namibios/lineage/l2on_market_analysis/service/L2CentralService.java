package ru.namibios.lineage.l2on_market_analysis.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import ru.namibios.lineage.l2on_market_analysis.dao.Dao;
import ru.namibios.lineage.l2on_market_analysis.model.L2onItem;
import ru.namibios.lineage.l2on_market_analysis.service.parse.L2centralParser;

import java.io.IOException;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class L2CentralService {

    private static final Logger LOG = LoggerFactory.getLogger(L2CentralService.class);

    @Autowired
    private ItemService itemService;

    @Autowired
    private Dao dao;

    public void parse() {

        List<L2onItem> items = itemService.getItems();

        List<L2onItem> process = items.stream()
                .filter(L2onItem::isPresent)
                .filter(L2onItem::isEnchantable)
                .collect(Collectors.toList());

        LOG.info("Количество итемов " + process.size());

            for (L2onItem item : process) {

                    String name = item.getName().replaceAll("\\s", "_");

                    LOG.info("обработка " + item);
                    L2centralParser parser;
                    try {
                        parser = new L2centralParser(name);
                    } catch (IOException e) {
                        LOG.error(e.getMessage());
                        continue;
                    }

                    try {

                        Map<String, Object> info = parser.getInfo();
                        if (info != null) {
                            dao.saveL2centralItem(item.getId(), info);
                        }

                    } catch (Exception e) {
                        LOG.error(e.getMessage());
                    }

                    try {

                        List<Map<String, Object>> crystallization = parser.getCrystallization();
                        if (crystallization.isEmpty()) {
                            LOG.info("No data: " + item.getId() + "-" + item.getName());
                        } else {
                            dao.saveL2centralCry(item.getId(), crystallization);
                        }

                    } catch (Exception e) {
                        LOG.error(e.getMessage());
                    }

            }
    }
}