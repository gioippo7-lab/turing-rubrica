package org.turing.addressbook.ui;

import lombok.AccessLevel;
import lombok.Getter;
import org.turing.addressbook.model.Persona;

import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JDialog;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.KeyStroke;
import javax.swing.WindowConstants;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Window;
import java.awt.event.KeyEvent;
import java.util.Optional;

/**
 * La finestra "editor-persona" della traccia: il modulo con i cinque campi e i bottoni
 * Salva (salva e chiude) e Annulla (chiude senza salvare). È modale e si apre sopra la
 * finestra principale: {@code setVisible(true)} ritorna solo quando l'utente la chiude,
 * poi {@link #getResult()} dice cosa ha scelto. Invio = Salva, Esc = Annulla.
 */
public final class PersonaEditorDialog extends JDialog {

    static final String TITLE = "Editor persona";
    static final String INVALID_DATA_TITLE = "Dati non validi";

    @Getter(AccessLevel.PACKAGE)
    private final PersonaForm form;
    @Getter(AccessLevel.PACKAGE)
    private final JButton saveButton = new JButton("Salva");
    @Getter(AccessLevel.PACKAGE)
    private final JButton cancelButton = new JButton("Annulla");

    private transient Persona result;

    public PersonaEditorDialog(Window owner, Persona initial) {
        super(owner, TITLE, ModalityType.APPLICATION_MODAL);
        setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE);

        form = new PersonaForm(initial);
        saveButton.setName("saveButton");
        cancelButton.setName("cancelButton");
        saveButton.addActionListener(e -> save());
        cancelButton.addActionListener(e -> dispose());

        getRootPane().setDefaultButton(saveButton);
        getRootPane().registerKeyboardAction(e -> dispose(),
                KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0), JComponent.WHEN_IN_FOCUSED_WINDOW);

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 8));
        buttons.add(saveButton);
        buttons.add(cancelButton);

        add(form, BorderLayout.CENTER);
        add(buttons, BorderLayout.SOUTH);
        pack();
        setResizable(false);
        setLocationRelativeTo(owner);
    }

    /** @return la persona confermata con Salva; vuoto se l'utente ha annullato o chiuso la finestra */
    public Optional<Persona> getResult() {
        return Optional.ofNullable(result);
    }

    private void save() {
        PersonaForm.Result read = form.read();
        if (!read.isValid()) {
            JOptionPane.showMessageDialog(this, String.join("\n", read.errors()), INVALID_DATA_TITLE,
                    JOptionPane.WARNING_MESSAGE);
            return; // la finestra resta aperta per correggere
        }
        result = read.persona();
        dispose();
    }
}
