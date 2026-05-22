import React from 'react';

/**
 * Componente banner contribuito dal plugin Patient Audit.
 * Viene iniettato nello slot "top-banner" di OH UI.
 */
export default function PatientAuditBanner() {
    return (
        <div style={{
            background: '#fff3cd',
            borderBottom: '1px solid #ffc107',
            padding: '8px 16px',
            fontSize: '13px',
            color: '#664d03',
            display: 'flex',
            alignItems: 'center',
            gap: '8px',
        }}>
            <span>🔍</span>
            <span>
                Patient audit logging is active — all patient registrations
                and admissions are being recorded.
            </span>
        </div>
    );
}
