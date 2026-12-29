# Pueblo y Páramo (`puebloyparamo`)

Mod para Minecraft **26.3** (Fabric Loader + Fabric API, Java **25**) dedicado a la arquitectura colonial/de pueblo y el mobiliario típico colombiano.

## Contenido principal

### 1. Arquitectura colonial y de pueblo
- **Tejas de barro**: `teja_barro`, `teja_barro_stairs`, `teja_barro_slab`.
- **Paredes tradicionales**: `bahareque`, `bahareque_encalado` y `zocalo_colonial`.
- **Calles y plazas**: `adoquin_colonial`, `adoquin_colonial_stairs`, `adoquin_colonial_slab` y `adoquin_colonial_wall`.
- **Fachada y luz**: Balcones coloniales (`balcon_azul`, `balcon_rojo`, `balcon_amarillo`), **Puerta tallada colonial (`puerta_tallada`)** y **Farol colonial (`farol_colonial`)**.

### 2. Mobiliario típico y música
- **Sillas Rimax (`silla_rimax_blanca`, `silla_rimax_roja`, `silla_rimax_azul`)**: Sentables con clic derecho e indestructibles frente a explosiones (configurable en `config/puebloyparamo.json`).
- **Hamaca tejida (`hamaca`)**: Permite mecerse de día (o agachado) y dormir hasta el amanecer de noche o en tormenta **sin modificar el punto de reaparición** del jugador.
- **Olla de barro (`olla_barro`)**: Estación funcional con interfaz propia (4 ingredientes + salida) que cocina al colocarse sobre fogata, fuego, magma o estufa encendida:
  - **Aguapanela caliente**, **Caldo de costilla**, **Ajiaco santafereño** y **Sancocho trifásico** (usando balde de agua o frasco de agua vanilla).
  - Compatibilidad blanda opcional con `gastronomia` y `mitosyfauna`.
- **Picó costeño (`pico`) y discos musicales**: Reproduce a largo alcance (48 bloques por defecto) cuatro discos con audio Ogg Vorbis incluido (**Cumbia**, **Vallenato**, **Salsa** y **Rap local**) además de funcionar con discos vanilla y tocadiscos.

## Compilación y pruebas
```bash
./gradlew test
./gradlew build
```
