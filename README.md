# Pueblo y Páramo (`puebloyparamo`)

Mod para Minecraft **26.3** (Fabric Loader + Fabric API, Java **25**) de arquitectura colonial y de pueblo colombiana.

## Contenido principal

### 1. Arquitectura colonial y de pueblo
- **Tejas de barro**: `teja_barro`, `teja_barro_stairs`, `teja_barro_slab`.
- **Paredes tradicionales**: `bahareque`, `bahareque_encalado` y `zocalo_colonial`.
- **Calles y plazas**: `adoquin_colonial`, `adoquin_colonial_stairs`, `adoquin_colonial_slab` y `adoquin_colonial_wall`.
- **Fachada y luz**: Balcones coloniales (`balcon_azul`, `balcon_rojo`, `balcon_amarillo`), **Puerta tallada colonial (`puerta_tallada`)** y **Farol colonial (`farol_colonial`)**.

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
