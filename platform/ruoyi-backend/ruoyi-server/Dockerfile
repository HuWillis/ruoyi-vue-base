# @since 1.0.0
# 使用 Java 17 运行已打包的后端应用。镜像构建前需完成 Maven 打包。
FROM eclipse-temurin:17-jre

RUN mkdir -p /ruoyi-server
WORKDIR /ruoyi-server
# 构建上下文为 ruoyi-server 模块目录。
COPY ./target/ruoyi-server.jar app.jar

# 设置容器默认时区，保持日志时间与本地部署约定一致。
ENV TZ=Asia/Shanghai
# 运行时可通过 JAVA_OPTS 覆盖默认堆内存和 JVM 参数。
ENV JAVA_OPTS="-Xms512m -Xmx512m -Djava.security.egd=file:/dev/./urandom"

# ARGS 位于 JAR 文件名之后，传递给 Spring Boot 应用。
ENV ARGS=""

# 声明默认容器端口，实际监听地址和端口由应用配置决定。
EXPOSE 48080

CMD java ${JAVA_OPTS} -jar app.jar $ARGS
