CREATE USER 'srv_grafana'@'%' IDENTIFIED BY 'PKP3Fdf@mBwK';
GRANT SELECT ON market_analysis.* to 'srv_grafana'@'%';

FLUSH PRIVILEGES;