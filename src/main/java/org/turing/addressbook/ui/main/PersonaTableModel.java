package org.turing.addressbook.ui.main;

import lombok.NonNull;
import org.turing.addressbook.model.persona.Persona;
import org.turing.addressbook.service.persona.IPersonaService;

import javax.swing.SwingUtilities;
import javax.swing.table.AbstractTableModel;

/**
 * Collega la {@code JTable} alla lista del service (Adapter): una riga per persona, solo le
 * colonne Nome, Cognome e Telefono. Non copia i dati: li legge dal service a ogni richiesta e
 * si aggiorna da solo quando il service avvisa di un cambiamento (Observer).
 */
public final class PersonaTableModel extends AbstractTableModel {

    private static final String[] COLUMNS = {"Nome", "Cognome", "Telefono"};

    private final transient IPersonaService service;

    public PersonaTableModel(@NonNull IPersonaService service) {
        this.service = service;
        service.addChangeListener(this::refresh);
    }

    @Override
    public int getRowCount() {
        return service.size();
    }

    @Override
    public int getColumnCount() {
        return COLUMNS.length;
    }

    @Override
    public String getColumnName(int column) {
        return COLUMNS[column];
    }

    @Override
    public Class<?> getColumnClass(int column) {
        return String.class;
    }

    @Override
    public Object getValueAt(int row, int column) {
        Persona p = service.get(row);
        return switch (column) {
            case 0 -> p.getNome();
            case 1 -> p.getCognome();
            case 2 -> p.getTelefono();
            default -> throw new IllegalArgumentException("Colonna inesistente: " + column);
        };
    }

    /** Swing va aggiornato solo dall'EDT: se l'avviso arriva da un altro thread lo si accoda. */
    private void refresh() {
        if (SwingUtilities.isEventDispatchThread()) {
            fireTableDataChanged();
        } else {
            SwingUtilities.invokeLater(this::fireTableDataChanged);
        }
    }
}
