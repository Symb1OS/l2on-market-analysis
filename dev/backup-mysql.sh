#!/bin/bash

MYSQL_BACKUP_DIR=~/backup/mysql_$(date +"%y_%m_%d")
GRAFANA_BACKUP_DIR=~/backup/grafana_$(date +"%y_%m_%d")

status=$(docker ps --filter name=mysql --filter status=running -q)
if [ -z "$status" ]; then
  cp -r ~/docker-volume/l2on-market-analysis/mysql "$MYSQL_BACKUP_DIR"
else
  echo "mysql is running"
fi

status=$(docker ps --filter name=grafana --filter status=running -q)
if [ -z "$status" ]; then
  cp -r ~/docker-volume/l2on-market-analysis/grafana "$GRAFANA_BACKUP_DIR"
else
  echo "grafana is running"
fi