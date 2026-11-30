package org.turing.addressbook.ui.editor;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.turing.addressbook.model.persona.Persona;
import org.turing.addressbook.testing.ToolbarChecks;

import javax.swing.JToolBar;
import javax.swing.SwingUtilities;
import java.awt.Dialog;
import java.awt.GraphicsEnvironment;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicReference;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assumptions.assumeFalse;

/**
 * Il dialog viene costruito ma mai mostrato: i bottoni si premono con doClick(), quindi
 * nessuna finestra modale blocca il test. I casi con dati non validi (che mostrano un
 * messaggio modale) sono coperti da PersonaFormTest.
 */
class PersonaEditorDialogTest {

    private static final Persona STEVE = new Persona("Steve", "Jobs", "via Cupertino 13", "0612344", 56);

    @BeforeAll
    static void requiresDisplay() {
        assumeFalse(GraphicsEnvironment.isHeadless(), "Test GUI saltato: ambiente headless");
    }

    private static <T> T onEdt(java.util.function.Supplier<T> action) throws Exception {
        AtomicReference<T> result = new AtomicReference<>();
        SwingUtilities.invokeAndWait(() -> result.set(action.get()));
        return result.get();
    }

    @Test
    void isAModalEditorWithSaveAndCancel() throws Exception {
        PersonaEditorDialog dialog = onEdt(() -> new PersonaEditorDialog(null, STEVE));

        assertEquals("Editor persona", dialog.getTitle());
        assertEquals(Dialog.ModalityType.APPLICATION_MODAL, dialog.getModalityType());
        assertEquals("Salva", dialog.getSaveButton().getText());
        assertEquals("Annulla", dialog.getCancelButton().getText());
        assertSame(dialog.getSaveButton(), dialog.getRootPane().getDefaultButton(), "Invio = Salva");
        assertEquals("Steve", dialog.getForm().getFirstNameField().getText());
        onEdt(() -> { dialog.dispose(); return null; });
    }

    @Test
    void saveAndCancelAreInAToolbarAtTheTop() throws Exception {
        PersonaEditorDialog dialog = onEdt(() -> new PersonaEditorDialog(null, STEVE));

        JToolBar toolbar = ToolbarChecks.assertOnlyToolbarButtons(dialog.getContentPane(), "Salva", "Annulla");
        assertEquals("editorToolbar", toolbar.getName());
        assertSame(toolbar, dialog.getSaveButton().getParent());
        assertSame(toolbar, dialog.getCancelButton().getParent());
        onEdt(() -> { dialog.dispose(); return null; });
    }

    @Test
    void cancelClosesWithoutResult() throws Exception {
        Optional<Persona> result = onEdt(() -> {
            PersonaEditorDialog dialog = new PersonaEditorDialog(null, STEVE);
            dialog.getForm().getPhoneField().setText("999");
            dialog.getCancelButton().doClick();
            return dialog.getResult();
        });

        assertEquals(Optional.empty(), result);
    }

    @Test
    void saveWithValidDataClosesWithThePersona() throws Exception {
        AtomicReference<PersonaEditorDialog> dialog = new AtomicReference<>();
        Optional<Persona> result = onEdt(() -> {
            dialog.set(new PersonaEditorDialog(null, STEVE));
            dialog.get().getForm().getPhoneField().setText("999");
            dialog.get().getSaveButton().doClick();
            return dialog.get().getResult();
        });

        assertEquals(Optional.of(new Persona("Steve", "Jobs", "via Cupertino 13", "999", 56)), result);
        assertFalse(dialog.get().isDisplayable(), "dopo Salva il dialog è chiuso");
    }
}
