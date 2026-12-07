# Matriz de Cobertura de Pruebas — AsistenciaQR

> **Archivo:** `docs/05-pruebas/matriz-pruebas.md`  
> **Versión:** `0.1.2` (Semana 1 — Cobertura Planificada Completa; ejecución pendiente Semanas 2–4)

---

## 1. Cobertura de Requisitos Funcionales (`RF-01` a `RF-28`)

| RF | Caso(s) de Prueba | Tipo | Nivel | Estado Actual |
| :---: | :--- | :--- | :--- | :---: |
| `RF-01` | `CP-AUTH-01`, `CP-AUTH-02` | Funcional / Validación | Unitaria + Integración | Planificado (Semanas 2–3) |
| `RF-02` | `CP-AUTH-03` | Funcional | Integración / UI | Planificado (Semana 3) |
| `RF-03` | `CP-AUTH-04` | Funcional / Seguridad | UI / Integración | Planificado (Semana 3) |
| `RF-04` | `CP-AUTH-05`, `CP-SEC-01`, `CP-SEC-02` | Funcional / Seguridad | Rules + Integración | Planificado (Semanas 2–3) |
| `RF-05` | `CP-USR-01`, `CP-USR-02`, `CP-SEC-02` | Funcional / Seguridad | Unitaria + Rules + UI | Planificado (Semanas 2–3) |
| `RF-06` | `CP-INS-01` | Funcional / Integridad | Unitaria + Rules | Planificado (Semanas 2–3) |
| `RF-07` | `CP-INS-02` | Funcional | Integración / UI | Planificado (Semana 3) |
| `RF-08` | `CP-GRP-02`, `CP-SEC-03` | Funcional / Seguridad | Rules + Integración | Planificado (Semanas 2–3) |
| `RF-09` | `CP-APR-01` | Funcional / Validación | Unitaria + Integración | Planificado (Semanas 2–3) |
| `RF-10` | `CP-APR-02` | Funcional / Seguridad | Rules + UI | Planificado (Semanas 2–3) |
| `RF-11` | `CP-ENR-01`, `CP-ENR-02` | Integridad / Negocio | Rules + Integración | Planificado (Semanas 2–3) |
| `RF-12` | `CP-GRP-01` | Funcional / Integridad | Unitaria + Rules | Planificado (Semanas 2–3) |
| `RF-13` | `CP-GRP-03`, `CP-SEC-04` | Funcional / Seguridad | Rules + Integración | Planificado (Semanas 2–3) |
| `RF-14` | `CP-GRP-04` | Funcional / Integridad | Rules + UI | Planificado (Semanas 2–3) |
| `RF-15` | `CP-SES-01`, `CP-SEC-03` | Funcional / Validación | Unitaria + Rules | Planificado (Semanas 2–3) |
| `RF-16` | `CP-SES-02` | Funcional | Integración / UI | Planificado (Semana 3) |
| `RF-17` | `CP-SES-03`, `CP-SES-04` | Funcional / Estados | Unitaria + Rules | Planificado (Semanas 2–3) |
| `RF-18` | `CP-QR-01`, `CP-QR-02` | Funcional / Accesibilidad | Unitaria + UI | Planificado (Semanas 3–4) |
| `RF-19` | `CP-QR-03` | Funcional / Seguridad | Integración + Rules | Planificado (Semanas 2–4) |
| `RF-20` | `CP-SCAN-01`, `CP-SCAN-02` | Usabilidad / Privacidad | UI / Dispositivo físico | Planificado (Semanas 3–4) |
| `RF-21` | `CP-ATT-01` .. `CP-ATT-07` | Integración / Negocio / Seguridad | Unitaria + Rules + UI | Planificado (Semanas 2–4) |
| `RF-22` | `CP-REP-01`, `CP-SEC-05` | Funcional / Privacidad | Rules + Integración | Planificado (Semanas 2–4) |
| `RF-23` | `CP-REP-02` | Funcional / Tiempo Real | Integración + UI | Planificado (Semanas 3–4) |
| `RF-24` | `CP-REP-03` | Funcional / Cálculo | Unitaria JVM (`Domain`) | Planificado (Semana 3) |
| `RF-25` | `CP-REP-04` | Funcional / Validación | Unitaria + UI | Planificado (Semanas 3–4) |
| `RF-26` | `CP-ADM-01`, `CP-SEC-06` | Funcional / Seguridad | Rules + Integración | Planificado (Semanas 2–4) |
| `RF-27` | `CP-ADM-02` | Funcional | Integración + UI | Planificado (Semanas 3–4) |
| `RF-28` | `CP-ADM-03`, `CP-SEC-06` | Funcional / Auditoría | Rules + Integración | Planificado (Semanas 2–4) |

---

## 2. Cobertura de Requisitos No Funcionales (`RNF-01` a `RNF-24`)

| RNF | Caso(s) / Verificación Asociada | Tipo | Estado Actual |
| :--- | :--- | :--- | :---: |
| `RNF-01`, `RNF-02`, `RNF-12`, `RNF-22` | `CP-PERF-01`, `CP-PERF-02`, `CP-PERF-03`, `CP-GRP-03` | Rendimiento / Escalabilidad | Planificado (Semana 4) |
| `RNF-03`–`RNF-05`, `RNF-18` | `CP-SEC-01`..`CP-SEC-06` + Auditoría Git/APK | Seguridad / Privacidad | Planificado (Semanas 2 y 4) |
| `RNF-06`, `RNF-07`, `RNF-15`, `RNF-16` | `CP-UI-01`, `CP-UI-02`, `CP-QR-01` | Usabilidad / Accesibilidad | Planificado (Semanas 3–4) |
| `RNF-08`, `RNF-23` | `CP-COMP-01`, `CP-COMP-02` | Compatibilidad | Planificado (Semanas 3–4) |
| `RNF-09`, `RNF-13`, `RNF-14`, `RNF-24` | `CP-ATT-02`, `CP-ATT-07`, `CP-UI-03` | Confiabilidad | Planificado (Semanas 2–4) |
| `RNF-10`, `RNF-11`, `RNF-19`–`RNF-21` | Suite JVM `Domain` (`>= 80%`) + revisión de dependencias | Mantenibilidad / Verificabilidad | Planificado (Semanas 3–4) |
| `RNF-17` | `CP-SCAN-01`, `CP-SCAN-02` | Privacidad Cámara | Planificado (Semanas 3–4) |
