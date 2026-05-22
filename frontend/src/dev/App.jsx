import React from 'react';
import Banner from '../Banner.jsx';

/**
 * Wrapper di sviluppo standalone — simula l'ambiente OH UI
 * con lo slot top-banner visibile.
 *
 * Non viene incluso nel bundle di produzione (entry point diverso).
 */
export default function DevApp() {
    return (
        <div style={{ minHeight: '100vh', background: '#f0f2f5' }}>

            {/* Intestazione che simula la barra superiore di OH */}
            <div style={{
                background: '#1a3a5c',
                color: 'white',
                padding: '10px 16px',
                fontSize: '14px',
                display: 'flex',
                alignItems: 'center',
                gap: '8px',
            }}>
                <span style={{ fontWeight: 600 }}>Open Hospital</span>
                <span style={{ opacity: 0.5 }}>›</span>
                <span style={{ opacity: 0.8 }}>Pazienti</span>
            </div>

            {/* Label che indica dove si inserisce il banner */}
            <div style={{
                background: '#fffbe6',
                borderBottom: '1px dashed #faad14',
                padding: '2px 16px',
                fontSize: '11px',
                color: '#ad6800',
                fontFamily: 'monospace',
            }}>
                ↓ slot: <strong>top-banner</strong> (simulato — SlotMode.APPEND)
            </div>

            {/* Il componente del plugin */}
            <Banner />

            {/* Label fine slot */}
            <div style={{
                background: '#fffbe6',
                borderTop: '1px dashed #faad14',
                padding: '2px 16px',
                fontSize: '11px',
                color: '#ad6800',
                fontFamily: 'monospace',
            }}>
                ↑ fine slot: <strong>top-banner</strong>
            </div>

            {/* Resto della pagina simulata */}
            <div style={{ padding: '24px' }}>
                <div style={{
                    background: 'white',
                    borderRadius: '8px',
                    padding: '24px',
                    boxShadow: '0 1px 3px rgba(0,0,0,0.1)',
                    color: '#666',
                    fontSize: '14px',
                }}>
                    Contenuto pagina OH (simulato)
                </div>
            </div>
        </div>
    );
}
