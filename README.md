<p align="center">
  <img src="src/main/resources/images/Logo%20PADELINHO.png" alt="Padelinho Club" width="250">
</p>
<h1 align="center">PADELINHO CLUB</h1>
 
<p align="center">
  Aplicación de escritorio para gestionar los usuarios, las pistas y la disponibilidad de un club de pádel.
</p>
<p align="center">
  <img src="https://img.shields.io/badge/Java-21-orange?logo=openjdk&logoColor=white" alt="Java 21">
  <img src="https://img.shields.io/badge/JavaFX-21.0.8-blue" alt="JavaFX 21.0.8">
  <img src="https://img.shields.io/badge/MySQL-8-4479A1?logo=mysql&logoColor=white" alt="MySQL 8">
  <img src="https://img.shields.io/badge/Maven-build-C71A36?logo=apachemaven&logoColor=white" alt="Maven">
</p>
Desarrollada por Luis Santiago Morales y Younes Baddou Razzouki para DAW — MP12, en el INS La Pineda, curso 2026–2027.
 
## Índice
 
- [Tecnologías](#tecnologías)
- [Funcionalidades](#funcionalidades)
- [Ejecutar el proyecto](#ejecutar-el-proyecto)
- [Sprints](#sprints)
- [Enlaces](#enlaces)
## Tecnologías
 
- **Java 21** y **JavaFX 21.0.8**
- **FXML** y **CSS** para la interfaz
- **MySQL** y **JDBC** para la base de datos
- **Maven** para dependencias y ejecución
- **NetBeans / VS Code** y **Scene Builder**
## Funcionalidades
 
- [x] Registro e inicio de sesión con aprobación del administrador
- [x] Gestión de usuarios y pistas
- [x] Calendario con estados *Disponible*, *Ocupada* y *Mantenimiento*
- [ ] Programación y consulta de mantenimientos *(en desarrollo)*
- [ ] Reservas, historial y acceso web móvil *(previstos para el Sprint 4)*
## Ejecutar el proyecto
 
### Requisitos
 
- JDK 21 o superior
- Maven
- MySQL 8
### Pasos
 
1. Clona el repositorio y abre la carpeta del proyecto en tu IDE.
```bash
git clone https://github.com/luissantiag0/padelinho.git
```
 
2. Crea la base de datos `padelinho` e importa `padelinho.sql` en una instalación nueva.
3. Configura la URL, el usuario y la contraseña de MySQL en:
```
src/main/java/com/mycompany/padelinho/modelo/ConexionBD.java
```
 
4. Ejecuta desde la raíz del proyecto:
```bash
mvn clean compile
mvn javafx:run
```
 
También puedes ejecutar Maven desde el IDE.
 
> [!NOTE]
> Las cuentas registradas deben ser aprobadas por el administrador antes de iniciar sesión.
 
## Sprints
 
| Sprint | Contenido | Estado |
| :---: | --- | :---: |
| 1 | Análisis, diagramas y configuración del proyecto | ✅ Finalizado |
| 2 | Conexión, login, usuarios, pistas y roles | ✅ Finalizado |
| 3 | Estados, bloqueo de pistas y mantenimiento | 🚧 En desarrollo |
| 4 | Reservas, historial, web móvil y documentación | ⏳ Pendiente |
 
**Entrega web móvil:** 08/01/2027 · **Presentación:** 14/01/2027
 
## Enlaces
 
| Recurso | Enlace |
| --- | --- |
| GitHub | [luissantiag0/padelinho](https://github.com/luissantiag0/padelinho) |
| Documentación y diagramas | [Carpeta en Drive](https://drive.google.com/drive/folders/1BlJZBSvUbQkypYk6Z-Gm7JiVKoQNLMCP) |
| Diseño | [Figma](https://www.figma.com/design/OrjuI4MH2EHsQE5YEXvxVr/Figma_Proy1) |
| Trello | [Sprint 1](https://trello.com/b/M8TH3vxG/sprint-1) · [Sprint 2](https://trello.com/b/NsokGsZX/sprint-2) · [Sprint 3](https://trello.com/b/Hhp2ACbV/sprint-3) |
 
