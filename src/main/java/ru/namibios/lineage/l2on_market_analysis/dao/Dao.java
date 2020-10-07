package ru.namibios.lineage.l2on_market_analysis.dao;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.BatchPreparedStatementSetter;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;
import ru.namibios.lineage.l2on_market_analysis.model.Funpay;
import ru.namibios.lineage.l2on_market_analysis.model.L2onItem;
import ru.namibios.lineage.l2on_market_analysis.model.L2onMarketItem;
import ru.namibios.lineage.l2on_market_analysis.model.Request;

import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.*;
import java.util.stream.Collectors;

@Repository
public class Dao {

    private static final Logger LOG = LoggerFactory.getLogger(Dao.class);

    public static final String FORMAT_LOG = "id=%s, world=%s, type=%s сохранено %s из %s";

    @Autowired
    private JdbcTemplate jdbcTemplate;

    private static final String SQL_REQUESTS_BY_TYPE = "" +
            " select " +
            " r.L2_ITEM_ID, " +
            " r.WORLD_ID," +
            " t.TYPE," +
            " t.LAST," +
            " i.NAME," +
            " i.PRESENT," +
            " i.ENCHANTABLE," +
            " i.STACKABLE" +
            " from market_analysis.REQUEST r" +
            " left join (" +
            " select L2_ITEM_ID, WORLD_ID, TYPE, MAX(TIME) AS LAST FROM market_analysis.L2_MARKET_ITEM " +
            " group by L2_ITEM_ID, TYPE, WORLD_ID) t on r.L2_ITEM_ID = t.L2_ITEM_ID and r.WORLD_ID = t.WORLD_ID" +
            " left join market_analysis.L2_ITEM i on i.id = r.L2_ITEM_ID" +
            " order by L2_ITEM_ID, WORLD_ID";
    public List<Request> getRequestByType() {

        return jdbcTemplate.query(SQL_REQUESTS_BY_TYPE, resultSet -> {

            List<Request> list = new ArrayList<>();

            int id = -1;
            int lastId = -1;
            int world = -1;
            int lastWorld = -1;

            Request request = null;
            L2onItem l2onItem;

            while (resultSet.next()) {

                id = resultSet.getInt("L2_ITEM_ID");
                world = resultSet.getInt("WORLD_ID");
                var type = resultSet.getString("TYPE");
                var time = resultSet.getTimestamp("LAST");

                var name = resultSet.getString("NAME");
                var present = resultSet.getBoolean("PRESENT");
                var enchantable = resultSet.getBoolean("ENCHANTABLE");
                var stackable = resultSet.getBoolean("STACKABLE");

                if (id != lastId || world != lastWorld) {

                    if (request != null) {
                        list.add(request);
                    }

                    request = new Request(id, world);

                    l2onItem = new L2onItem();
                    l2onItem.setId(id);
                    l2onItem.setName(name);
                    l2onItem.setPresent(present);
                    l2onItem.setEnchantable(enchantable);
                    l2onItem.setStackable(stackable);

                    request.setL2onItem(l2onItem);
                }

                if (type != null) {

                    switch (type) {
                        case "B" -> request.setLastBuy(time);
                        case "S" -> request.setLastSale(time);
                        default -> System.err.println("шота не так");
                    }

                }

                lastId = id;
                lastWorld = world;

            }

            return list;
        });

    }

    private static final String SQL_REQUESTS = "select * from market_analysis.REQUEST";
    public List<Request> getRequests() {

        return jdbcTemplate.query(SQL_REQUESTS, (resultSet, i) -> {

            var request = new Request();
            request.setEntity(resultSet.getInt("L2_ITEM_ID"));
            request.setWorld(resultSet.getInt("WORLD_ID"));

            return request;

        });

    }

    private static final String SQL_INSERT_MARKET_ITEMS = "INSERT INTO market_analysis.L2_MARKET_ITEM VALUES(DEFAULT,?,?,?,?,?,?,?)";
    public void insertMarketItems(List<L2onMarketItem> items, Timestamp requestTime) {

        for (L2onMarketItem item : items) {

            var sale = item.getSale();
            var code = jdbcTemplate.batchUpdate(SQL_INSERT_MARKET_ITEMS, new BatchPreparedStatementSetter() {
                @Override
                public void setValues(PreparedStatement preparedStatement, int i) throws SQLException {

                    var data = sale.get(i);

                    preparedStatement.setInt(1, item.getId());
                    preparedStatement.setInt(2, item.getWorld());
                    preparedStatement.setTimestamp(3, requestTime);
                    preparedStatement.setString(4, "S");
                    preparedStatement.setLong(5, data.getPrice());

                    if (item.getL2onItem().isStackable()) {
                        preparedStatement.setLong(6, data.getCount());
                    } else {
                        preparedStatement.setLong(6, data.getModification());
                    }

                    preparedStatement.setTimestamp(7, data.getTime());
                }

                @Override
                public int getBatchSize() {
                    return sale.size();
                }
            });

            var ok = Arrays.stream(code)
                    .filter(value -> value == 1)
                    .count();

            LOG.info(String.format(FORMAT_LOG, item.getId(), item.getWorld(), "Sale", ok, sale.size()));

            var buy = item.getBuy();
            code = jdbcTemplate.batchUpdate(SQL_INSERT_MARKET_ITEMS, new BatchPreparedStatementSetter() {

                @Override
                public void setValues(PreparedStatement preparedStatement, int i) throws SQLException {

                    var data = buy.get(i);

                    preparedStatement.setInt(1, item.getId());
                    preparedStatement.setInt(2, item.getWorld());
                    preparedStatement.setTimestamp(3, requestTime);
                    preparedStatement.setString(4, "B");
                    preparedStatement.setLong(5, data.getPrice());

                    if (item.getL2onItem().isStackable()) {
                        preparedStatement.setLong(6, data.getCount());
                    } else {
                        preparedStatement.setLong(6, 0);
                    }

                    preparedStatement.setTimestamp(7, data.getTime());

                }

                @Override
                public int getBatchSize() {
                    return buy.size();
                }
            });

            ok = Arrays.stream(code)
                    .filter(value -> value == 1)
                    .count();

            LOG.info(String.format(FORMAT_LOG, item.getId(), item.getWorld(), "Buy", ok, buy.size()));
        }

    }

