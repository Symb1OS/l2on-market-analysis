#!/bin/bash

BACKUP_DIR=~/backup/mysql_$(date +"%y_%m_%d")

status=$(docker ps --filter name=mysql --filter status=running -q)
if [ -z "$status" ]; then
  cp -r ~/docker-volume/l2on-market-analysis/mysql "$BACKUP_DIR"
else
  echo "mysql is running"
fi