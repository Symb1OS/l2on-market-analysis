#!/bin/bash

source .init

rm -r ${PATH_GRAFANA}
rm -r ${PATH_MYSQL}

if [ ! -d "${PATH_PROJECT}" ]; then
  mkdir -p "${PATH_PROJECT}"
  chown :docker "${PATH_PROJECT}"
fi

if [ ! -d "${PATH_GRAFANA}" ]; then
  mkdir -p "${PATH_GRAFANA}"
  echo "Created volume dir: ${PATH_GRAFANA}"
  mkdir -p "${PATH_GRAFANA_ETC}"
  echo "Created volume dir: ${PATH_GRAFANA_ETC}"
  mkdir -p "${PATH_GRAFANA_LIB}"
  echo "Created volume dir: ${PATH_GRAFANA_LIB}"

  groupadd grafana -g 472
  useradd grafana -u 472 -g grafana
  chmod 770 "${PATH_GRAFANA_LIB}"
  chown grafana.grafana "${PATH_GRAFANA_LIB}"
fi

if [ ! -d "${PATH_MYSQL}" ]; then
  mkdir -p "${PATH_MYSQL}"
  echo "Created volume dir: ${PATH_MYSQL}"
  chown :docker "${PATH_MYSQL}"
fi