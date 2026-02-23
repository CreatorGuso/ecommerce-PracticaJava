# 🛒 Order Service

Microservicio de gestión de órdenes para el sistema de e-commerce.

## 📋 Endpoints

| Método | URL | Descripción |
|--------|-----|-------------|
| `POST` | `/api/orders` | Crear nueva orden |
| `GET` | `/api/orders` | Listar todas las órdenes |
| `GET` | `/api/orders/{id}` | Obtener orden por ID |
| `GET` | `/api/orders/user/{userId}` | Órdenes de un usuario |
| `PATCH` | `/api/orders/{id}/status?status=CONFIRMED` | Actualizar estado |

## 🚀 Despliegue en Kubernetes (Minikube)

### 1. Compilar el proyecto
```bash
mvn clean package -DskipTests
```

### 2. Construir imagen Docker en Minikube
```bash
# Apuntar Docker al daemon de Minikube
eval $(minikube docker-env)

# Construir la imagen
docker build -t order-service:latest .
```

### 3. Aplicar los manifests de Kubernetes
```bash
# Aplicar en orden
kubectl apply -f k8s/00-namespace.yaml
kubectl apply -f k8s/01-orderdb-config.yaml
kubectl apply -f k8s/03-orderdb-init-sql.yaml
kubectl apply -f k8s/02-orderdb-deployment.yaml
kubectl apply -f k8s/04-order-service-deployment.yaml
```

### 4. Verificar que todo esté corriendo
```bash
kubectl get pods -n ecommerce
kubectl get services -n ecommerce
```

### 5. Acceder al servicio
```bash
minikube service order-service -n ecommerce
# O con port-forward:
kubectl port-forward svc/order-service 8083:8083 -n ecommerce
```

## 🧪 Pruebas con curl

### Crear una orden
```bash
curl -X POST http://localhost:8083/api/orders \
  -H "Content-Type: application/json" \
  -d '{
    "userId": 1,
    "items": [
      { "productId": 1, "quantity": 2 },
      { "productId": 3, "quantity": 1 }
    ]
  }'
```

### Listar órdenes
```bash
curl http://localhost:8083/api/orders
```

### Obtener orden por ID
```bash
curl http://localhost:8083/api/orders/1
```

### Órdenes de un usuario
```bash
curl http://localhost:8083/api/orders/user/1
```

### Actualizar estado
```bash
curl -X PATCH "http://localhost:8083/api/orders/1/status?status=CONFIRMED"
```

## 🏗️ Estructura del proyecto

```
order-service/
├── src/main/java/com/ecommerce/orderservice/
│   ├── OrderServiceApplication.java
│   ├── controller/
│   │   └── OrderController.java
│   ├── service/
│   │   └── OrderService.java
│   ├── repository/
│   │   └── OrderRepository.java
│   ├── model/
│   │   ├── Order.java
│   │   ├── OrderItem.java
│   │   └── OrderStatus.java
│   ├── dto/
│   │   ├── OrderDTOs.java
│   │   ├── OrderResponse.java
│   │   └── ProductDTO.java
│   ├── client/
│   │   └── ProductServiceClient.java
│   ├── config/
│   │   └── AppConfig.java
│   └── exception/
│       ├── GlobalExceptionHandler.java
│       ├── OrderNotFoundException.java
│       ├── ProductNotFoundException.java
│       └── ProductServiceException.java
├── src/main/resources/
│   ├── application.properties
│   └── init.sql
├── k8s/
│   ├── 00-namespace.yaml
│   ├── 01-orderdb-config.yaml
│   ├── 02-orderdb-deployment.yaml
│   ├── 03-orderdb-init-sql.yaml
│   └── 04-order-service-deployment.yaml
├── Dockerfile
└── pom.xml
```

## ⚙️ Variables de entorno

| Variable | Default | Descripción |
|----------|---------|-------------|
| `DB_HOST` | `localhost` | Host de la base de datos |
| `DB_PORT` | `5435` | Puerto de la base de datos |
| `DB_NAME` | `orderdb` | Nombre de la base de datos |
| `DB_USER` | `postgres` | Usuario de PostgreSQL |
| `DB_PASSWORD` | `postgres` | Contraseña de PostgreSQL |
| `PRODUCT_SERVICE_URL` | `http://localhost:8082` | URL del Product Service |
