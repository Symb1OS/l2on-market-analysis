# L8000
select
    time,
    price as sell
from market_analysis.L2_MARKET_ITEM i
where i.L2_ITEM_ID = 93629 and i.TYPE = 'S'
order by time;

select
    time,
    price as buy
from market_analysis.L2_MARKET_ITEM i
where i.L2_ITEM_ID = 93629 and i.TYPE = 'B'
order by time;
# ------------------------------------------------
select
    i.REQUEST_TIME as time,
    min(price) as 'Min sell price'
from market_analysis.L2_MARKET_ITEM i
where i.L2_ITEM_ID = 93629 and i.TYPE = 'S'
  and TIME > current_date
group by i.REQUEST_TIME;

select
    i.REQUEST_TIME as time,
    max(price) as 'Max buy price'
from market_analysis.L2_MARKET_ITEM i
where i.L2_ITEM_ID = 93629 and i.TYPE = 'B'
  and TIME > current_date
group by i.REQUEST_TIME;
# ------------------------------------------------

# L1000
select
    i.REQUEST_TIME as time,
    min(price) as 'Min sell price'
from market_analysis.L2_MARKET_ITEM i
where i.L2_ITEM_ID = 93628 and i.TYPE = 'S'
  and TIME > current_date
group by i.REQUEST_TIME;

select
    i.REQUEST_TIME as time,
    max(price) as 'Max buy price'
from market_analysis.L2_MARKET_ITEM i
where i.L2_ITEM_ID = 93628 and i.TYPE = 'B'
  and TIME > current_date
group by i.REQUEST_TIME;

# ------------------------------------------------

/*WORLD_ID = (select id from WORLD where name = "$server")*/
