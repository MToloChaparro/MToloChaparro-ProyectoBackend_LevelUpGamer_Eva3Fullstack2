# 🎮 Tienda Gamer (LevelUp Gamer) — Frontend Web

![React](https://img.shields.io/badge/React-18+-61DAFB?style=flat&logo=react&logoColor=black)
![Vite](https://img.shields.io/badge/Vite-5+-646CFF?style=flat&logo=vite&logoColor=white)
![Bootstrap](https://img.shields.io/badge/Bootstrap-5.3-7952B3?style=flat&logo=bootstrap&logoColor=white)
![JWT](https://img.shields.io/badge/Auth-JWT%20Bearer-000000?style=flat&logo=jsonwebtokens&logoColor=white)
![Testing](https://img.shields.io/badge/Testing-Jasmine%20%2B%20Karma-8A4182?style=flat)

Aplicación web frontend desarrollada con **React**, **Vite** y **Bootstrap 5** para la tienda online de videojuegos, consolas y coleccionables **Tienda Gamer**. Se conecta mediante API REST (`/api/v1`) con el backend en **Spring Boot 3.3.5 + MySQL**, implementando autenticación stateless con **JWT**, control de acceso basado en roles, catálogo jerárquico de categorías y carrito de compras persistente.

> **Asignatura:** Desarrollo Fullstack II (`DSY1104`) — Evaluación Final Transversal (Duoc UC)

---

## 📑 Tabla de Contenidos

1. [Requisitos e Instalación](#-requisitos-e-instalación)
2. [Cuentas de Usuario y Credenciales de Prueba](#-cuentas-de-usuario-y-credenciales-de-prueba)
3. [Matriz de Permisos y Accesos por Rol](#-matriz-de-permisos-y-accesos-por-rol)
4. [Flujos de Prueba Recomendados (Evaluación)](#-flujos-de-prueba-recomendados-evaluación)
5. [Arquitectura e Integración REST](#-arquitectura-e-integración-rest)
6. [Reglas de Negocio y Validaciones](#-reglas-de-negocio-y-validaciones)
7. [Pruebas Unitarias (Jasmine + Karma)](#-pruebas-unitarias-jasmine--karma)
8. [Estructura del Proyecto](#-estructura-del-proyecto)

---

## ⚙️ Requisitos e Instalación

### Requisitos previos
* **Node.js 18+** y **npm 9+**
* **Backend Spring Boot** activo en `http://localhost:8080` conectado a MySQL (`tienda_gamer`)

### Pasos de ejecución

```bash
# 1. Clonar el repositorio
git clone <URL_DE_TU_REPOSITORIO_FRONTEND>
cd Evaluacion_FullstackII-main

# 2. Instalar dependencias
npm install

# 3. Verificar archivo .env en la raíz del proyecto
echo "VITE_API_URL=http://localhost:8080/api/v1" > .env

# 4. Iniciar servidor de desarrollo
npm run dev
