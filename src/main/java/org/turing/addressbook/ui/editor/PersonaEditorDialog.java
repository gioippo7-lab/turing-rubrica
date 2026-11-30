package org.turing.addressbook.ui.editor;

import lombok.AccessLevel;
import lombok.Getter;
import org.kordamp.ikonli.materialdesign2.MaterialDesignC;
import org.turing.addressbook.model.persona.Persona;
import org.turing.addressbook.ui.common.Toolbars;

import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JDialog;
import javax.swing.JOptionPane;
import javax.swing.KeyStroke;
import javax.swing.WindowConstants;
import java.awt.BorderLayout;
import java.awt.Window;
import java.awt.event.KeyEvent;
import java.util.Optional;

/**
 * La finestra "editor-persona" della traccia: il modulo con i cinque campi e, nella toolbar in alto
 * (estensione 3), i bottoni Salva (salva e chiude) e Annulla (chiude senza salvare). È modale e si apre sopra la
 * finestra principale: {@code setVisible(true)} ritorna solo quando l'utente la chiude,
 * poi {@link #getResult()} dice cosa ha scelto. Invio = Salva, Esc = Annulla.
 */
public final class PersonaEditorDialog extends JDialog {

    static final String TITLE = "Editor persona";
    static final String INVALID_DATA_TITLE = "Dati non validi";

    @Getter(AccessLevel.PACKAGE)
    private final PersonaForm form;
    @Getter(AccessLevel.PACKAGE)
    private final JButton saveButton =
            Toolbars.button("saveButton", Toolbars.action("Salva", MaterialDesignC.CONTENT_SAVE, Toolbars.BLUE, this::save));
    @Getter(AccessLevel.PACKAGE)
    private final JButton cancelButton =
            Toolbars.button("cancelButton", Toolbars.action("Annulla", MaterialDesignC.CLOSE, Toolbars.GRAY, this::dispose));

    private transient Persona result;

    public PersonaEditorDialog(Window owner, Persona initial) {
        super(owner, TITLE, ModalityType.APPLICATION_MODAL);
        setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE);

        form = new PersonaForm(initial);

        getRootPane().setDefaultButton(saveButton);
        getRootPane().registerKeyboardAction(e -> dispose(),
                KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0), JComponent.WHEN_IN_FOCUSED_WINDOW);

        add(Toolbars.toolbar("editorToolbar", saveButton, cancelButton), BorderLayout.NORTH);
        add(form, BorderLayout.CENTER);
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
