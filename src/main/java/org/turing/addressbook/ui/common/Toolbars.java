package org.turing.addressbook.ui.common;

import lombok.NonNull;
import org.kordamp.ikonli.Ikon;
import org.kordamp.ikonli.swing.FontIcon;

import javax.swing.AbstractAction;
import javax.swing.Action;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JRootPane;
import javax.swing.JToolBar;
import javax.swing.KeyStroke;
import java.awt.Color;
import java.awt.event.ActionEvent;
import java.awt.event.InputEvent;
import java.awt.event.KeyEvent;

/**
 * Estensione 3: i comandi delle finestre come {@link Action} (pattern Command), con nome, icona e
 * tooltip, mostrati in una {@link JToolBar} in cima alla finestra al posto della pulsantiera in basso.
 * La stessa Action può essere legata anche a una scorciatoia da tastiera.
 * <p>
 * Le icone sono vettoriali (font Material Design Icons tramite la libreria Ikonli): restano nitide a
 * qualsiasi dimensione e non ci sono file immagine da mantenere.
 */
public final class Toolbars {

    /** Lato delle icone in pixel. */
    public static final int ICON_SIZE = 20;

    public static final Color GREEN = new Color(0x2E7D32);
    public static final Color BLUE = new Color(0x1565C0);
    public static final Color RED = new Color(0xC62828);
    public static final Color GRAY = new Color(0x616161);

    private Toolbars() {
    }

    /** Un comando con nome, icona colorata e tooltip; eseguirlo vuol dire chiamare {@code command}. */
    public static Action action(@NonNull String name, @NonNull Ikon icon, @NonNull Color color, @NonNull Runnable command) {
        Action action = new AbstractAction(name, FontIcon.of(icon, ICON_SIZE, color)) {
            @Override
            public void actionPerformed(ActionEvent e) {
                command.run();
            }
        };
        action.putValue(Action.SHORT_DESCRIPTION, name);
        return action;
    }

    /** Lega la scorciatoia all'Action, in tutta la finestra, e la scrive nel tooltip (es. "Nuovo (Ctrl+N)"). */
    public static void bindShortcut(@NonNull JRootPane rootPane, @NonNull KeyStroke shortcut, @NonNull Action action) {
        Object key = action.getValue(Action.NAME);
        rootPane.getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW).put(shortcut, key);
        rootPane.getActionMap().put(key, action);
        action.putValue(Action.SHORT_DESCRIPTION, key + " (" + describe(shortcut) + ")");
    }

    /**
     * Un bottone da toolbar per l'Action. A differenza di {@code JToolBar.add(Action)}, che con
     * un'icona nasconde il testo, mostra sia l'icona sia il testo (Nuovo, Modifica, ...).
     *
     * @param componentName nome del componente, usato dai test per trovarlo
     */
    public static JButton button(@NonNull String componentName, @NonNull Action action) {
        JButton button = new JButton(action);
        button.setName(componentName);
        button.setFocusable(false); // come nelle toolbar classiche: il focus resta su tabella e campi
        return button;
    }

    /** Toolbar fissa (non si stacca dalla finestra) con i bottoni nell'ordine dato. */
    public static JToolBar toolbar(@NonNull String componentName, JButton... buttons) {
        JToolBar toolbar = new JToolBar();
        toolbar.setName(componentName);
        toolbar.setFloatable(false);
        for (JButton button : buttons) {
            toolbar.add(button);
        }
        return toolbar;
    }

    private static String describe(KeyStroke shortcut) {
        String modifiers = InputEvent.getModifiersExText(shortcut.getModifiers());
        // Java non ha i nomi dei tasti in italiano: il tasto Delete sulle tastiere italiane è Canc.
        String key = shortcut.getKeyCode() == KeyEvent.VK_DELETE ? "Canc" : KeyEvent.getKeyText(shortcut.getKeyCode());
        return modifiers.isEmpty() ? key : modifiers + "+" + key;
    }
}
