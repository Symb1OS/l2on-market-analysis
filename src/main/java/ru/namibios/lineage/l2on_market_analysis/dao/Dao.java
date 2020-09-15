package ru.namibios.lineage.l2on_market_analysis.dao;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.BatchPreparedStatementSetter;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;
import ru.namibios.lineage.l2on_market_analysis.model.L2onItem;
import ru.namibios.lineage.l2on_market_analysis.model.L2onMarketItem;
import ru.namibios.lineage.l2on_market_analysis.model.Request;

import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.util.Arrays;
import java.util.List;

@Repository
public class Dao {

    @Autowired
    private JdbcTemplate jdbcTemplate;

    private static final String SQL_REQUESTS = "select * from market_analysis.REQUEST";
    public List<Request> getRequests() {

        return jdbcTemplate.query(SQL_REQUESTS, (resultSet, i) -> {

            var request = new Request();
            request.setEntity(resultSet.getInt("ENTITY_ID"));
            request.setWorld(resultSet.getInt("WORLD_ID"));

            return request;

        });

    }

    private static final String SQL_INSERT_MARKET_ITEMS = "INSERT INTO market_analysis.L2_MARKET_ITEM VALUES(DEFAULT,?,?,?,?,?,?,?)";
    public void insertMarketItems(List<L2onMarketItem> items) {

        for (L2onMarketItem item : items) {

            var sale = item.getSale();
            var code = jdbcTemplate.batchUpdate(SQL_INSERT_MARKET_ITEMS, new BatchPreparedStatementSetter() {
                @Override
                public void setValues(PreparedStatement preparedStatement, int i) throws SQLException {

                    var data = sale.get(i);

                    preparedStatement.setInt(1, item.getId());
                    preparedStatement.setInt(2, item.getWorld());
                    preparedStatement.setTimestamp(3, item.getRequestTime());
                    preparedStatement.setString(4, "S");
                    preparedStatement.setInt(5, data.getPrice());

                    if (item.isStackable()) {
                        preparedStatement.setInt(6, data.getCount());
                    } else {
                        preparedStatement.setInt(6, data.getModification());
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

            System.out.println("сохранено " + ok + " из " + sale.size());

            var buy = item.getBuy();
            code = jdbcTemplate.batchUpdate(SQL_INSERT_MARKET_ITEMS, new BatchPreparedStatementSetter() {

                @Override
                public void setValues(PreparedStatement preparedStatement, int i) throws SQLException {

                    var data = buy.get(i);

                    preparedStatement.setInt(1, item.getId());
                    preparedStatement.setInt(2, item.getWorld());
                    preparedStatement.setTimestamp(3, item.getRequestTime());
                    preparedStatement.setString(4, "B");
                    preparedStatement.setInt(5, data.getPrice());

                    if (item.isStackable()) {
                        preparedStatement.setInt(6, data.getCount());
                    } else {
                        preparedStatement.setInt(6, 0);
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

            System.out.println("сохранено " + ok + " из " + buy.size());
        }

    }


    private static final String SQL_INSERT_ITEM = "INSERT INTO market_analysis.L2_ITEM VALUES(?,?)";
    public void insertItem(L2onItem l2onItem) {
        jdbcTemplate.update(SQL_INSERT_ITEM, l2onItem.getId(), l2onItem.getName());
    }
}