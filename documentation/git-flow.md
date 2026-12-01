# Flujo de trabajo con Git (Git Flow)

[← Volver al README](../README.md)

El proyecto lo desarrollamos en equipo usando **Git Flow**, una forma de organizar las ramas para que cada uno pueda trabajar en una funcionalidad sin afectar al código estable.

---

## Ramas

| Rama | Contenido |
|---|---|
| `main` | Versiones estables y entregables. |
| `develop` | Rama de integración: aquí se juntan las funcionalidades terminadas. |
| `feature/*` | Una rama por práctica o funcionalidad. Sale de `develop` y vuelve a `develop` al terminar. |

Ramas `feature` del proyecto: `feature/validations` (validaciones y gestión de errores) y `feature/rest` (migración a REST).

```mermaid
gitGraph
    commit id: "Inicialización"
    branch develop
    checkout develop
    commit id: "Crear Pokémon"
    commit id: "Listar"
    commit id: "PUT y DELETE"
    commit id: "Repositorios"
    commit id: "MapStruct"
    checkout main
    merge develop id: "Versión estable"
    checkout develop
    branch feature/validations
    commit id: "Validaciones"
    commit id: "Gestión de errores"
    checkout develop
    merge feature/validations
    commit id: "Documentación"
    branch feature/rest
    commit id: "Migración a REST"
```

> ✏️ El diagrama resume la historia real del repositorio. Si se hacen nuevos *merges* (por ejemplo `feature/rest` → `develop` → `main`), actualizarlo.

## Ciclo de trabajo de una práctica

```bash
# 1. Partir de develop actualizado
git checkout develop
git pull

# 2. Crear la rama de la funcionalidad
git checkout -b feature/nombre-funcionalidad

# 3. Trabajar y hacer commits descriptivos
git add .
git commit -m "Implementada validacion del nombre del pokemon"

# 4. Subir la rama
git push -u origin feature/nombre-funcionalidad

# 5. Al terminar: integrar en develop (merge o pull request)
git checkout develop
git pull
git merge feature/nombre-funcionalidad
git push
```

Cuando `develop` está estable, se integra en `main`:

```bash
git checkout main
git merge develop
git push
```

## Buenas prácticas que hemos seguido

- **Una rama por funcionalidad**, para no mezclar cambios de distintas prácticas.
- **Commits pequeños y descriptivos** (por ejemplo, "Implementado delete", "PokemonMapper --> Mapstruct").
- **La documentación se actualiza junto al código**, en la carpeta `documentation/`.
- **Separación por capas y por clases**, que reduce los conflictos al trabajar varios a la vez.

## Línea temporal del proyecto

| Fecha | Hito |
|---|---|
| 08/10/2026 | Inicialización del proyecto y modelo `Pokemon`. |
| 09/10/2026 | Crear Pokémon (controlador, servicio, caso de uso, *mapper* y DTO). Implantación de Git Flow. |
| 15/10/2026 | Listado de tres Pokémon estáticos. |
| 23–25/10/2026 | Eliminar (DELETE) y modificar (PUT). Formulario HTML de eliminación. |
| 28–30/10/2026 | Repositorios (`CRUDRepository`, `PokemonRepository`, implementación *mock*) y excepciones. |
| 02/11/2026 | Migración del *mapper* a MapStruct. |
| 06–10/11/2026 | Validaciones y gestión de errores. |
| 12–14/11/2026 | Revisión de la documentación. |
| 01/12/2026 | Migración a API REST. |
