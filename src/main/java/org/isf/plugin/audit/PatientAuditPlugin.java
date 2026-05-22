/*
 * Open Hospital (www.open-hospital.org)
 * Copyright © 2006-2026 Informatici Senza Frontiere (info@informaticisenzafrontiere.org)
 *
 * Open Hospital is a free and open source software for healthcare data management.
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * https://www.gnu.org/licenses/gpl-3.0-standalone.html
 */
package org.isf.plugin.audit;

import java.io.IOException;
import java.io.Writer;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

import org.isf.plugin.event.OHDomainEvents;
import org.isf.plugin.model.FieldPermission;
import org.isf.plugin.model.PluginCapability;
import org.isf.plugin.model.PluginDescriptor;
import org.isf.plugin.model.PluginPermission;
import org.isf.plugin.model.field.PatientField;
import org.isf.plugin.model.ui.SlotContribution;
import org.isf.plugin.model.ui.SlotContribution.SlotMode;
import org.isf.plugin.model.ui.UiContribution;
import org.isf.plugin.registry.PluginContext;
import org.isf.plugin.spi.OHPlugin;
import org.isf.plugin.spi.OHPluginLifecycleException;

/**
 * Writes a log entry to the plugin's designated log directory whenever a patient is registered or admitted.
 *
 * <p>
 * Log file: {@code audit.log} inside the plugin's sandbox directory (configured in {@code settings.properties} via {@code plugin.log.dir}).
 *
 * <p>
 * Format:
 * 
 * <pre>
 * [2024-01-15 10:23:01] CREATED   - Mario Rossi (code: 42)
 * [2024-01-15 10:45:17] ADMITTED  - Mario Rossi (code: 42) -> Ward: MED
 * </pre>
 */
public class PatientAuditPlugin implements OHPlugin {

	static final String LOG_FILE = "audit.log";

	private static final DateTimeFormatter TIMESTAMP = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

	private static final PluginDescriptor DESCRIPTOR = PluginDescriptor.builder()
		.pluginId("org.isf.plugin.example.patientaudit")
		.version("1.0.0")
		.name("Patient Audit Log")
		.description("Writes a log entry when a patient is registered or admitted.")
		.vendor("Informatici Senza Frontiere")
		.entryPoint("org.isf.plugin.audit.PatientAuditPlugin")
		.minCoreVersion("1.15.0")
		.capabilities(List.of(
			PluginCapability.EVENT_LISTENER,
			PluginCapability.LOG_FILE_WRITE,
			PluginCapability.UI_COMPONENT_OVERRIDE))
		.permissions(List.of(
			PluginPermission.READ_PATIENT,
			PluginPermission.WRITE_PATIENT))
		.fieldPermissions(List.of(
			FieldPermission.read(
				PatientField.FIRST_NAME,
				PatientField.LAST_NAME,
				PatientField.ALLERGIES)
				.purpose("Identify patient in audit log entry")))
		.uiContribution(UiContribution.builder()
			.bundle("patientaudit/bundle.js", "patientaudit")
			.slot(new SlotContribution("header.banner", SlotMode.APPEND, "./Banner"))
			.build())
		.build();

	private PluginContext ctx;

	@Override
	public PluginDescriptor getDescriptor() {
		return DESCRIPTOR;
	}

	@Override
	public void onStart(PluginContext ctx) throws OHPluginLifecycleException {
		this.ctx = ctx;

		ctx.eventBus().subscribe(
			OHDomainEvents.PatientCreated.class,
			event -> handlePatientCreated(event.getPatientCode()));

		ctx.eventBus().subscribe(
			OHDomainEvents.PatientAdmitted.class,
			this::handlePatientAdmitted);

		ctx.logger().info("Patient Audit Plugin started — logging to {}",
			ctx.files().logDirectory());
	}

	@Override
	public void onStop(PluginContext ctx) {
		ctx.eventBus().unsubscribeAll();
		this.ctx = null;
	}

	// -------------------------------------------------------------------------

	private void handlePatientCreated(int patientCode) {
		try {
			ctx.data().withPatient(patientCode, view -> {
				String line = formatLine("CREATED ",
					view.getFirstName(), view.getLastName(), patientCode, null);
				writeLine(line);
			});
		} catch (Exception e) {
			ctx.logger().error("Failed to log PatientCreated for code {}", patientCode, e);
		}
	}

	private void handlePatientAdmitted(OHDomainEvents.PatientAdmitted event) {
		try {
			ctx.data().withPatient(event.getPatientCode(), view -> {
				String line = formatLine("ADMITTED ",
					view.getFirstName(), view.getLastName(),
					event.getPatientCode(), event.getWardCode());
				writeLine(line);
			});
		} catch (Exception e) {
			ctx.logger().error("Failed to log PatientAdmitted for code {}",
				event.getPatientCode(), e);
		}
	}

	private String formatLine(String event, String firstName, String lastName,
		int patientCode, String wardCode) {
		String timestamp = LocalDateTime.now().format(TIMESTAMP);
		String name = firstName + " " + lastName;
		String ward = wardCode != null ? " -> Ward: " + wardCode : "";
		return "[" + timestamp + "] " + event + "- " + name +
			" (code: " + patientCode + ")" + ward + System.lineSeparator();
	}

	private void writeLine(String line) {
		try (Writer w = ctx.files().openLogWriter(LOG_FILE, true)) {
			w.write(line);
		} catch (IOException e) {
			ctx.logger().error("Failed to write to {}: {}", LOG_FILE, e.getMessage());
		}
	}
}
