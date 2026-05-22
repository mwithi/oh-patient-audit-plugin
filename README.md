# Example plugin: OH Patient Audit Plugin

Example Open Hospital plugin that writes audit log entries when patients are
registered or admitted, and contributes a UI banner to show that audit logging
is active.

The plugin is a reference implementation for:

- `EVENT_LISTENER`
- `LOG_FILE_WRITE`
- `UI_COMPONENT_OVERRIDE`
- field-level patient access
- frontend runtime contribution through the `header.banner` slot

## Plugin Descriptor

Main class:

```text
org.isf.plugin.audit.PatientAuditPlugin
```

Plugin ID:

```text
org.isf.plugin.example.patientaudit
```

Version:

```text
1.0.0
```

Minimum Open Hospital core version:

```text
1.15.0
```

The descriptor is declared in
`src/main/java/org/isf/plugin/audit/PatientAuditPlugin.java`.

## What It Does

When the plugin starts, it subscribes to these Open Hospital domain events:

- `OHDomainEvents.PatientCreated`
- `OHDomainEvents.PatientAdmitted`

For each event, it reads the patient data through the plugin context and writes
a line to:

```text
audit.log
```

inside the plugin sandbox log directory.

Example output:

```text
[2024-01-15 10:23:01] CREATED - Mario Rossi (code: 42)
[2024-01-15 10:45:17] ADMITTED - Mario Rossi (code: 42) -> Ward: MED
```

## Capabilities And Permissions

Declared capabilities:

- `EVENT_LISTENER`
- `LOG_FILE_WRITE`
- `UI_COMPONENT_OVERRIDE`

Declared coarse permissions:

- `READ_PATIENT`
- `WRITE_PATIENT`

Declared field permissions:

| Domain | Access | Fields | Purpose |
| --- | --- | --- | --- |
| `PATIENT` | `READ` | `FIRST_NAME`, `LAST_NAME`, `ALLERGIES` | Identify patient in audit log entry |

## UI Contribution

The plugin contributes a banner to:

```text
header.banner
```

Descriptor declaration:

```java
UiContribution.builder()
    .bundle("patientaudit/bundle.js", "patientaudit")
    .slot(new SlotContribution("header.banner", SlotMode.APPEND, "./Banner"))
    .build()
```

Webpack Module Federation exposes:

```text
./Banner
```

from:

```text
frontend/src/Banner.jsx
```

The banner displays:

```text
Patient audit logging is active — all patient registrations and admissions are being recorded.
```

## Project Structure

```text
.
├── pom.xml
├── src
│   ├── main
│   │   ├── java/org/isf/plugin/audit/PatientAuditPlugin.java
│   │   └── resources/META-INF/services/org.isf.plugin.spi.OHPlugin
│   └── test/java/org/isf/plugin/audit/PatientAuditPluginTest.java
└── frontend
    ├── package.json
    ├── webpack.config.js
    └── src/Banner.jsx
```

## Build

Build Java code and run tests:

```bash
mvn clean test
```

Build the frontend, generate the manifest, and package the plugin ZIP:

```bash
mvn clean package -Ppackage-plugin
```

The ZIP is generated under:

```text
target/oh-patient-audit-plugin-1.0.0.zip
```

Useful packaging options:

```bash
mvn clean package -Ppackage-plugin -Doh.plugin.skipFrontend=true
mvn clean package -Ppackage-plugin -Doh.plugin.skipNpmInstall=true
```

## Frontend Development

Install frontend dependencies:

```bash
cd frontend
npm install
```

Run the standalone frontend dev server:

```bash
npm start
```

The dev server runs on:

```text
http://localhost:3001
```

Build the production frontend bundle:

```bash
npm run build
```

The production bundle is emitted to:

```text
frontend/dist
```

## Tests

The test suite verifies:

- declared capabilities
- event subscriptions on plugin start
- audit log entries for patient creation
- audit log entries for admissions, including ward code
- multiple event handling
- timestamp format
- event unsubscription on plugin stop
- no log writes after stop

Run:

```bash
mvn test
```

## Notes

This plugin is intentionally simple. Its purpose is to demonstrate how a plugin
can listen to Open Hospital domain events, access patient data through the
plugin context, write to its sandbox log area, and expose a small frontend UI
contribution.
