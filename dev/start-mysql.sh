#!/bin/bash

MYSQL_DIR=~/docker-volume/l2on-market-analysis/mysql

status=$(docker ps --filter name=mysql --filter status=running -q)
if [ -z "$status" ]; then
docker run --rm --name mysql \
        -p 3306:3306 \
        -v $PWD/../mysql/my.cnf:/etc/mysql/conf.d/my.cnf \
        -v ${MYSQL_DIR}:/var/lib/mysql \
        -e MYSQL_ROOT_PASSWORD=pa55word \
        -d mysql:5.7
else
  echo "mysql is running"
fi