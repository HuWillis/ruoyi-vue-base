# 将 Maven 缓存保留在本机的 BuildKit 中，运行镜像只复制本次生成的 JAR。
# @since 1.0.0
FROM maven:3.9-eclipse-temurin-17 AS build
WORKDIR /build
COPY platform/ruoyi-backend/ ./
RUN --mount=type=cache,id=ruoyi-vue-base-maven,target=/root/.m2/repository \
    mvn -B -ntp -DskipTests -pl ruoyi-server -am package
FROM eclipse-temurin:17-jre-jammy
WORKDIR /app
COPY --from=build /build/ruoyi-server/target/ruoyi-server.jar /app/server.jar
ENTRYPOINT ["java", "-Xms128m", "-Xmx1024m", "-jar", "/app/server.jar"]
