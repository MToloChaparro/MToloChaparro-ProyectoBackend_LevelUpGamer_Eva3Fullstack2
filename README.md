# 🎮 Level-Up Games — Backend Web

![React](https://img.shields.io/badge/React-18+-61DAFB?style=flat&logo=react&logoColor=black)
![Vite](https://img.shields.io/badge/Vite-5+-646CFF?style=flat&logo=vite&logoColor=white)
![Bootstrap](https://img.shields.io/badge/Bootstrap-5.3-7952B3?style=flat&logo=bootstrap&logoColor=white)
![JWT](https://img.shields.io/badge/Auth-JWT%20Bearer-000000?style=flat&logo=jsonwebtokens&logoColor=white)
![Testing](https://img.shields.io/badge/Testing-Jasmine%20%2B%20Karma-8A4182?style=flat)

Aplicación web frontend desarrollada con **React**, **Vite** y **Bootstrap 5** para la tienda online de videojuegos, consolas y coleccionables **Tienda Gamer**. Se conecta mediante API REST (`/api/v1`) con el backend en **Spring Boot 3.3.5 + MySQL**, implementando autenticación stateless con **JWT**, control de acceso basado en roles, catálogo jerárquico de categorías y carrito de compras persistente.

- **Estudiante** Matias Toloza Chaparro
- **Asignatura:** Desarrollo Fullstack II (`DSY1104`) - Ing. Informatica
- Duoc Uc - Sede Maipú
---
## Contexto de Negocio
LevelUp Gamer nace como un emprendimiento chileno dedicado a la comercialización de videojuegos físicos y digitales como también consolas de última generación. Desde la administración del negocio, se identificaron cinco necesidades críticas que el sistema debía resolver:

- **Centralización y control del inventario en tiempo real**: Evitar quiebres de stock y ventas de productos agotados mediante un catálogo conectado a una base de datos centralizada, con alertas tempranas cuando un artículo alcanza su nivel de stock crítico.

- **Organización clara de un catálogo diverso**: Facilitar que los compradores encuentren rápidamente lo que buscan separando el inventario en macro-categorías (Videojuegos, Consolas, Figuras, Accesorios) y subcategorías por plataforma o marca (PlayStation, Xbox, Nintendo, Steam, Bandai), además de destacar ofertas vigentes.

- **Autogestión del negocio sin depender de soporte técnico**: Contar con un panel administrativo intuitivo que permita al dueño crear, editar y eliminar productos (incluida una galería ordenada de hasta ocho imágenes por producto), administrar categorías y actualizar precios promocionales de forma inmediata.

- **Delegación segura de tareas mediante roles**: Permitir que el personal de ventas (Vendedores) consulte el catálogo y revise las órdenes recibidas para preparar los despachos, sin darles permisos para modificar precios, eliminar inventario o alterar configuraciones críticas reservadas al Administrador.

- Trazabilidad completa de ventas y despachos: Automatizar el proceso de compra con cálculo de totales, registro de dirección de entrega por región y comuna de Chile, generación de comprobantes de orden e historial de pedidos tanto para el cliente como para el seguimiento interno del negocio (Recibida, En preparación, Enviada, Entregada).
---

## Tecnologías Utilizadas

* **Java 17+**
* **Spring Boot 3.3.5**
  * Spring Web (API REST versionada bajo `/api/v1`)
  * Spring Data JPA / Hibernate
  * Spring Security + JWT (Access Token & Refresh Token)
  * Spring Validation (Jakarta Bean Validation)
* **MySQL 8** (Base de datos relacional `tienda_gamer`)
* **Swagger / OpenAPI 3** (`springdoc-openapi`)
* **Lombok**
* **Maven 3.9+**

---

## Requisitos Previos

1. **JDK 17** o superior instalado.
2. **Maven 3.9+** (o usar el wrapper `./mvnw` incluido en el proyecto).
3. **MySQL 8** corriendo en `localhost:3306` (por ejemplo, mediante **XAMPP** o MySQL Server).

---

## Configuración y Ejecución

### 1. Variables de Entorno (Opcional / Recomendado)

El archivo `src/main/resources/application.properties` cuenta con valores por defecto listos para desarrollo local con XAMPP (`root` sin contraseña), pero admite sobrescritura mediante variables de entorno:

| Variable | Descripción | Valor por defecto |
| :--- | :--- | :--- |
| `DB_USER` | Usuario de la base de datos MySQL | `root` |
| `DB_PASSWORD` | Contraseña de MySQL | *(vacío)* |
| `JWT_SECRET` | Clave secreta para firmar tokens JWT (mín. 32 caracteres) | `cambia-esta-clave-por-una-de-al-menos-32-caracteres` |
| `CORS_ORIGIN` | Origen permitido para el frontend en React | `http://localhost:5173` |
| `ADMIN_PASSWORD` | Contraseña inicial del administrador sembrado | `Adm1n#2026` |
| `VENDEDOR_PASSWORD` | Contraseña inicial del vendedor sembrado | `Vend#2026!` |

### 2. Arrancar el Servidor

Clona el repositorio, entra en la carpeta raíz del proyecto backend y ejecuta:

**En Windows PowerShell:**
```powershell
# Ajusta la ruta para que apunte a un JDK 17 o superior instalado.
$env:JAVA_HOME = "C:\Program Files\Java\jdk-21.0.11"
$env:Path = "$env:JAVA_HOME\bin;$env:Path"
$env:DB_USER = "root"
$env:DB_PASSWORD = ""
$env:JWT_SECRET = "clave-secreta-tienda-gamer-fullstack2-2026"
mvn spring-boot:run
```

**En Linux / macOS / Git Bash:**
```bash
export DB_USER=root
export DB_PASSWORD=""
export JWT_SECRET="clave-secreta-tienda-gamer-fullstack2-2026"
mvn spring-boot:run
```

El backend queda disponible en `http://localhost:8081` por defecto. Si necesitas otro puerto, configura `SERVER_PORT`. El frontend usa `http://localhost:8081/api/v1` por defecto; puedes cambiarlo con `VITE_API_URL`.

### 3. Ejecutar las Pruebas

Desde la raíz del proyecto, ejecuta:

```powershell
mvn clean test
```

`clean` elimina clases de test antiguas antes de recompilar y ejecutar la suite.

### 📁 - Estructura del Proyecto
```bash
Evaluacion_FullstackII-main/
├── public/                        # Archivos estáticos públicos
├── src/
│   ├── assets/                    # Recursos gráficos
│   ├── components/
│   │   ├── Navbar.jsx             # Navegación responsiva, buscador y menú según rol
│   │   ├── ProductCard.jsx        # Tarjeta de producto con badge de oferta y stock
│   │   └── ProtectedRoute.jsx     # Protección de rutas por sesión y rol
│   ├── context/
│   │   ├── AuthContext.jsx        # Autenticación JWT y control de roles
│   │   └── CartContext.jsx        # Lógica y persistencia del carrito
│   ├── data/                      # Regiones/comunas de Chile y artículos de blog
│   ├── pages/
│   │   ├── AdminPage.jsx          # Panel administrativo (Administrador / Vendedor)
│   │   ├── BlogArticlePage.jsx    # Detalle de artículo del blog
│   │   ├── CartPage.jsx           # Vista del carrito de compras
│   │   ├── CheckoutPage.jsx       # Formulario de envío y confirmación de compra
│   │   ├── Home.jsx               # Portada, catálogo, ofertas y filtro macro/subcategorías
│   │   ├── InfoPage.jsx           # Nosotros, Blog y Contacto
│   │   ├── LoginPage.jsx          # Inicio de sesión
│   │   ├── ProductPage.jsx        # Detalle de producto
│   │   ├── ProfilePage.jsx        # Perfil e historial de órdenes del usuario
│   │   ├── PurchaseResultPage.jsx # Comprobante de resultado de compra
│   │   └── RegisterPage.jsx       # Registro de nuevos clientes
│   ├── services/
│   │   └── api.js                 # Cliente REST hacia Spring Boot
│   ├── test/                      # Pruebas unitarias Jasmine + Karma (*.test.jsx)
│   ├── App.jsx                    # Definición de rutas
│   ├── App.css                    # Estilos personalizados
│   ├── index.css                  # Estilos globales
│   └── main.jsx                   # Punto de entrada (React + Bootstrap CSS/JS)
├── .env                           # Configuración VITE_API_URL
├── package.json                   # Dependencias y scripts
└── README.md                      # Documentación del repositorio
```
