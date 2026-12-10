# SooFye para Android

Esta rama (`soofye-android`) es una versión modificada de Orchard Mobile, de SFG545 y los
colaboradores de Orchard (https://github.com/SFG5453/Orchard). Se distribuye bajo la
GNU AGPL-3.0-or-later (ver `../LICENSE`); el motor de mezcla adaptativa sigue bajo la
PolyForm Shield License 1.0.0 (ver `../../LICENSE-POLYFORM-SHIELD`) y la excepción de
`../../LICENSE-EXCEPTION.md`.

Código fuente exacto: https://github.com/ZeusNoirzzzz/Orchard/tree/soofye-android

Cambios respecto de Orchard (diciembre de 2026):

- Nombre visible "SooFye", identificador `dev.soofye.mobile` e iconos (lanzador, adaptativo,
  monocromo, notificación, widget) hechos con el logo de SooFye.
- Sin buscar actualizaciones de Orchard (`UPDATER_ENABLED` apagado en todas las variantes).
- Sin oferta de los complementos NPU de Snapdragon (van firmados con la llave de Orchard).
- Sin enlaces a la comunidad de Orchard ni envío de reportes de errores a Orchard (tampoco se
  vincula GitHub ni se consultan reportes en la cuenta).
- "Acerca de" muestra la licencia, el crédito a Orchard y el enlace a este código fuente.
- Solo YouTube Music: la fuente queda fija en YouTube Music y se ocultan el selector de
  servicio, la conexión con Apple Music y sus opciones (el código de Apple Music sigue ahí).
- Tema de cristal líquido: fondo negro cálido, cristal de blanco transparente con bordes
  brillantes y esquinas más redondas; los colores de acento quedan solo para estados.
- Fondo de cintas de seda negra con burbujas de cristal: se apartan del dedo, la más cercana
  late con un toque y vuelven a su sitio con un rebote; solo se mueven cuando un toque las
  alcanza y quietas si Android tiene las animaciones apagadas. La portada deformada detrás
  de Inicio, Ajustes y Biblioteca solo aparece con "Fondo animado".
- Al tocar una canción en la lista de descargas, las descargas que siguen quedan en la cola,
  así que la música continúa sin red y sin la pantalla abierta. Sin conexión (o con una red
  que no responde) la reproducción automática sigue con otras descargas y la cola pasa a la
  siguiente canción guardada en el teléfono. La lista de descargas tiene "Reproducir" y "Aleatorio".
- Cada descarga guarda su portada, así que el estéreo del auto, el reloj y la pantalla de
  bloqueo la muestran también sin conexión; las descargas anteriores la reciben cuando hay red.
- Más cristal: hojas, diálogos y menús con un vidrio esmerilado cálido y borde claro; buscador,
  filtros, selectores y tarjetas de Biblioteca, Búsqueda, Ajustes, Bienvenida e inicios de
  sesión pasan a paneles de cristal.
- Reproductor: anterior, reproducir, siguiente, la barra de letra, portada y cola y el botón de
  modos son de cristal; la pantalla del video usa el fondo del reproductor, con la barra
  superior y la tarjeta "a continuación" en cristal.
- Inicio muestra "Canciones más escuchadas" y "Géneros y estados de ánimo" de YouTube Music justo
  debajo de "Tu descubrimiento diario", antes de las demás secciones; el proveedor de YouTube ahora
  lee los botones de géneros y estados de ánimo.
- Icono del lanzador de cristal (con capa monocroma para iconos temáticos); en Ajustes >
  Apariencia > Colores > "Icono de SooFye" se puede volver al de vinilo. Al instalar esta versión
  encima de la anterior, el lanzador puede quitar el icono de SooFye de la pantalla de inicio: se
  vuelve a poner desde la lista completa del lanzador.
- Idioma: SooFye abre en español aunque el teléfono esté en otro idioma; en Ajustes > General > "Idioma"
  se elige "Español" o "English" y la pantalla se rehace en el idioma nuevo. Casi todos los textos de
  las pantallas, los avisos, las notificaciones y las descripciones para lectores de pantalla salen de
  `res/values/strings.xml` (inglés) y `res/values-es/strings.xml` (español); solo quedan en inglés
  pantallas que SooFye no muestra (Apple Music, actualizaciones). Las canciones del teléfono sin
  artista en sus etiquetas lo dejan vacío en vez de guardar "Artista desconocido".
- El APK de prueba se compila con el workflow "Android Canary Build" (variante `canary`,
  identificador `dev.soofye.mobile.canary`, nombre "SooFye") y la llave propia de SooFye.
