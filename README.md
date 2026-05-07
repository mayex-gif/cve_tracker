# 🛡️ CVE Tracker & Alerter

Un sistema automatizado de Inteligencia de Amenazas (Threat Intelligence) desarrollado en **Java / Spring Boot**. Este backend rastrea continuamente la base de datos nacional de vulnerabilidades (NVD) y alerta a los usuarios suscritos cuando se detectan nuevas amenazas que afectan a sus tecnologías de interés.

## 📝 Descripción del Proyecto

El CVE Tracker nace con la necesidad de automatizar la vigilancia de seguridad informática. En lugar de revisar manualmente bases de datos públicas, este sistema implementa un motor de búsqueda programado (Polling) que se sincroniza con la API 2.0 de la NVD, almacena el histórico en una base de datos relacional y notifica asincrónicamente a los usuarios mediante correo electrónico.

## ✨ Características Principales

* **Sincronización Autónoma:** Tarea programada (`@Scheduled`) que consulta la NVD cada 30 minutos utilizando el patrón "Catch-up Sync" (High-Water Mark) para no perder ninguna vulnerabilidad, incluso si el servidor se reinicia.
* **Vigilante de Alertas (Early Warning):** Procesamiento en segundo plano (`@Async`) que cruza la descripción de los nuevos CVEs con las palabras clave/tecnologías de los suscriptores.
* **Notificaciones por Correo:** Integración con JavaMailSender para emitir alertas tempranas directamente a la bandeja de entrada del usuario.
* **Paginación y Ordenamiento desde el Backend:** Manejo eficiente de grandes volúmenes de datos utilizando `Pageable` y `Sort` de Spring Data JPA.
* **Seguridad de Configuración:** Credenciales y URLs sensibles gestionadas 100% mediante variables de entorno.
* **Manejo de Errores de Red:** Cliente HTTP (`RestClient`) configurado con timeouts y resiliencia ante caídas de la API externa.

## 🛠️ Stack Tecnológico

* **Lenguaje:** Java 17+
* **Framework:** Spring Boot 3.x
* **Módulos de Spring:** Web, Data JPA, Mail, Scheduling
* **Base de Datos:** MySQL
* **Cliente HTTP:** Spring RestClient
* **Integraciones Externas:** API de NVD (NIST)

## 🚀 Instalación y Configuración (Entorno Local)

### 1. Prerrequisitos
* Tener instalado Java 17 o superior.
* Tener instalado MySQL Server.
* Obtener una [API Key de la NVD](https://nvd.nist.gov/developers/request-an-api-key).
* Tener una cuenta de Gmail y generar una "Contraseña de Aplicación" para el envío de correos.

### 2. Clonar el repositorio
```bash
git clone [https://github.com/TU_USUARIO/cve-tracker.git](https://github.com/TU_USUARIO/cve-tracker.git)
cd cve-tracker
```

### 3. Configurar Variables de Entorno
Para proteger las credenciales, el sistema no incluye contraseñas hardcodeadas. Debes configurar las siguientes variables de entorno en tu IDE o sistema operativo antes de ejecutar la aplicación:

| Variable | Descripción | Ejemplo |
| :--- | :--- | :--- |
| `DB_URL` | URL de conexión a MySQL | `jdbc:mysql://localhost:3306/cve_tracker` |
| `DB_USERNAME` | Usuario de MySQL | `root` |
| `DB_PASSWORD` | Contraseña de MySQL | `tu_password_local` |
| `NVD_API_KEY` | Clave oficial de la NVD | `1234abcd-56ef...` |
| `MAIL_USERNAME` | Tu correo emisor | `tu_correo@gmail.com` |
| `MAIL_PASSWORD` | Contraseña de aplicación | `abcd efgh ijkl mnop` |
| `GEMINI_API_KEY`| (Opcional) API Key de Google Gemini | `AIzaSy...` |

### 4. Ejecutar la Aplicación
```bash
./mvnw spring-boot:run
```
*Nota: Al iniciar por primera vez, Hibernate creará automáticamente la estructura de tablas en MySQL (`ddl-auto=update`).*

## 🗺️ Roadmap (Próximos Pasos)

El proyecto se encuentra en fase MVP. Las siguientes características están planificadas para futuras versiones:

- [ ] **Frontend Dashboard:** Interfaz gráfica interactiva con Thymeleaf o React para visualizar métricas y buscar CVEs.
- [ ] **Análisis con IA (Gemini):** Integración con Google Gemini para traducir descripciones técnicas y sugerir pasos de mitigación automáticos.
- [ ] **Cazador de Exploits:** Integración con la API de GitHub para buscar repositorios que contengan pruebas de concepto (PoC) para vulnerabilidades críticas.
- [ ] **Despliegue en la Nube:** Configuración de CI/CD para despliegue en un VPS.

## 🤝 Contribuciones
¡Las sugerencias y pull requests son bienvenidos! Si encuentras algún bug o tienes una idea para mejorar el sistema, siéntete libre de abrir un *Issue*.