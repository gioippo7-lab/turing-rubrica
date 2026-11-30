package org.turing.addressbook.bootstrap;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;

import javax.swing.UIManager;
import javax.swing.UnsupportedLookAndFeelException;

/** Impostazioni globali di Swing, da applicare una volta prima di aprire qualsiasi finestra. */
@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class UiDefaults {

    public static void install() {
        useSystemLookAndFeel();
        useItalianDialogButtons();
    }

    private static void useSystemLookAndFeel() {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (ReflectiveOperationException | UnsupportedLookAndFeelException e) {
            // Il look and feel di default di Swing va benissimo: si prosegue.
        }
    }

    /** "Sì/No/Annulla" anche se il sistema operativo è in un'altra lingua. */
    private static void useItalianDialogButtons() {
        UIManager.put("OptionPane.yesButtonText", "Sì");
        UIManager.put("OptionPane.noButtonText", "No");
        UIManager.put("OptionPane.cancelButtonText", "Annulla");
        UIManager.put("OptionPane.okButtonText", "OK");
    }
}
