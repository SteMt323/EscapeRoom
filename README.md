# PracticaNavegacion

Aplicacion movil desarrollada en Kotlin con Jetpack Compose para practicar navegacion entre pantallas mediante un mini-juego tipo escape room digital con estetica inspirada en Tetris.

## Objetivo

El objetivo del proyecto es implementar un flujo de navegacion entre multiples pantallas usando Jetpack Compose Navigation, integrando componentes interactivos y manejo de estado. En lugar de una navegacion lineal basica, la aplicacion convierte el ejercicio en una experiencia ludica donde el usuario avanza por salas, puede tomar pistas opcionales y finalmente intenta resolver un codigo.

## Descripcion del Proyecto

La aplicacion representa un escape room digital dividido en tres pantallas principales:

- `Inicio`: entrada al escape room, donde el jugador encuentra una puerta sellada.
- `Detalle`: sala de pistas, donde se presenta informacion opcional para resolver el reto.
- `Perfil`: resumen final del jugador, donde se introduce el codigo y se actualiza el resultado de la partida.

El diseno visual utiliza una estetica tipo Tetris: fondo oscuro, bloques de colores, paneles geometricos, bordes marcados y tipografia con estilo arcade.

## Funcionamiento

1. En la pantalla de inicio, el jugador puede presionar el boton `Inspeccionar puerta` para revelar una pista opcional.
2. El jugador puede avanzar a la pantalla de informacion aunque no haya tomado la primera pista.
3. En la sala de pistas, el jugador puede activar una casilla para revelar la pista final.
4. La pista de la segunda pantalla tambien es opcional; el usuario puede avanzar al perfil sin verla.
5. En la pantalla de perfil, el jugador selecciona un codigo usando un `Slider`.
6. Al presionar `Probar codigo`, la aplicacion valida si el codigo es correcto.
7. Si el codigo es correcto, se registra una victoria.
8. Si el codigo es incorrecto, se registra un fallo.
9. Despues de obtener un resultado, se muestra la opcion de reiniciar el juego.

El codigo correcto del escape room es `7`.

## Pantallas

### Pantalla 1: Inicio

Titulo: `Puerta Sellada`

Funcion:

- Representa la entrada al escape room.
- Permite inspeccionar la puerta para revelar una pista.
- Permite avanzar aunque el jugador no tome la pista.

Componente interactivo:

- Boton para inspeccionar la puerta.
- Boton para avanzar a la siguiente pantalla.

### Pantalla 2: Detalle o Informacion

Titulo: `Sala de Pistas`

Funcion:

- Presenta informacion opcional para resolver el reto.
- Permite revelar una pista clave usando una casilla.
- Permite avanzar a la pantalla final aunque la pista no sea revelada.

Componente interactivo:

- `Checkbox` para revelar informacion oculta.
- Boton para avanzar al perfil.

### Pantalla 3: Perfil o Resumen

Titulo: `Perfil de Escape`

Funcion:

- Muestra el resumen del progreso del jugador.
- Indica cuantas pistas fueron tomadas.
- Muestra partidas, victorias, fallos y resultado actual.
- Permite introducir el codigo final y actualizar el perfil del juego.
- Permite reiniciar la partida despues de ganar o fallar.

Componente interactivo:

- `Slider` para seleccionar el codigo.
- Boton para probar el codigo.
- Boton para reiniciar el juego.

## Tecnologias Utilizadas

- Kotlin
- Android Studio
- Jetpack Compose
- Material 3
- Navigation Compose
- Estados con `rememberSaveable`

## Estructura Principal

El archivo principal de la aplicacion es:

```text
app/src/main/java/ni/edu/uam/practicanavegacion/MainActivity.kt
```

En este archivo se encuentran:

- El `NavHost` de la aplicacion.
- Las rutas de navegacion.
- Las tres pantallas principales.
- El manejo del estado del juego.
- Los componentes visuales reutilizables.

Los archivos de tema se encuentran en:

```text
app/src/main/java/ni/edu/uam/practicanavegacion/ui/theme/
```

## Como Ejecutar el Proyecto

1. Abrir Android Studio.
2. Seleccionar `Open` y elegir la carpeta del proyecto.
3. Esperar a que Gradle sincronice las dependencias.
4. Conectar un dispositivo Android o iniciar un emulador.
5. Presionar `Run`.

Tambien se puede verificar la compilacion desde la terminal con:

```powershell
.\gradlew.bat :app:compileDebugKotlin
```

## Flujo de Navegacion

```text
Inicio -> Detalle / Informacion -> Perfil / Resumen -> Reiniciar -> Inicio
```

La navegacion es continua, coherente y circular. Las pistas son ayudas opcionales, no requisitos obligatorios para avanzar.

## Caracteristicas Principales

- Tres pantallas claramente diferenciadas.
- Navegacion funcional con `NavController` y `NavHost`.
- Componentes interactivos en cada pantalla.
- Estado persistente durante recomposiciones.
- Resumen dinamico del progreso del jugador.
- Flujo circular con opcion de reinicio.
- Diseno visual inspirado en Tetris.
