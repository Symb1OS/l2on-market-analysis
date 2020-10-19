package ru.namibios.lineage.l2on_market_analysis.dao;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.BatchPreparedStatementSetter;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;
import ru.namibios.lineage.l2on_market_analysis.model.*;

import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.sql.SQLIntegrityConstraintViolationException;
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

    private final RowMapper<L2onItem> l2onItemMapper = (resultSet, i) -> {
        L2onItem l2onItem = new L2onItem();

        l2onItem.setId(resultSet.getInt("ID"));
        l2onItem.setName(resultSet.getString("NAME"));
        l2onItem.setGrade(resultSet.getString("GRADE"));
        l2onItem.setPresent(resultSet.getBoolean("PRESENT"));
        l2onItem.setStackable(resultSet.getBoolean("STACKABLE"));
        l2onItem.setEnchantable(resultSet.getBoolean("ENCHANTABLE"));


        return l2onItem;
    };

    private static final String SQL_SELECT_ALL_ITEMS = "SELECT * FROM market_analysis.L2_ITEM";
    public List<L2onItem> getItems() {
        return jdbcTemplate.query(SQL_SELECT_ALL_ITEMS, l2onItemMapper);
    }

    private static final String SQL_SELECT_ITEMS = "SELECT * FROM market_analysis.L2_ITEM WHERE ID IN (%s)";
    public List<L2onItem> getItems(List<Request> list) {

        var id = list.stream().map(Request::getEntity).collect(Collectors.toList());

        return jdbcTemplate.query(
                String.format(SQL_SELECT_ITEMS, String.join(",", Collections.nCopies(id.size(), "?"))), l2onItemMapper, id.toArray());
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

    private static final String SQL_GET_NOTIFICATION_USER =
            " SELECT n.*, i.NAME as ITEM_NAME, w.NAME as SERVER_NAME  FROM market_analysis.NOTIFICATION n" +
            " left join market_analysis.L2_ITEM i on i.ID = n.ITEM" +
            " left join market_analysis.WORLD w on w.ID = n.WORLD_ID where USER = ? and ITEM = ? and WORLD_ID = ?";

    public NotificationRequest getNotification(String user, int item, int server) {
        return jdbcTemplate.queryForObject(
                SQL_GET_NOTIFICATION_USER, (resultSet, i) -> {

                    NotificationRequest request = new NotificationRequest();
                    request.setId(resultSet.getInt("ID"));
                    request.setUser(resultSet.getString("USER"));
                    request.setItem(resultSet.getInt("ITEM"));
                    request.setItemName(resultSet.getString("ITEM_NAME"));
                    request.setServer(resultSet.getInt("WORLD_ID"));
                    request.setServerName(resultSet.getString("SERVER_NAME"));
                    request.setStatus(resultSet.getBoolean("STATUS"));
                    request.setLast(resultSet.getTimestamp("TIME"));

                    return request;
                }, user, item, server);
    }

    private static final String SQL_GET_NOTIFICATIONS_USER =
            " SELECT n.*, i.NAME as ITEM_NAME, w.NAME as SERVER_NAME  FROM market_analysis.NOTIFICATION n" +
                    " left join market_analysis.L2_ITEM i on i.ID = n.ITEM" +
                    " left join market_analysis.WORLD w on w.ID = n.WORLD_ID where USER = ?";
    public List<NotificationRequest> getNotification(String user) {
        return jdbcTemplate.query(
                SQL_GET_NOTIFICATIONS_USER, (resultSet, i) -> {

                    NotificationRequest request = new NotificationRequest();
                    request.setId(resultSet.getInt("ID"));
                    request.setUser(resultSet.getString("USER"));
                    request.setItem(resultSet.getInt("ITEM"));
                    request.setItemName(resultSet.getString("ITEM_NAME"));
                    request.setServer(resultSet.getInt("WORLD_ID"));
                    request.setServerName(resultSet.getString("SERVER_NAME"));
                    request.setStatus(resultSet.getBoolean("STATUS"));
                    request.setLast(resultSet.getTimestamp("TIME"));

                    return request;
                }, user);
    }

    private static final String SQL_GET_NOTIFICATION_REQUESTS = "" +
            " select u.NAME as USER, n.ID, m.L2_ITEM_ID, i.STACKABLE, u.API_KEY, i.NAME, w.ID as WORLD_ID, w.NAME as SERVER, m.PRICE, m.AMOUNT, m.TIME from market_analysis.L2_MARKET_ITEM m" +
            " left join L2_ITEM i on i.ID = m.L2_ITEM_ID" +
            " left join WORLD w on w.ID = m.WORLD_ID " +
            " inner join market_analysis.NOTIFICATION n on m.L2_ITEM_ID = n.ITEM and m.WORLD_ID = n.WORLD_ID  and m.TIME > n.TIME" +
            " inner join USERS u on u.NAME=n.USER " +
            " where m.TYPE = 'S' and n.STATUS = 1" +
            " order by m.time";

    public List<Map<String, Object>> getNotificationRequest() {
        return jdbcTemplate.queryForList(SQL_GET_NOTIFICATION_REQUESTS);
    }

    private static final String SQL_UPDATE_NOTIFICATION_STAMP = "update market_analysis.NOTIFICATION set TIME = ? where ID = ?";

    public void updateNotificationStamp(Timestamp requestTime, ArrayList<Integer> ids) {

        jdbcTemplate.batchUpdate(SQL_UPDATE_NOTIFICATION_STAMP, new BatchPreparedStatementSetter() {

            @Override
            public void setValues(PreparedStatement preparedStatement, int i) throws SQLException {
                var id = ids.get(i);

                preparedStatement.setTimestamp(1, requestTime);
                preparedStatement.setInt(2, id);

            }

            @Override
            public int getBatchSize() {
                return ids.size();
            }

        });
    }

    private static final String SQL_INSERT_NOTIFICATION = "INSERT INTO market_analysis.NOTIFICATION VALUES (DEFAULT,?,?,?,?,?)";
    public void insertNotification(NotificationRequest notificationRequest) {
        jdbcTemplate.update(SQL_INSERT_NOTIFICATION,
                notificationRequest.getUser(), notificationRequest.getItem(),
                notificationRequest.getServer(), notificationRequest.isStatus(), notificationRequest.getLast());
    }

    private static final String SQL_UPDATE_NOTIFICATION = "update market_analysis.NOTIFICATION set STATUS = ?, TIME = ? where ID = ?";
    public void updateNotification(NotificationRequest notificationRequest) {
        jdbcTemplate.update(SQL_UPDATE_NOTIFICATION, notificationRequest.isStatus(), notificationRequest.getLast(), notificationRequest.getId());
    }

    private static final String SQL_SELECT_USER = "SELECT * FROM market_analysis.USERS WHERE NAME = ?";
    public List<User> getUser(String name) {
        return jdbcTemplate.query(SQL_SELECT_USER, (resultSet, i) -> {
            User user = new User();
            user.setName(resultSet.getString("NAME"));
            user.setApiKey(resultSet.getString("API_KEY"));
            return user;
        },name);

    }

    private static final String SQL_UPDATE_USER = "UPDATE market_analysis.USERS  SET API_KEY = ? WHERE NAME = ?";
    public void updateUser(String name, String apiKey) {
        jdbcTemplate.update(SQL_UPDATE_USER, apiKey, name);
    }

    public void updateUser(User user) {
        jdbcTemplate.update(SQL_UPDATE_USER, user.getApiKey(), user.getName());
    }

    private static final String SQL_INSERT_USER = "INSERT INTO market_analysis.USERS VALUES (?, ?)";
    public List<User> insertUser(User user) {
        var update = jdbcTemplate.update(SQL_INSERT_USER, user.getName(), user.getApiKey());
        if (update == 1) {
            return getUser(user.getName());
        }
        return null;
    }

    private static final String SQL_SAVE_L2CENTRAL_CRY = "INSERT INTO market_analysis.L2CENTRAL_CRY VALUES(DEFAULT, ?,?,?,?)";
    public void saveL2centralCry(int id, List<Map<String, Object>> crystallization) throws SQLIntegrityConstraintViolationException{

            int[] op = jdbcTemplate.batchUpdate(SQL_SAVE_L2CENTRAL_CRY, new BatchPreparedStatementSetter() {
                @Override
                public void setValues(PreparedStatement preparedStatement, int i) throws SQLException {
                    Map<String, Object> map = crystallization.get(i);

                    preparedStatement.setInt(1, id);

                    String enchant = (String) map.get("enchant");
                    int cry = Integer.parseInt((String) map.get("cry"));
                    String broken = (String) map.get("broken");

                    preparedStatement.setInt(2, Integer.parseInt(enchant.replaceAll("\\+", "")));
                    preparedStatement.setInt(3, cry);
                    preparedStatement.setInt(4, Integer.parseInt(broken.isEmpty() ? "0" : broken));

                }

                @Override
                public int getBatchSize() {
                    return crystallization.size();
                }
            });

            long ok = Arrays.stream(op).asLongStream()
                    .filter(value -> value == 1)
                    .count();

            LOG.info("сохранено " + ok + "/" + op.length);

    }


    private static final String SQL_SAVE_L2CENTRAL_ITEM = "INSERT INTO market_analysis.L2CENTRAL_ITEM VALUES(DEFAULT, ?,?,?,?,?)";
    public void saveL2centralItem(int id, Map<String, Object> info) {
        jdbcTemplate.update(SQL_SAVE_L2CENTRAL_ITEM, ps -> {

            info.computeIfPresent("Количествокристаллов", Dao::replaceD);
            info.computeIfPresent("ЦенапродажиNPC", Dao::replaceD);
            info.computeIfPresent("Базоваяцена", Dao::replaceD);

            String grade = (String) info.get("Ранг");
            long cry = Long.parseLong((String) info.get("Количествокристаллов"));
            long npcPrice = Long.parseLong((String) info.get("ЦенапродажиNPC"));
            long basePrice = Long.parseLong((String) info.get("Базоваяцена"));

            ps.setInt(1, id);
            ps.setString(2, grade);
            ps.setLong(3, cry);
            ps.setLong(4, npcPrice);
            ps.setLong(5, basePrice);

        });
    }

    private static Object replaceD(String s, Object o) {
        String temp = (String) o;
        temp = temp.replaceAll("\\D", "");
        return temp;
    }

}