    private static final String SQL_INSERT_ITEM = "INSERT INTO market_analysis.L2_ITEM VALUES(?,?,?,?,?)";
    public void insertItem(L2onItem l2onItem) {
        jdbcTemplate.update(SQL_INSERT_ITEM, l2onItem.getId(), l2onItem.getName(), l2onItem.isPresent(), l2onItem.isStackable(), l2onItem.isEnchantable());
    }

    private static final String SQL_UPDATE_ITEM = "UPDATE market_analysis.L2_ITEM SET NAME = ?, PRESENT = ?, STACKABLE = ?, ENCHANTABLE = ?, GRADE = ?, CRYSTAL = ?, SHOP = ? WHERE ID = ?";
    public void updateItem(L2onItem l2onItem) {
        jdbcTemplate.update(SQL_UPDATE_ITEM, l2onItem.getName(), l2onItem.isPresent(), l2onItem.isStackable(), l2onItem.isEnchantable(), l2onItem.getGrade(), l2onItem.getCrystal(), l2onItem.getShopPrice(), l2onItem.getId());
    }

    private static final String SQL_SELECT_ITEMS = "SELECT * FROM market_analysis.L2_ITEM WHERE ID IN (%s)";
    public List<L2onItem> getItems(List<Request> list) {

        var id = list.stream().map(Request::getEntity).collect(Collectors.toList());

        return jdbcTemplate.query(
                String.format(SQL_SELECT_ITEMS, String.join(",", Collections.nCopies(id.size(), "?"))), (resultSet, i) -> {

            L2onItem l2onItem = new L2onItem();

            l2onItem.setId(resultSet.getInt("ID"));
            l2onItem.setName(resultSet.getString("NAME"));
            l2onItem.setPresent(resultSet.getBoolean("PRESENT"));
            l2onItem.setStackable(resultSet.getBoolean("STACKABLE"));
            l2onItem.setEnchantable(resultSet.getBoolean("ENCHANTABLE"));

            return l2onItem;

        }, id.toArray());
    }

    private static final String SQL_INSERT_FUNPAY_ITEMS = "INSERT INTO market_analysis.FUNPAY values (DEFAULT, ?, ?, ?, ?, ?, ?)";
    public void insertItem(List<Funpay> list, final Timestamp requestTime) {
        var code = jdbcTemplate.batchUpdate(SQL_INSERT_FUNPAY_ITEMS, new BatchPreparedStatementSetter() {

            @Override
            public void setValues(PreparedStatement preparedStatement, int i) throws SQLException {
                var funpay = list.get(i);

                preparedStatement.setString(1, funpay.getServer());
                preparedStatement.setString(2, funpay.getName());
                preparedStatement.setBoolean(3, funpay.isOnline());
                preparedStatement.setLong(4, funpay.getAmount());
                preparedStatement.setDouble(5, funpay.getPrice());
                preparedStatement.setTimestamp(6, requestTime);
            }

            @Override
            public int getBatchSize() {
                return list.size();
            }

        });

        var ok = Arrays.stream(code).filter(value -> value == 1).count();
        LOG.info("Funpay | добавлено " + ok + " из " + list.size());

    }

    private static final String SQL_INSERT_REQUEST = "INSERT INTO market_analysis.REQUEST VALUES(DEFAULT,?,?)";
    public void insertRequest(Request request) {
        jdbcTemplate.update(SQL_INSERT_REQUEST, request.getEntity(), request.getWorld());
    }

    private static final String SQL_GET_LAST_MARKET_ITEMS = "select L2_ITEM_ID, WORLD_ID, TYPE, MAX(TIME) from market_analysis.L2_MARKET_ITEM group by L2_ITEM_ID, WORLD_ID, TYPE";
    public List<Map<String, Object>> getLastMarketItems() {
        return jdbcTemplate.queryForList(SQL_GET_LAST_MARKET_ITEMS);
    }

}