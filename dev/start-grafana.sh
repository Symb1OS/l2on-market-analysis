#!/bin/bash

#groupadd grafana -g 472
#useradd grafana -u 472 -g grafana
#chmod 770 /opt/grafana
#chown grafana.grafana /opt/grafana

docker run --rm -d -p 3000:3000 --name grafana \
 -v /opt/grafana:/var/lib/grafana \
 grafana/grafana