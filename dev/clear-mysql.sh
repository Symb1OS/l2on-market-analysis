#!/bin/bash


status=$(docker ps --filter name=mysql --filter status=running -q)

if [ -z "$status" ]; then
  rm -r ~/docker-volume/l2on-market-analysis/mysql/*
else
  echo "mysql is running.."
fi