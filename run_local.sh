#!/bin/bash

# Load environment variables from .env file
if [ -f .env ]; then
  echo "Loading environment variables from .env file..."
  while IFS= read -r line || [ -n "$line" ]; do
    # Skip comments and empty lines
    if [[ ! "$line" =~ ^# ]] && [[ ! "$line" =~ ^[[:space:]]*$ ]]; then
      export "$line"
    fi
  done < .env
fi

# Create logs directory if it doesn't exist
mkdir -p local_logs

echo "Starting microservices locally..."

# Start each service on a unique port in the background
echo "Starting auth-service on port 8081..."
SERVER_PORT=8081 mvn -pl auth-service spring-boot:run -Dspring-boot.run.jvmArguments="-Xmx256m" > local_logs/auth-service.log 2>&1 &
AUTH_PID=$!

echo "Starting event-service on port 8082..."
SERVER_PORT=8082 mvn -pl event-service spring-boot:run -Dspring-boot.run.jvmArguments="-Xmx256m" > local_logs/event-service.log 2>&1 &
EVENT_PID=$!

echo "Starting ticketing-service on port 8083..."
SERVER_PORT=8083 mvn -pl ticketing-service spring-boot:run -Dspring-boot.run.jvmArguments="-Xmx256m" > local_logs/ticketing-service.log 2>&1 &
TICKETING_PID=$!

echo "Starting payment-service on port 8084..."
SERVER_PORT=8084 mvn -pl payment-service spring-boot:run -Dspring-boot.run.jvmArguments="-Xmx256m" > local_logs/payment-service.log 2>&1 &
PAYMENT_PID=$!

echo "Starting notification-service on port 8085..."
SERVER_PORT=8085 mvn -pl notification-service spring-boot:run -Dspring-boot.run.jvmArguments="-Xmx256m" > local_logs/notification-service.log 2>&1 &
NOTIFICATION_PID=$!

# echo "Starting search-service on port 8086..."
# SERVER_PORT=8086 mvn -pl search-service spring-boot:run > local_logs/search-service.log 2>&1 &
# SEARCH_PID=$!

# Wait for services to initialize before starting the gateway
echo "Waiting 6 seconds for services to initialize..."
sleep 6

echo "Starting api-gateway on port 8080..."
SERVER_PORT=8080 \
AUTH_SERVICE_URL=http://localhost:8081 \
EVENT_SERVICE_URL=http://localhost:8082 \
TICKETING_SERVICE_URL=http://localhost:8083 \
PAYMENT_SERVICE_URL=http://localhost:8084 \
NOTIFICATION_SERVICE_URL=http://localhost:8085 \
SEARCH_SERVICE_URL=http://localhost:8086 \
mvn -pl api-gateway spring-boot:run -Dspring-boot.run.jvmArguments="-Xmx128m" > local_logs/api-gateway.log 2>&1 &
GATEWAY_PID=$!

echo "All services started!"
echo "------------------------------------------------------------"
echo "  auth-service:         port 8081 (PID: $AUTH_PID)"
echo "  event-service:        port 8082 (PID: $EVENT_PID)"
echo "  ticketing-service:    port 8083 (PID: $TICKETING_PID)"
echo "  payment-service:      port 8084 (PID: $PAYMENT_PID)"
echo "  notification-service: port 8085 (PID: $NOTIFICATION_PID)"
echo "  api-gateway:          port 8080 (PID: $GATEWAY_PID)"
echo "------------------------------------------------------------"
echo "Logs are saved in 'local_logs/' directory (e.g. tail -f local_logs/api-gateway.log)."
echo ""
echo "Press [Ctrl+C] to stop all services."

# Trap Ctrl+C (SIGINT) to clean up all background processes
trap "echo ''; echo 'Stopping all services...'; for pid in \$AUTH_PID \$EVENT_PID \$TICKETING_PID \$PAYMENT_PID \$NOTIFICATION_PID \$SEARCH_PID \$GATEWAY_PID; do [ -n \"\$pid\" ] && kill \$pid 2>/dev/null; done; exit" INT

wait
