# KiaPlayBtCheck

App de un solo botón para saber si tu tablet puede recibir audio por Bluetooth
(perfil A2DP "sink", el mismo que usan los parlantes y radios de carro). Solo
usa Bluetooth estándar de Android — nada de Apple, AirPlay ni CarPlay.

## Cómo compilarlo
Repo nuevo y vacío en GitHub → sube todo el contenido de esta carpeta (el
workflow de Actions compila solo en cada push, igual que en KiaPlay) → pestaña
Actions → descarga el artifact `KiaPlayBtCheck-apk`.

## Cómo usarlo
1. Instala el APK en la tablet.
2. Enciende Bluetooth.
3. Abre la app y toca el botón.
4. Lee el resultado en pantalla:
   - **SOPORTADO**: la tablet puede ser "parlante Bluetooth" para tu iPhone.
     Avísame y lo integro a KiaPlay.
   - **NO SOPORTADO**: este hardware no trae esa pieza; tocaría buscar otra vía.
