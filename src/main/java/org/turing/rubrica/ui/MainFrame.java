package org.turing.rubrica.ui;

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

    public static final String TITOLO = "Rubrica";
    static final String MESSAGGIO_SALUTO = "Hello World! La rubrica parte da qui.";
    static final String MESSAGGIO_DA_IMPLEMENTARE = "Funzionalità non ancora implementata.";

    private final JButton nuovoButton = new JButton("Nuovo");
    private final JButton modificaButton = new JButton("Modifica");
    private final JButton eliminaButton = new JButton("Elimina");

    public MainFrame() {
        super(TITOLO);
        setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);
        setLayout(new BorderLayout());

        JLabel saluto = new JLabel(MESSAGGIO_SALUTO, SwingConstants.CENTER);
        saluto.setName("salutoLabel");
        saluto.setFont(saluto.getFont().deriveFont(Font.BOLD, 18f));
        saluto.setBorder(BorderFactory.createEmptyBorder(24, 24, 24, 24));
        add(saluto, BorderLayout.CENTER);

        add(creaPulsantiera(), BorderLayout.SOUTH);

        setMinimumSize(new Dimension(520, 360));
        pack();
    }

    private JPanel creaPulsantiera() {
        // Nomi univoci: servono ai test automatici per trovare i componenti.
        nuovoButton.setName("nuovoButton");
        modificaButton.setName("modificaButton");
        eliminaButton.setName("eliminaButton");

        JPanel pannello = new JPanel(new FlowLayout(FlowLayout.CENTER, 12, 10));
        for (JButton bottone : new JButton[] {nuovoButton, modificaButton, eliminaButton}) {
            bottone.addActionListener(e -> JOptionPane.showMessageDialog(
                    this, MESSAGGIO_DA_IMPLEMENTARE, TITOLO, JOptionPane.INFORMATION_MESSAGE));
            pannello.add(bottone);
        }
        return pannello;
    }
}
