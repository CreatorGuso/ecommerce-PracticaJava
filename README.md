# E-commerce Microservices

Sistema de microservicios con **User Service**, **Product Service** y **Order Service** desplegados en Kubernetes (Minikube) — **Guía para Windows**.

## Prerrequisitos

Instalar las siguientes herramientas antes de comenzar:

| Herramienta | Descarga |
|-------------|----------|
| Docker Desktop | https://www.docker.com/products/docker-desktop |
| Minikube | https://minikube.sigs.k8s.io/docs/start |
| kubectl | https://kubernetes.io/docs/tasks/tools/install-kubectl-windows |
| Maven 3.9+ | https://maven.apache.org/download.cgi |
| Java 17 (JDK) | https://adoptium.net |

---

## Arquitectura

```
┌────────────────────────────────────────────────────┐
│              Namespace: ecommerce                  │
│                                                    │
│  ┌─────────────┐  ┌──────────────┐  ┌──────────── │
│  │ user-service│  │product-service│  │order-service│
│  │   :8081     │  │    :8082      │  │   :8083     │
│  └──────┬──────┘  └──────┬───────┘  └──────┬──────│
│         │                │                  │      │
│  ┌──────▼──────┐  ┌──────▼───────┐  ┌──────▼──────│
│  │   userdb    │  │  productdb   │  │   orderdb   │
│  │  (postgres) │  │  (postgres)  │  │  (postgres) │
│  └─────────────┘  └──────────────┘  └─────────────│
└────────────────────────────────────────────────────┘

Order Service ──(HTTP)──► Product Service
```

---

## Estructura del proyecto

```
ecommerce\
├── user-service\          ← Microservicio de usuarios
├── product-service\       ← Microservicio de productos
├── order-service\         ← Microservicio de órdenes
├── k8s\
│   ├── 01-namespace.yaml
│   ├── 02-user-service.yaml      (DB + App)
│   ├── 03-product-service.yaml   (DB + App)
│   └── 04-order-service.yaml     (DB + App)
└── README.md
```

---

## Despliegue paso a paso (PowerShell)

### 1. Iniciar Minikube

```powershell
minikube start --driver=docker
```

> Si es la primera vez, Minikube descargará la imagen base automáticamente.

### 2. Apuntar Docker al daemon de Minikube

```powershell
# En PowerShell (importante: NO usar cmd.exe para este paso)
& minikube -p minikube docker-env --shell powershell | Invoke-Expression
```

> antes de construir imágenes.

### 3. Construir las imágenes Docker

```powershell
docker build -t user-service:latest .\user-service
docker build -t product-service:latest .\product-service
docker build -t order-service:latest .\order-service
```

### 4. Aplicar los manifests de Kubernetes

```powershell
kubectl apply -f k8s\01-namespace.yaml
kubectl apply -f k8s\02-user-service.yaml
kubectl apply -f k8s\03-product-service.yaml
kubectl apply -f k8s\04-order-service.yaml
```

### 5. Verificar que los pods estén corriendo

```powershell
kubectl get pods -n ecommerce
```

Esperar hasta que todos los pods muestren `Running` y `READY 1/1`:

```
NAME                               READY   STATUS    RESTARTS
userdb-xxxx                        1/1     Running   0
user-service-xxxx                  1/1     Running   0
productdb-xxxx                     1/1     Running   0
product-service-xxxx               1/1     Running   0
orderdb-xxxx                       1/1     Running   0
order-service-xxxx                 1/1     Running   0
```

---

## Acceder a los servicios

```powershell
# Terminal 1 - User Service
kubectl port-forward svc/user-service 8081:8081 -n ecommerce

# Terminal 2 - Product Service
kubectl port-forward svc/product-service 8082:8082 -n ecommerce

# Terminal 3 - Order Service
kubectl port-forward svc/order-service 8083:8083 -n ecommerce
```



---

## Endpoints

### User Service (:8081)
| Método | URL | Descripción |
|--------|-----|-------------|
| GET | `/api/users` | Listar usuarios |
| GET | `/api/users/{id}` | Obtener usuario |
| POST | `/api/users` | Crear usuario |
| PUT | `/api/users/{id}` | Actualizar usuario |
| DELETE | `/api/users/{id}` | Eliminar usuario |

### Product Service (:8082)
| Método | URL | Descripción |
|--------|-----|-------------|
| GET | `/api/products` | Listar productos |
| GET | `/api/products?category=X` | Filtrar por categoría |
| GET | `/api/products/{id}` | Obtener producto |
| POST | `/api/products` | Crear producto |
| PUT | `/api/products/{id}` | Actualizar producto |
| DELETE | `/api/products/{id}` | Eliminar producto |

### Order Service (:8083)
| Método | URL | Descripción |
|--------|-----|-------------|
| POST | `/api/orders` | Crear orden |
| GET | `/api/orders` | Listar órdenes |
| GET | `/api/orders/{id}` | Obtener orden |
| GET | `/api/orders/user/{userId}` | Órdenes por usuario |
| PATCH | `/api/orders/{id}/status?status=X` | Cambiar estado |

---

## Pruebas rápidas

Se puede probar desde PowerShell con `curl` o usando **Postman** / **Insomnia**.

### Con PowerShell (curl ya viene incluido en Windows 10/11)

```powershell
# Listar usuarios
curl http://localhost:8081/api/users

# Listar productos
curl http://localhost:8082/api/products

# Crear una orden
curl -X POST http://localhost:8083/api/orders `
  -H "Content-Type: application/json" `
  -d '{\"userId\": 1, \"items\": [{\"productId\": 1, \"quantity\": 1}, {\"productId\": 3, \"quantity\": 2}]}'
```
### Con Postman (más cómodo para Windows)

Importar la siguiente colección manualmente creando requests en Postman:

- `GET http://localhost:8081/api/users`
- `GET http://localhost:8082/api/products`
- `POST http://localhost:8083/api/orders` con body:
```json
{
  "userId": 1,
  "items": [
    { "productId": 1, "quantity": 1 },
    { "productId": 3, "quantity": 2 }
  ]
}
```

---

## Comandos útiles de Kubernetes

```powershell
# Ver todos los recursos del namespace
kubectl get all -n ecommerce

# Ver logs de un servicio en tiempo real
kubectl logs -l app=order-service -n ecommerce -f

# Ver logs de un servicio específico
kubectl logs -l app=product-service -n ecommerce -f

# Reiniciar un deployment (útil si hay errores)
kubectl rollout restart deployment/order-service -n ecommerce
kubectl rollout restart deployment/product-service -n ecommerce
kubectl rollout restart deployment/user-service -n ecommerce

# Describir un pod (para ver errores de inicio)
kubectl describe pod -l app=order-service -n ecommerce

# Eliminar todo el namespace (borra todos los servicios)
kubectl delete namespace ecommerce

# Detener Minikube
minikube stop
```

---
