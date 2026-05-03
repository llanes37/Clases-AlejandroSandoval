# 🗂️ Estructura del Curso DAO (por fases)

Este curso es independiente del de PSP. Se organiza en fases simples, cada una con su propio README y código mínimo ejecutable (sin Maven/Gradle), para poder compilar con `javac` fácilmente en clase.

```
FASE_DAO/
├── 00_GUIA_CURSO_DAO.md      # Guía completa del módulo (general)
├── README_DAO.md             # Resumen del curso
├── ejercicios_dao.md         # Prácticas guiadas
├── ESTRUCTURA_PROYECTO.md    # Este archivo
│
├── FASE1_DisenoInterfaces/
│   ├── README_FASE1.md
│   └── src/
│       ├── dao/interfaces/Mensaje.java
│       ├── dao/interfaces/MensajeDAO.java
│       └── demo/Fase1_Demo.java
│
├── FASE2_MemoryDAO/
│   ├── README_FASE2.md
│   └── src/
│       ├── dao/interfaces/Mensaje.java
│       ├── dao/interfaces/MensajeDAO.java
│       ├── dao/impl/MemoryMensajeDAO.java
│       └── demo/Fase2_Demo.java
│
├── FASE3_FileDAO/
│   ├── README_FASE3.md
│   └── src/
│       ├── dao/interfaces/Mensaje.java
│       ├── dao/interfaces/MensajeDAO.java
│       ├── dao/impl/FileMensajeDAO.java
│       ├── demo/Fase3_Demo.java
│       └── data/   # carpeta de datos (archivos .jsonl por sala)
│
├── FASE4_InyeccionServicios/
│   ├── README_FASE4.md
│   └── src/
│       ├── dao/interfaces/Mensaje.java
│       ├── dao/interfaces/MensajeDAO.java
│       ├── dao/impl/MemoryMensajeDAO.java
│       ├── app/ChatService.java
│       └── demo/Fase4_Demo.java
│
└── PROYECTO_DAO/
    ├── README_PROYECTO.md
    └── src/
        ├── dao/interfaces/Mensaje.java
        ├── dao/interfaces/MensajeDAO.java
        ├── dao/impl/MemoryMensajeDAO.java
        ├── dao/impl/FileMensajeDAO.java
        ├── app/MainProyectoDAO.java
        └── data/
```

Notas didácticas:
- Cada fase es autocontenida para facilitar la evaluación por partes.
- No se usan paquetes Java declarados para simplificar compilación con `javac`.
- En FileDAO se usa formato NDJSON (una línea JSON por mensaje) y UTF‑8.
- En servicios se inyecta `MensajeDAO` para demostrar inversión de dependencias.
