package org.turing.addressbook.ui.main;

import lombok.NonNull;
import org.kordamp.ikonli.materialdesign2.MaterialDesignD;
import org.kordamp.ikonli.materialdesign2.MaterialDesignP;
import org.turing.addressbook.model.persona.Persona;
import org.turing.addressbook.service.persona.IPersonaService;
import org.turing.addressbook.ui.common.Toolbars;
import org.turing.addressbook.ui.editor.PersonaEditorDialog;

import javax.swing.Action;
import javax.swing.JFrame;
import javax.swing.JOptionPane;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JToolBar;
import javax.swing.KeyStroke;
import javax.swing.ListSelectionModel;
import javax.swing.SwingUtilities;
import javax.swing.WindowConstants;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.Point;
import java.awt.Toolkit;
import java.awt.event.KeyEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.Optional;

/**
 * Finestra principale: la tabella delle persone (Nome, Cognome, Telefono) al centro e, in alto,
 * la toolbar con Nuovo / Modifica / Elimina.
 * Il doppio click su una riga equivale a selezionarla e premere Modifica; scorciatoie:
 * Ctrl+N = Nuovo, Ctrl+E = Modifica, Canc = Elimina (Cmd al posto di Ctrl su macOS).
 * È una "vista umile": toolbar, scorciatoie e doppio click delegano a {@link MainPresenter},
 * qui ci sono solo componenti Swing e dialoghi.
 */
public final class MainFrame extends JFrame implements IMainView {

    public static final String TITLE = "Rubrica";
    /** Spazio sopra e sotto il testo di ogni riga della tabella, in pixel (totale). */
    static final int ROW_PADDING = 8;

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
        // L'altezza delle righe di Swing è fissa (16 px): si adatta al font, che può essere ingrandito.
        table.setRowHeight(table.getFontMetrics(table.getFont()).getHeight() + ROW_PADDING);
        table.getTableHeader().setReorderingAllowed(false);
        table.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2 && SwingUtilities.isLeftMouseButton(e)) {
                    editRowAt(e.getPoint());
                }
            }
        });

        add(createToolbar(), BorderLayout.NORTH);
        add(new JScrollPane(table), BorderLayout.CENTER);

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

    private JToolBar createToolbar() {
        Action create = Toolbars.action("Nuovo", MaterialDesignP.PLUS, Toolbars.GREEN, presenter::create);
        Action edit = Toolbars.action("Modifica", MaterialDesignP.PENCIL, Toolbars.BLUE, presenter::edit);
        Action delete = Toolbars.action("Elimina", MaterialDesignD.DELETE, Toolbars.RED, presenter::delete);

        int menu = Toolkit.getDefaultToolkit().getMenuShortcutKeyMaskEx(); // Ctrl, Cmd su macOS
        Toolbars.bindShortcut(getRootPane(), KeyStroke.getKeyStroke(KeyEvent.VK_N, menu), create);
        Toolbars.bindShortcut(getRootPane(), KeyStroke.getKeyStroke(KeyEvent.VK_E, menu), edit);
        Toolbars.bindShortcut(getRootPane(), KeyStroke.getKeyStroke(KeyEvent.VK_DELETE, 0), delete);

        // Nomi univoci: servono ai test automatici per trovare i componenti.
        return Toolbars.toolbar("mainToolbar",
                Toolbars.button("newButton", create),
                Toolbars.button("editButton", edit),
                Toolbars.button("deleteButton", delete));
    }
}
