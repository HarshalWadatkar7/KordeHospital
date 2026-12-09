FROM tomcat:10.1-jdk21

# Install curl to fetch modern MySQL Connector/J 8.4 (supports TiDB Cloud & MySQL 8 SSL)
RUN apt-get update && apt-get install -y --no-install-recommends curl && rm -rf /var/lib/apt/lists/*

WORKDIR /app

# Copy source code and web assets
COPY src ./src

# Prepare Tomcat ROOT webapp so website opens directly at "/"
RUN rm -rf /usr/local/tomcat/webapps/* \
    && cp -r src/main/webapp /usr/local/tomcat/webapps/ROOT \
    && rm -rf /usr/local/tomcat/webapps/ROOT/WEB-INF/classes/* \
    && rm -f /usr/local/tomcat/webapps/ROOT/WEB-INF/lib/mysql-connector.jar \
    && mkdir -p /usr/local/tomcat/webapps/ROOT/WEB-INF/lib \
    && mkdir -p /usr/local/tomcat/webapps/ROOT/WEB-INF/classes \
    && curl -fSL -o /usr/local/tomcat/webapps/ROOT/WEB-INF/lib/mysql-connector-j-8.4.0.jar \
       https://repo1.maven.org/maven2/com/mysql/mysql-connector-j/8.4.0/mysql-connector-j-8.4.0.jar

# Compile all Java servlets and listeners directly inside Tomcat environment
RUN javac -encoding UTF-8 \
    -cp "/usr/local/tomcat/lib/servlet-api.jar:/usr/local/tomcat/webapps/ROOT/WEB-INF/lib/mysql-connector-j-8.4.0.jar" \
    -d /usr/local/tomcat/webapps/ROOT/WEB-INF/classes \
    src/main/java/com/kordehospital/*.java

# Optimize JVM memory for 512MB free cloud tier (Render / Koyeb)
ENV CATALINA_OPTS="-Xms128m -Xmx360m -XX:+UseSerialGC"

EXPOSE 8080

# Bind Tomcat dynamically to Render's $PORT environment variable (defaults to 8080)
CMD ["sh", "-c", "sed -i \"s/port=\\\"8080\\\"/port=\\\"${PORT:-8080}\\\"/g\" /usr/local/tomcat/conf/server.xml && catalina.sh run"]
