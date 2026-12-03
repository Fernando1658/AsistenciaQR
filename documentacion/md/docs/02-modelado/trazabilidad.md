# Matriz Maestra de Trazabilidad — AsistenciaQR

> **Archivo:** `docs/02-modelado/trazabilidad.md`  
> **Versión:** `0.1.0` (Semana 1 — Modelado)

| Bloque | RF | HU | CU | Reglas Negocio | Entidades / Colecciones | Caso de Prueba Planificado |
| :---: | :---: | :---: | :---: | :--- | :--- | :--- |
| **4.1** | `RF-01` | `HU-01` | `CU-01` | `RN-14`, `RN-15` | `users` | `CP-AUTH-01`, `CP-AUTH-02` |
| **4.1** | `RF-02` | `HU-02` | `CU-02` | `RN-14` | `Firebase Auth` | `CP-AUTH-03` |
| **4.1** | `RF-03` | `HU-03` | `CU-03` | `RN-14` | `Firebase Auth` | `CP-AUTH-04` |
| **4.1** | `RF-04` | `HU-04` | `CU-04` | `RN-01`, `RN-02` | `users` | `CP-SEC-01`, `CP-AUTH-05` |
| **4.1** | `RF-05` | `HU-05` | `CU-05` | `RN-01`, `RN-02`, `RN-03`, `RN-12` | `users`, `audit_logs` | `CP-USR-01`, `CP-SEC-02` |
| **4.2** | `RF-06` | `HU-06` | `CU-06` | `RN-01`, `RN-03` | `users` | `CP-INS-01` |
| **4.2** | `RF-07` | `HU-07` | `CU-07` | `RN-01`, `RN-03` | `users` | `CP-INS-02` |
| **4.2** | `RF-08` | `HU-08` | `CU-08` | `RN-01`, `RN-04` | `groups`, `sessions` | `CP-GRP-02`, `CP-SEC-03` |
| **4.3** | `RF-09` | `HU-09` | `CU-09` | `RN-01`, `RN-03` | `users` | `CP-APR-01` |
| **4.3** | `RF-10` | `HU-10` | `CU-10` | `RN-01`, `RN-03` | `users` | `CP-APR-02` |
| **4.3** | `RF-11` | `HU-11` | `CU-11` | `RN-01`, `RN-05` | `enrollments` | `CP-ENR-01`, `CP-ENR-02` |
| **4.4** | `RF-12` | `HU-12` | `CU-12` | `RN-01`, `RN-14` | `groups` | `CP-GRP-01` |
| **4.4** | `RF-13` | `HU-13` | `CU-13` | `RN-01`, `RN-04`, `RN-05` | `groups`, `enrollments`, `users` | `CP-GRP-03`, `CP-SEC-04` |
| **4.4** | `RF-14` | `HU-14` | `CU-14` | `RN-01`, `RN-06` | `groups`, `audit_logs` | `CP-GRP-04` |
| **4.5** | `RF-15` | `HU-15` | `CU-15` | `RN-04`, `RN-06`, `RN-07` | `sessions` | `CP-SES-01`, `CP-SEC-03` |
| **4.5** | `RF-16` | `HU-16` | `CU-16` | `RN-01`, `RN-04`, `RN-05` | `sessions` | `CP-SES-02` |
| **4.5** | `RF-17` | `HU-17` | `CU-17` | `RN-04`, `RN-07`, `RN-12` | `sessions`, `audit_logs` | `CP-SES-03` |
| **4.6** | `RF-18` | `HU-18` | `CU-18` | `RN-07`, `RN-08`, `RN-13` | `sessions` | `CP-QR-01`, `CP-QR-02` |
| **4.6** | `RF-19` | `HU-19` | `CU-19` | `RN-08`, `RN-09`, `RN-13` | `sessions` | `CP-QR-03` |
| **4.7** | `RF-20` | `HU-20` | `CU-20` | `RN-14` | Hardware cámara + ML Kit | `CP-SCAN-01`, `CP-SCAN-02` |
| **4.7** | `RF-21` | `HU-21` | `CU-21`, `CU-21b` | `RN-02`, `RN-05`, `RN-07`–`RN-10`, `RN-12`–`RN-14` | `sessions`, `enrollments`, `attendances` | `CP-ATT-01`..`CP-ATT-07` |
| **4.8** | `RF-22` | `HU-22` | `CU-22` | `RN-01` | `attendances` | `CP-REP-01`, `CP-SEC-05` |
| **4.8** | `RF-23` | `HU-23` | `CU-23` | `RN-01`, `RN-04` | `attendances`, `sessions` | `CP-REP-02` |
| **4.8** | `RF-24` | `HU-24` | `CU-24` | `RN-11` | `attendances`, `enrollments`, `sessions` | `CP-REP-03`, `CP-UNIT-04` |
| **4.8** | `RF-25` | `HU-25` | `CU-25` | `RN-01`, `RN-11` | `attendances`, `groups`, `sessions` | `CP-REP-04` |
| **4.9** | `RF-26` | `HU-26` | `CU-26` | `RN-01` | `groups`, `sessions`, `attendances` | `CP-ADM-01`, `CP-SEC-06` |
| **4.9** | `RF-27` | `HU-27` | `CU-27` | `RN-01` | `users`, `groups`, `sessions`, `attendances` | `CP-ADM-02` |
| **4.9** | `RF-28` | `HU-28` | `CU-28` | `RN-01`, `RN-12` | `audit_logs` | `CP-ADM-03` |
