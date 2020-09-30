/* запрос на быстрый профит */
select
    i.id,sale.world_id,buy.world_id, i.name,
    sale.time sale_time, buy.time buy_time, sale.price as sale,
    buy.price as buy, (buy.price - sale.price) as profit
from market_analysis.L2_ITEM i
  left join (select id as server from market_analysis.WORLD where name = 'Scarlet' or name = 'Azure') s on 1=1
  left join (
    select L2_ITEM_ID, WORLD_ID, time, min(price) as price from market_analysis.L2_MARKET_ITEM where type = 'S' and time between '2020-09-30 00:00:00' and '2020-09-30 13:15:29' group by L2_ITEM_ID, WORLD_ID, time
  ) sale on i.id = sale.L2_ITEM_ID and sale.WORLD_ID = s.server
  left join (
  select L2_ITEM_ID, WORLD_ID, time, max(price) as price from market_analysis.L2_MARKET_ITEM where type = 'B' and time between '2020-09-30 00:00:00' and '2020-09-30 13:15:29' group by L2_ITEM_ID, WORLD_ID, time
  ) buy on i.id = buy.L2_ITEM_ID and buy.WORLD_ID = s.server
where sale.price is not null and buy.price is not null
and sale.price <= buy.price;

/* популярные товары за период */
select n.name, a.* from (
    select
        m.L2_ITEM_ID,
        m.WORLD_ID,
        m.TYPE,
        count(*) as cnt
    from market_analysis.L2_MARKET_ITEM m
    where time between '2020-09-30 00:00:00' and '2020-09-30 13:15:29'
    group by m.L2_ITEM_ID, m.WORLD_ID, type
    order by L2_ITEM_ID
) a
left join market_analysis.L2_ITEM n on a.L2_ITEM_ID = n.id
where world_id = 3502  and type = 'S' and cnt > 20
order by cnt desc;