# FBCV

App Android (Kotlin, Jetpack Compose) que simula la de la Federación de Baloncesto de la Comunidad Valenciana, con un servidor propio (Spring Boot) y base de datos MongoDB.

- `app/`: la aplicación Android.
- `server/`: la API y los datos de ejemplo (`src/main/resources/datos`).

## Qué se puede hacer en cada pantalla

| Pantalla | Qué permite |
|---|---|
| Splash | Se muestra al abrir y lleva al inicio o al login. |
| Login / registro | Crear una cuenta o entrar. La sesión queda guardada. |
| Inicio | Acceder a Clubs, Competiciones, Partidos en directo y, con **+**, a la ficha. |
| Clubes | Buscar un club por nombre. |
| Club · Detalle | Contacto, equipo, equipación y grupo (al pulsarlo, su clasificación). |
| Club · Estadística | Balance, puntos, tiros del equipo y datos de cada jugador. |
| Club · Calendario | Partidos por mes; al pulsar uno, su detalle. |
| Competiciones | Elegir tipo, competición, categoría, fase y grupo, y ver la clasificación. |
| Partidos en directo | Partidos en juego, con buscador. Se actualiza cada 10 segundos. |
| Partido | Marcador, tiros de cada equipo y puntos y minutos de cada jugador. |
| Ficha (perfil) | Rellenar y editar la ficha federativa. Se guarda en un fichero del móvil. |
| Favoritos y Avisos | Pendientes. |
| Menú | Cerrar sesión. |

## Usuarios de ejemplo

| Nombre | Email | Contraseña |
|---|---|---|
| Ana | `ana@ejemplo.com` | `secreto1` |
| Luis | `luis@ejemplo.com` | `secreto2` |

- El servidor los crea al arrancar si no existen (están en `server/src/main/resources/datos/Usuarios.json`). Nunca cambia una cuenta que ya exista.
- También puedes registrar cuentas nuevas desde la app: nombre, un email válido y una contraseña de al menos 6 caracteres.
- Las contraseñas se guardan cifradas (BCrypt) en la colección `usuarios`.
- La sesión queda guardada en el móvil hasta pulsar **Menú → Cerrar sesión**.
- En modo demo las cuentas registradas se pierden al parar el servidor; las de ejemplo se vuelven a crear.
- La ficha federativa es de cada email y de cada móvil: no se guarda en el servidor.
- Son cuentas de prueba con la contraseña publicada: no las uses para datos reales.

### Datos para probar

- **Clubs:** CB Turia Valencia, CB Albufera, CB Marina Alta y CB Horta Nord.
- **Competiciones:** FBCV → Junior Masculino Nivel Autonómico (grupo A); IR → Cadete Femenino (grupo B); Lliga Valenciana → Senior Masculino.
- **En directo:** Turia – Horta Nord y Albufera – Marina Alta.

## Instalar en un PC nuevo (Linux)

### 1. Programas necesarios

- Git y JDK 17 (en Ubuntu o Debian: `sudo apt install git openjdk-17-jdk`).
- [Android Studio](https://developer.android.com/studio), con un emulador creado desde *Device Manager*.
- [Docker](https://docs.docker.com/engine/install/), para MongoDB (o un MongoDB instalado aparte).

### 2. Clonar

```bash
git clone https://github.com/HectorJarque/PMyDM_Proyecto.git
cd PMyDM_Proyecto
chmod +x gradlew server/gradlew
```

### 3. Base de datos

La primera vez:

```bash
docker run -d --name fbcv-mongo -p 127.0.0.1:27017:27017 -v fbcv-data:/data/db mongo:8
```

Las siguientes: `docker start fbcv-mongo`.

### 4. Servidor

```bash
cd server
./gradlew bootRun
```

Si una colección está vacía, el servidor la rellena con los datos de ejemplo. Para comprobar que va: <http://localhost:8080/api/salud>.

- **Sin MongoDB:** `./gradlew bootRun --args='--spring.profiles.active=demo'` (las cuentas se pierden al parar el servidor).
- **MongoDB en otra máquina o en Atlas:** define la variable `MONGODB_URI` antes de arrancar.

### 5. App

Abre la carpeta del proyecto en Android Studio, espera a que sincronice y pulsa **Run**. En el emulador no hay que configurar nada; si pide permiso para acceder a dispositivos cercanos, acéptalo (es el acceso al servidor de tu PC).

**Móvil real** (en la misma red que el PC):

```bash
./gradlew installDebug -PfbcvApiUrl=http://IP_DEL_PC:8080/
```

Si no conecta, revisa que el cortafuegos permita el puerto 8080.

## Limitaciones conocidas

- **Favoritos** no está hecho porque el enunciado no lo pide expresamente. Lo mismo ocurre con **Avisos**.
- **Los datos en directo no cambian solos:** de momento no sabía cómo hacerlo, así que hay que cambiarlos en la base de datos. La app se actualiza sola a los 10 segundos. Por ejemplo, en Compass: base `fbcv`, colección `partidos`, documento `partido-7`, campo `puntosLocal`.
- **Si algo falla con la base de datos,** hay una copia local de los datos en `server/src/main/resources/datos`. Arrancando el servidor en modo demo se usa esa copia:
  `./gradlew bootRun --args='--spring.profiles.active=demo'`

## Tests

```bash
./gradlew testDebugUnitTest        # app
cd server && ./gradlew test        # servidor
```
