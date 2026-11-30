package org.turing.addressbook.bootstrap;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;

import javax.swing.UIDefaults;
import javax.swing.UIManager;
import javax.swing.UnsupportedLookAndFeelException;
import javax.swing.plaf.FontUIResource;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.Map;

/** Impostazioni globali di Swing, da applicare una volta prima di aprire qualsiasi finestra. */
@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class UiDefaults {

    /** Quanto ingrandire tutti i testi rispetto ai font del sistema (1.25 = +25%). */
    static final float FONT_SCALE = 1.25f;

    public static void install() {
        useSystemLookAndFeel();
        scaledFonts(UIManager.getLookAndFeelDefaults(), FONT_SCALE).forEach(UIManager::put);
        useItalianDialogButtons();
    }

    /**
     * I font del look and feel ingranditi di {@code scale}: etichette, campi, bottoni, tabelle,
     * finestre di messaggio... Si toccano solo i font predefiniti ({@link FontUIResource}), non
     * quelli impostati a mano su un singolo componente.
     *
     * @return per ogni chiave di {@code defaults} che contiene un font, il font ingrandito
     */
    static Map<Object, FontUIResource> scaledFonts(UIDefaults defaults, float scale) {
        Map<Object, FontUIResource> scaled = new LinkedHashMap<>();
        for (Object key : new ArrayList<>(defaults.keySet())) {
            // get() e non il valore grezzo: alcuni look and feel calcolano il font solo quando serve.
            if (defaults.get(key) instanceof FontUIResource font) {
                scaled.put(key, new FontUIResource(font.deriveFont(font.getSize2D() * scale)));
            }
        }
        return scaled;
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
