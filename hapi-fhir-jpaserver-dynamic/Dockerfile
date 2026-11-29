FROM jetty:12.0-jre17
USER jetty:jetty
RUN java -jar "$JETTY_HOME/start.jar" --add-modules=ee10-deploy
ADD ./target/hapi-fhir-jpaserver-dynamic.war /var/lib/jetty/webapps/root.war
EXPOSE 8080