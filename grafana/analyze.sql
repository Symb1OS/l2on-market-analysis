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

/* интересные товары за период.
Предлагаются товары с ценой ниже средней по рынку.
*/
SET @from_date := '2020-09-30 00:00:00';
SET @to_date := '2020-10-02 00:00:00';
SET @world := 3502;

select  distinct i.NAME, middle.L2_ITEM_ID, middle.WORLD_ID,
                 --m.L2_ITEM_ID, m.WORLD_ID, m.TYPE,
                 i.STACKABLE,m.AMOUNT,format(middle.price, 0) as middle_price, format(m.PRICE,0) as PRICE,
                 (middle.price - m.price) as PROFIT, (middle.price - m.price)/middle.price*100 as percent
from (
         select m.L2_ITEM_ID, m.WORLD_ID, avg(price) as price, count(*) as count from market_analysis.L2_MARKET_ITEM m
         where time between @from_date and @to_date and type = 'S' and world_id = @world
         group by m.L2_ITEM_ID, m.WORLD_ID
     ) middle
         left join market_analysis.L2_MARKET_ITEM m on m.L2_ITEM_ID = middle.L2_ITEM_ID and m.WORLD_ID = middle.WORLD_ID and m.time between @from_date and @to_date and m.type = 'S' and m.price < middle.price and m.world_id = @world
         left join market_analysis.L2_ITEM i on i.id = m.L2_ITEM_ID
where m.L2_ITEM_ID is not null