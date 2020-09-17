FROM adoptopenjdk:latest
WORKDIR /opt

RUN apt-get update
RUN apt-get upgrade -y
RUN apt-get install -y language-pack-ru

ENV LANGUAGE ru_RU.UTF-8
ENV LANG ru_RU.UTF-8
ENV LC_ALL ru_RU.UTF-8

RUN locale-gen ru_RU.UTF-8 && dpkg-reconfigure locales

ADD target/l2on-market-analysis.jar /opt

EXPOSE 8080
ENTRYPOINT ["java", "-jar", "l2on-market-analysis.jar"]