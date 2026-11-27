package org.turing.addressbook.ui;

import lombok.NonNull;
import org.turing.addressbook.model.Persona;
import org.turing.addressbook.service.IPersonaService;

import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.ListSelectionModel;
import javax.swing.SwingUtilities;
import javax.swing.WindowConstants;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Point;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.Optional;

/**
 * Finestra principale: la tabella delle persone (Nome, Cognome, Telefono) al centro e i
 * bottoni Nuovo / Modifica / Elimina in basso; il doppio click su una riga equivale a
 * selezionarla e premere Modifica. È una "vista umile": bottoni e doppio click delegano a
 * {@link MainPresenter}, qui ci sono solo componenti Swing e dialoghi.
 */
public final class MainFrame extends JFrame implements IMainView {

    public static final String TITLE = "Rubrica";

    private final JTable table;
    private final transient MainPresenter presenter;

    public MainFrame(@NonNull IPersonaService service) {
        super(TITLE);
        setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);
        presenter = new MainPresenter(service, this);

        table = new JTable(new PersonaTableModel(service));
        table.setName("personaTable");
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.setFillsViewportHeight(true);
        table.getTableHeader().setReorderingAllowed(false);
        table.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2 && SwingUtilities.isLeftMouseButton(e)) {
                    editRowAt(e.getPoint());
                }
            }
        });

        add(new JScrollPane(table), BorderLayout.CENTER);
        add(createButtonPanel(), BorderLayout.SOUTH);

        setMinimumSize(new Dimension(520, 360));
        pack();
    }

    @Override
    public int getSelectedIndex() {
        int viewRow = table.getSelectedRow();
        // Conversione vista -> modello: resta corretta anche se un giorno la tabella verrà ordinata.
        return viewRow < 0 ? -1 : table.convertRowIndexToModel(viewRow);
    }

    @Override
    public Optional<Persona> openEditor(Persona initial) {
        PersonaEditorDialog editor = new PersonaEditorDialog(this, initial);
        editor.setVisible(true); // modale: ritorna quando l'utente chiude l'editor
        return editor.getResult();
    }

    @Override
    public void showWarning(String message) {
        JOptionPane.showMessageDialog(this, message, TITLE, JOptionPane.WARNING_MESSAGE);
    }

    @Override
    public void showError(String message) {
        JOptionPane.showMessageDialog(this, message, TITLE, JOptionPane.ERROR_MESSAGE);
    }

    @Override
    public boolean confirm(String message) {
        return JOptionPane.showConfirmDialog(this, message, TITLE, JOptionPane.YES_NO_OPTION,
                JOptionPane.QUESTION_MESSAGE) == JOptionPane.YES_OPTION;
    }

    /** Doppio click su una riga = Modifica di quella riga; sullo spazio vuoto sotto le righe non fa nulla. */
    private void editRowAt(Point point) {
        int row = table.rowAtPoint(point);
        if (row < 0) {
            return;
        }
        table.setRowSelectionInterval(row, row);
        presenter.edit();
    }

    private JPanel createButtonPanel() {
        JButton newButton = new JButton("Nuovo");
        JButton editButton = new JButton("Modifica");
        JButton deleteButton = new JButton("Elimina");
        // Nomi univoci: servono ai test automatici per trovare i componenti.
        newButton.setName("newButton");
        editButton.setName("editButton");
        deleteButton.setName("deleteButton");

        newButton.addActionListener(e -> presenter.create());
        editButton.addActionListener(e -> presenter.edit());
        deleteButton.addActionListener(e -> presenter.delete());

        JPanel panel = new JPanel(new FlowLayout(FlowLayout.CENTER, 12, 10));
        panel.add(newButton);
        panel.add(editButton);
        panel.add(deleteButton);
        return panel;
    }
}
