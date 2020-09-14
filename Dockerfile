FROM openjdk:14-alpine
WORKDIR /opt

ADD target/l2on-market-analysis.jar /opt

EXPOSE 8080
ENTRYPOINT ["java", "-jar", "l2on-market-analysis.jar"]