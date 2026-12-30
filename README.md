# Pueblo y Páramo (`puebloyparamo`)

Mod para Minecraft **26.3** (Fabric Loader + Fabric API, Java **25**) de arquitectura colonial y de pueblo colombiana.

## Contenido principal

### 1. Arquitectura colonial y de pueblo
Son 56 bloques. Todos tienen receta.

- **Tejas**: `teja_barro` y `teja_envejecida`, con escalera y losa.
- **Paredes tradicionales**: `bahareque`, `bahareque_encalado` y `tapia_pisada`, con escalera y losa. La tapia tiene también muro.
- **Zócalos**: azul (`zocalo_colonial`), `zocalo_rojo`, `zocalo_verde` y `zocalo_amarillo`.
- **Guadua**: `guadua` en haces, `esterilla_guadua` con escalera y losa, y `cerca_guadua`.
- **Calles y plazas**: `adoquin_colonial`, `adoquin_colonial_stairs`, `adoquin_colonial_slab` y `adoquin_colonial_wall`.
- **Balcones**: `balcon_azul`, `balcon_rojo`, `balcon_amarillo`, `balcon_verde` y `balcon_blanco`.
- **Puertas**: `puerta_tallada`, y pintadas `puerta_azul`, `puerta_verde` y `puerta_roja`.
- **Ventanas con reja**: `ventana_madera`, `ventana_azul`, `ventana_verde` y `ventana_roja`. Con clic derecho se abren y cierran las contraventanas, también las de la misma columna. La reja nunca deja pasar.
- **Cortinas metálicas**: `cortina_metalica`, y pintadas `cortina_metalica_azul`, `cortina_metalica_verde` y `cortina_metalica_roja`. Para locales y garajes: clic derecho o redstone enrolla de una vez todas las unidas en el mismo plano, hasta 64. Abiertas dejan pasar vehículos.
- **Macetas de balcón**: `maceta_geranios`, `maceta_novios` y `maceta_margaritas`. Van pegadas a la pared o a la baranda.
- **Letreros de tienda**: `letrero_tienda`, `letrero_taller`, `letrero_fonda`, `letrero_panaderia`, `letrero_sombreros` y `letrero_musica`. Salen de la pared y se ven por los dos lados.
- **Luz**: `farol_colonial`.

La puerta tallada, la ventana de madera y la cortina metálica se pintan con un tinte. La tapia y las tejas envejecidas también se cortan en el cortapiedras.

Las texturas, modelos y datos de los bloques nuevos salen de `python3 tools/build_blocks.py`.

## El resto del pueblo

Desde la 2.0.0 este mod es solo arquitectura. Lo demás vive en mods independientes y opcionales:

| Contenido | Mod |
|---|---|
| Sillas Rimax y hamaca | `homestead` |
| Olla de barro, aguapanela y sopas | `gastronomia` 1.1.0+ |
| Picó y discos | `musicacriolla` |

Los mundos con esos bloques e ítems los conservan si se instala el mod correspondiente. **Sin él se pierden al cargar el mundo**: haz una copia antes de actualizar.

## Compilación y pruebas
```bash
./gradlew test
./gradlew build
```
