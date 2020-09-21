#!/bin/bash

source .init

status=$(docker ps --filter name=mysql --filter status=running -q)

if [ -z "$status" ]; then
docker run --rm --name mysql \
        -p 3306:3306 \
        -v /home/symbios/work/workspace/github/l2on-market-analysis/mysql/my.cnf:/etc/mysql/conf.d/my.cnf \
        -v ${PATH_MYSQL}:/var/lib/mysql \
        -e MYSQL_ROOT_PASSWORD=pa55word \
        -d mysql:5.7
else
  echo "mysql is running"
fi