#!/bin/bash

docker exec -it mysql mysqldump -t -p market_analysis FUNPAY > FUNPAY.sql
docker exec -it mysql mysqldump -t -p market_analysis L2_MARKET_ITEM > L2_MARKET_ITEM.sql