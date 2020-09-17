#!/bin/bash

# Require jdk14
./mvnw clean package

docker-compose -p l2_market up --build -d