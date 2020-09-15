#!/bin/bash

docker run --rm --name mysql \
        -p 3306:3306 \
        -v /home/symbios/work/workspace/github/l2on-market-analysis/mysql/my.cnf:/etc/mysql/conf.d/my.cnf \
        -v /home/symbios/work/workspace/github/l2on-market-analysis/mysql/init.sql:/docker-entrypoint-initdb.d/init.sql \
        -e MYSQL_ROOT_PASSWORD=pa55word \
        -d mysql:5.6