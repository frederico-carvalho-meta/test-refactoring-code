FROM nexus.lojasrenner.com.br:5443/java/jdk:11-oraclelinux8-renner
ENV AB_OFF=true \
    TZ=America/Sao_Paulo \
    SPRING_PROFILES_ACTIVE="docker" \
    JAVA_OPTIONS="-Xms640m -Xmx640m -XX:NewRatio=5 -Duser.country=BR -Duser.language=pt"

ADD @project.artifactId@-@project.version@.jar $JAVA_APP_DIR/
