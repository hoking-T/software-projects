# ---------- 阶段 1：Maven 构建可执行 jar ----------
FROM maven:3.9-eclipse-temurin-21 AS builder
WORKDIR /build

# 阿里云镜像加速容器内依赖下载
COPY settings.xml /root/.m2/settings.xml
COPY pom.xml ./
RUN mvn -B dependency:go-offline

COPY src ./src
RUN mvn -B package -DskipTests

# ---------- 阶段 2：JRE 运行 ----------
FROM eclipse-temurin:21-jre
WORKDIR /app
COPY --from=builder /build/target/fitness-api-1.0.0.jar /app/app.jar

EXPOSE 8080
ENV TZ=Asia/Shanghai
ENV JAVA_OPTS=""

ENTRYPOINT ["sh", "-c", "java $JAVA_OPTS -jar /app/app.jar"]
