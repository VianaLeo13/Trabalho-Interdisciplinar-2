# syntax=docker/dockerfile:1
# -----------------------------------------------------------------------------
# Imagem de execução da Elite Construções.
#
# Princípio "construa uma vez, implante muitas": o jar é gerado UMA única vez na
# Etapa de Commit do pipeline (mvn verify) e apenas copiado aqui. O mesmo binário
# que passou nos testes é o que segue para aceitação e para produção.
#
# Uso local:  ./mvnw -DskipUnitTests -DskipIntegrationTests package
#             docker build -t elite-construcoes:local .
# -----------------------------------------------------------------------------
FROM eclipse-temurin:21-jre-alpine

ARG VERSION=dev
ARG REVISION=desconhecida

LABEL org.opencontainers.image.title="Elite Construções" \
      org.opencontainers.image.description="Sistema de gestão de obras (clientes e construtoras)" \
      org.opencontainers.image.version="${VERSION}" \
      org.opencontainers.image.revision="${REVISION}" \
      org.opencontainers.image.source="https://github.com/Paulooassis/Trabalho-Interdisciplinar-2" \
      org.opencontainers.image.vendor="PUC Minas"

# Executa como usuário sem privilégios
RUN addgroup -S elite && adduser -S elite -G elite

WORKDIR /app
COPY target/elite-construcoes-*.jar app.jar

USER elite
EXPOSE 8080

ENV JAVA_OPTS="-XX:MaxRAMPercentage=75 -Djava.security.egd=file:/dev/./urandom"

HEALTHCHECK --interval=10s --timeout=5s --start-period=90s --retries=6 \
  CMD wget -qO- http://127.0.0.1:8080/actuator/health | grep -q '"status":"UP"' || exit 1

ENTRYPOINT ["sh", "-c", "exec java $JAVA_OPTS -jar /app/app.jar"]
