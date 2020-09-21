#!/bin/bash

source .init

docker run --rm -d -p 3000:3000 --name grafana \
 -v ${PATH_GRAFANA}:/var/lib/grafana \
 grafana/grafana