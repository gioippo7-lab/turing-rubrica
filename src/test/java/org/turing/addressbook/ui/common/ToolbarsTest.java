package org.turing.addressbook.ui.common;

import org.junit.jupiter.api.Test;
import org.kordamp.ikonli.materialdesign2.MaterialDesignP;
import org.kordamp.ikonli.swing.FontIcon;

import javax.swing.Action;
import javax.swing.Icon;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JRootPane;
import javax.swing.JToolBar;
import javax.swing.KeyStroke;
import java.awt.Graphics2D;
import java.awt.event.ActionEvent;
import java.awt.event.InputEvent;
import java.awt.event.KeyEvent;
import java.awt.image.BufferedImage;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Estensione 3: comandi come Action con icona, bottoni con testo e icona, toolbar fisse. */
class ToolbarsTest {

    private final AtomicInteger runs = new AtomicInteger();
    private final Action action = Toolbars.action("Nuovo", MaterialDesignP.PLUS, Toolbars.GREEN, runs::incrementAndGet);

    @Test
    void actionHasNameTooltipAndColoredIconAndRunsTheCommand() {
        assertEquals("Nuovo", action.getValue(Action.NAME));
        assertEquals("Nuovo", action.getValue(Action.SHORT_DESCRIPTION));
        FontIcon icon = assertInstanceOf(FontIcon.class, action.getValue(Action.SMALL_ICON));
        assertEquals(Toolbars.ICON_SIZE, icon.getIconSize()); // la larghezza esatta dipende dal font
        assertEquals(Toolbars.GREEN, icon.getIconColor());

        action.actionPerformed(new ActionEvent(this, ActionEvent.ACTION_PERFORMED, "Nuovo"));
        assertEquals(1, runs.get());
    }

    @Test
    void iconIsReallyDrawnFromTheIconFont() {
        // Se il pacchetto di icone non venisse trovato (META-INF/services) l'icona sarebbe vuota.
        Icon icon = (Icon) action.getValue(Action.SMALL_ICON);
        BufferedImage image = new BufferedImage(icon.getIconWidth(), icon.getIconHeight(), BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = image.createGraphics();
        icon.paintIcon(new JLabel(), g, 0, 0);
        g.dispose();

        int painted = 0;
        for (int x = 0; x < image.getWidth(); x++) {
            for (int y = 0; y < image.getHeight(); y++) {
                if ((image.getRGB(x, y) >>> 24) > 0) {
                    painted++;
                }
            }
        }
        assertTrue(painted > 20, "l'icona deve avere dei pixel disegnati: " + painted);
    }

    @Test
    void buttonShowsTextAndIconAndHasAName() {
        JButton button = Toolbars.button("newButton", action);

        assertEquals("newButton", button.getName());
        assertSame(action, button.getAction());
        assertEquals("Nuovo", button.getText(), "nella toolbar il testo resta accanto all'icona");
        assertSame(action.getValue(Action.SMALL_ICON), button.getIcon());
        assertFalse(button.getHideActionText());
        assertEquals("Nuovo", button.getToolTipText());
    }

    @Test
    void toolbarIsFixedAndKeepsTheButtonOrder() {
        JButton first = Toolbars.button("a", action);
        JButton second = Toolbars.button("b", Toolbars.action("Elimina", MaterialDesignP.PLUS, Toolbars.RED, () -> { }));

        JToolBar toolbar = Toolbars.toolbar("mainToolbar", first, second);

        assertEquals("mainToolbar", toolbar.getName());
        assertFalse(toolbar.isFloatable(), "la toolbar non si stacca dalla finestra");
        assertEquals(List.of(first, second), List.of(toolbar.getComponents()));
    }

    @Test
    void shortcutRunsTheSameActionAndAppearsInTheTooltip() {
        JRootPane rootPane = new JRootPane();
        KeyStroke ctrlN = KeyStroke.getKeyStroke(KeyEvent.VK_N, InputEvent.CTRL_DOWN_MASK);

        Toolbars.bindShortcut(rootPane, ctrlN, action);

        Object key = rootPane.getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW).get(ctrlN);
        assertSame(action, rootPane.getActionMap().get(key));
        String tooltip = (String) action.getValue(Action.SHORT_DESCRIPTION);
        assertTrue(tooltip.startsWith("Nuovo ("), tooltip);
        assertTrue(tooltip.contains(KeyEvent.getKeyText(KeyEvent.VK_N)), tooltip);
    }

    @Test
    void deleteKeyIsCalledCancAsOnItalianKeyboards() {
        // Java non ha i nomi dei tasti in italiano: senza questo il tooltip direbbe "Elimina (Delete)".
        Toolbars.bindShortcut(new JRootPane(), KeyStroke.getKeyStroke(KeyEvent.VK_DELETE, 0), action);

        assertEquals("Nuovo (Canc)", action.getValue(Action.SHORT_DESCRIPTION));
    }

    @Test
    void rejectsMissingArguments() {
        assertThrows(NullPointerException.class, () -> Toolbars.action(null, MaterialDesignP.PLUS, Toolbars.GREEN, () -> { }));
        assertThrows(NullPointerException.class, () -> Toolbars.action("Nuovo", null, Toolbars.GREEN, () -> { }));
        assertThrows(NullPointerException.class, () -> Toolbars.action("Nuovo", MaterialDesignP.PLUS, Toolbars.GREEN, null));
    }
}
