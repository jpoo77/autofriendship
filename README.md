# AutoFriendship (Cobbleverse / Cobblemon 1.7.3 · Minecraft 1.21.1 · Fabric)

Cada cierto tiempo sube la amistad (friendship) de tus Pokémon, sin pasear ni combatir.
Cobblemon aplica sus reglas normales: máximo 255 y bonus de la Campana Alivio si la llevan.
Combinado con AutoLevel, las evoluciones por amistad (160+ y subir de nivel) pasan solas.

## Config (`config/autofriendship.json`, se crea al primer arranque)
- `intervalSeconds`: cada cuántos segundos (60 por defecto).
- `friendshipPerInterval`: puntos de amistad por Pokémon en cada intervalo (5 por defecto).
- `maxFriendship`: tope; los que ya lo alcanzaron se saltean (255).
- `applyToParty` (true) / `applyToPC` (false): a quién aplicar.
- `enabled`: interruptor global. `disabledPlayers`: jugadores que lo apagaron para sí.

## Comandos
- `/autofriendship [status]` · `/autofriendship on` · `/autofriendship off` (cada jugador, para sí mismo)
- `/autofriendship server on|off` y `/autofriendship reload` (solo ops / permiso 2)
- Para ver la amistad de un Pokémon del equipo: `/friendship <slot>` (comando de Cobblemon, requiere permisos)

## Compilar
Subí todo a un repositorio de GitHub (la carpeta `.github` incluida) y bajá el jar desde Actions → Artifacts.
O en tu PC con JDK 21 y Gradle 8.10+: `gradle build` → `build/libs/autofriendship-1.0.0.jar`.
