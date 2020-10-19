#!/bin/bash

if [ ! -d ~/docker-volume/l2on-market-analysis ]; then
  echo "For first time need init.."
  echo "Run for root dev/first-run.sh "
  exit
fi

# Require jdk14
export JAVA_HOME=/usr/lib/jvm/jdk-14
./mvnw clean package

docker-compose -p l2_market up --build -d