# MotionCraft

Mod de cliente para Minecraft Java (Fabric) que añade animaciones contextuales al jugador: movimiento, combate, herramientas, emotes y reacciones al entorno.

## Requisitos

- Minecraft 26.3
- Fabric Loader 0.20.1 o superior
- Fabric API
- Java 25

## Instalación

1. Instala Fabric Loader para Minecraft 26.3.
2. Coloca `motioncraft-1.3.0+26.3.jar` y Fabric API en la carpeta `mods` de tu instalación.
3. Inicia el juego con el perfil de Fabric.

El mod funciona en el cliente. Si el servidor también lo tiene instalado, los emotes se comparten con los jugadores cercanos; en un servidor vanilla se reproducen solo en local.

## Controles

| Tecla | Acción |
| --- | --- |
| `M` | Abrir la configuración |
| `G` | Abrir la rueda de emotes |
| `F9` | Mostrar u ocultar el HUD de depuración |

Las teclas se pueden cambiar en Opciones → Controles.

## Configuración

Los ajustes se guardan en `config/motioncraft.json` y se pueden editar desde el juego con `M`. La configuración del servidor, si se usa, está en `config/motioncraft-server.json`.

## Compilar

```bash
./gradlew build
```

El jar se genera en `build/libs/`.

## Licencia

MIT. Consulta `LICENSE`.
