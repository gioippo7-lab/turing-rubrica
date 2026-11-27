package org.turing.addressbook.ui;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import javax.swing.WindowConstants;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;

/**
 * Finestra principale - versione "Hello World".
 * <p>
 * Ha già la struttura richiesta dalla traccia: contenuto al centro e i tre
 * bottoni Nuovo / Modifica / Elimina in basso. Nelle iterazioni successive
 * l'etichetta centrale viene sostituita da una {@code JTable} dentro uno
 * {@code JScrollPane} e i bottoni delegano al presenter.
 */
public final class MainFrame extends JFrame {

    public static final String TITLE = "Rubrica";
    static final String GREETING_MESSAGE = "Hello World! La rubrica parte da qui.";
    static final String NOT_IMPLEMENTED_MESSAGE = "Funzionalità non ancora implementata.";

    private final JButton newButton = new JButton("Nuovo");
    private final JButton editButton = new JButton("Modifica");
    private final JButton deleteButton = new JButton("Elimina");

    public MainFrame() {
        super(TITLE);
        setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);
        setLayout(new BorderLayout());

        JLabel greeting = new JLabel(GREETING_MESSAGE, SwingConstants.CENTER);
        greeting.setName("greetingLabel");
        greeting.setFont(greeting.getFont().deriveFont(Font.BOLD, 18f));
        greeting.setBorder(BorderFactory.createEmptyBorder(24, 24, 24, 24));
        add(greeting, BorderLayout.CENTER);

        add(createButtonPanel(), BorderLayout.SOUTH);

        setMinimumSize(new Dimension(520, 360));
        pack();
    }

    private JPanel createButtonPanel() {
        // Nomi univoci: servono ai test automatici per trovare i componenti.
        newButton.setName("newButton");
        editButton.setName("editButton");
        deleteButton.setName("deleteButton");

        JPanel panel = new JPanel(new FlowLayout(FlowLayout.CENTER, 12, 10));
        for (JButton button : new JButton[] {newButton, editButton, deleteButton}) {
            button.addActionListener(e -> JOptionPane.showMessageDialog(
                    this, NOT_IMPLEMENTED_MESSAGE, TITLE, JOptionPane.INFORMATION_MESSAGE));
            panel.add(button);
        }
        return panel;
    }
}
