FROM node:20-alpine AS frontend
WORKDIR /workspace/react-frontend
COPY react-frontend/package*.json ./
RUN npm ci
COPY react-frontend/ ./
# Railway injects service variables during Docker builds only when declared
# as build arguments. This value is public and is compiled into the admin UI.
ARG VITE_CUSTOMER_PORTAL_URL
ENV VITE_CUSTOMER_PORTAL_URL=${VITE_CUSTOMER_PORTAL_URL}
RUN npm run build

FROM maven:3.9-eclipse-temurin-17 AS backend
WORKDIR /workspace
COPY . .
COPY --from=frontend /workspace/user-portal/src/main/resources/static/ user-portal/src/main/resources/static/
COPY --from=frontend /workspace/admin-portal/src/main/resources/static/ admin-portal/src/main/resources/static/
RUN mvn -B -DskipTests package

FROM eclipse-temurin:17-jre
WORKDIR /app
COPY --from=backend /workspace/user-portal/target/user-portal-2.0.0.jar /app/user-portal.jar
COPY --from=backend /workspace/admin-portal/target/admin-portal-2.0.0.jar /app/admin-portal.jar
ENV SPRING_PROFILES_ACTIVE=mysql
EXPOSE 80
CMD ["sh", "-c", "if [ \"$PORTAL\" = admin ]; then exec java -Dserver.port=\"${PORT:-80}\" -jar /app/admin-portal.jar; elif [ \"$PORTAL\" = user ]; then exec java -Dserver.port=\"${PORT:-80}\" -jar /app/user-portal.jar; else echo 'Set PORTAL to user or admin' >&2; exit 2; fi"]
