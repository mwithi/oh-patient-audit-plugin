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

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;

import org.isf.plugin.event.OHDomainEvents;
import org.isf.plugin.model.PluginCapability;
import org.isf.plugin.model.ui.SlotContribution;
import org.isf.plugin.model.ui.SlotContribution.SlotMode;
import org.isf.plugin.model.ui.UiContribution;
import org.isf.plugin.test.stub.StubPluginContext;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * Unit tests for {@link PatientAuditPlugin}. No Spring, no DB, no filesystem — everything runs in memory.
 */
@DisplayName("PatientAuditPlugin")
class PatientAuditPluginTest {

	private StubPluginContext ctx;
	private PatientAuditPlugin plugin;

	@BeforeEach
	void setUp() throws Exception {
		ctx = StubPluginContext.builder()
			.capabilities(List.of(
				PluginCapability.EVENT_LISTENER,
				PluginCapability.LOG_FILE_WRITE,
				PluginCapability.UI_COMPONENT_OVERRIDE))
			.uiContribution(UiContribution.builder()
				.bundle("patientaudit/bundle.js", "patientaudit")
				.slot(new SlotContribution("top-banner", SlotMode.APPEND, "./ConnectivityBanner"))
				.build())
			.build();

		ctx.patientStore()
			.add(42).firstName("Mario").lastName("Rossi").done()
			.add(99).firstName("Anna").lastName("Verdi").done();

		plugin = new PatientAuditPlugin();
		plugin.onStart(ctx);
	}

	@Test
	@DisplayName("descriptor declares EVENT_LISTENER and LOG_FILE_WRITE capabilities")
	void descriptorDeclaresCapabilities() {
		assertThat(plugin.getDescriptor().getCapabilities())
			.contains(PluginCapability.EVENT_LISTENER,
				PluginCapability.LOG_FILE_WRITE, PluginCapability.UI_COMPONENT_OVERRIDE);
	}

	@Test
	@DisplayName("plugin subscribes to PatientCreated and PatientAdmitted on start")
	void pluginSubscribesToCorrectEvents() {
		assertThat(ctx.eventBus().subscribedTypes())
			.contains(OHDomainEvents.PatientCreated.class)
			.contains(OHDomainEvents.PatientAdmitted.class);
	}

	@Test
	@DisplayName("PatientCreated writes a CREATED entry to audit.log")
	void patientCreatedWritesLogEntry() {
		ctx.eventBus().publish(new OHDomainEvents.PatientCreated(42));

		String log = ctx.files().writtenTo(PatientAuditPlugin.LOG_FILE);
		assertThat(log)
			.contains("CREATED")
			.contains("Mario Rossi")
			.contains("code: 42")
			.doesNotContain("Ward:");
	}

	@Test
	@DisplayName("PatientAdmitted writes an ADMITTED entry with ward code")
	void patientAdmittedWritesLogEntryWithWard() {
		ctx.eventBus().publish(new OHDomainEvents.PatientAdmitted(1, 99, "MED"));

		String log = ctx.files().writtenTo(PatientAuditPlugin.LOG_FILE);
		assertThat(log)
			.contains("ADMITTED")
			.contains("Anna Verdi")
			.contains("code: 99")
			.contains("Ward: MED");
	}

	@Test
	@DisplayName("multiple events produce multiple log lines")
	void multipleEventsProduceMultipleLines() {
		ctx.eventBus().publish(new OHDomainEvents.PatientCreated(42));
		ctx.eventBus().publish(new OHDomainEvents.PatientAdmitted(1, 99, "MED"));

		String log = ctx.files().writtenTo(PatientAuditPlugin.LOG_FILE);
		assertThat(log)
			.contains("Mario Rossi")
			.contains("Anna Verdi");

		long lines = log.lines()
			.filter(l -> !l.isBlank())
			.count();
		assertThat(lines).isEqualTo(2);
	}

	@Test
	@DisplayName("each log line starts with a timestamp in [yyyy-MM-dd HH:mm:ss] format")
	void logLinesHaveTimestamp() {
		ctx.eventBus().publish(new OHDomainEvents.PatientCreated(42));

		String log = ctx.files().writtenTo(PatientAuditPlugin.LOG_FILE);
		assertThat(log).matches(
			"(?s).*\\[\\d{4}-\\d{2}-\\d{2} \\d{2}:\\d{2}:\\d{2}\\].*");
	}

	@Test
	@DisplayName("onStop deregisters all event subscriptions")
	void onStopDeregistersSubscriptions() throws Exception {
		plugin.onStop(ctx);

		assertThat(ctx.eventBus().subscribedTypes()).isEmpty();
	}

	@Test
	@DisplayName("events received after onStop do not write to the log")
	void eventsAfterStopDoNotWrite() throws Exception {
		plugin.onStop(ctx);

		ctx.eventBus().publish(new OHDomainEvents.PatientCreated(42));

		assertThat(ctx.files().writtenTo(PatientAuditPlugin.LOG_FILE)).isEmpty();
	}
}
