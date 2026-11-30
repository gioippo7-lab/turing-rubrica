package org.turing.addressbook.ui.editor;

import lombok.AccessLevel;
import lombok.Getter;
import org.turing.addressbook.model.persona.Persona;
import org.turing.addressbook.model.persona.PersonaValidator;

import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;
import java.awt.Component;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * Il modulo dell'editor: una riga etichetta + campo di testo per ogni dato della persona.
 * È un semplice {@link JPanel} (non una finestra), quindi si crea e si verifica anche senza
 * display; {@link PersonaEditorDialog} lo mette in una finestra con Salva e Annulla.
 */
final class PersonaForm extends JPanel {

    static final String AGE_NOT_A_NUMBER = "L'età deve essere un numero intero.";

    @Getter(AccessLevel.PACKAGE)
    private final JTextField firstNameField = new JTextField(20);
    @Getter(AccessLevel.PACKAGE)
    private final JTextField lastNameField = new JTextField(20);
    @Getter(AccessLevel.PACKAGE)
    private final JTextField addressField = new JTextField(20);
    @Getter(AccessLevel.PACKAGE)
    private final JTextField phoneField = new JTextField(20);
    @Getter(AccessLevel.PACKAGE)
    private final JTextField ageField = new JTextField(5);

    /** Esito della lettura del modulo: la persona se i dati sono validi, altrimenti gli errori. */
    record Result(Persona persona, List<String> errors) {
        boolean isValid() {
            return errors.isEmpty();
        }
    }

    PersonaForm(Persona initial) {
        super(new GridBagLayout());
        setBorder(BorderFactory.createEmptyBorder(12, 12, 4, 12));

        firstNameField.setName("firstNameField");
        lastNameField.setName("lastNameField");
        addressField.setName("addressField");
        phoneField.setName("phoneField");
        ageField.setName("ageField");

        addRow(0, "Nome:", firstNameField);
        addRow(1, "Cognome:", lastNameField);
        addRow(2, "Indirizzo:", addressField);
        addRow(3, "Telefono:", phoneField);
        addRow(4, "Età:", ageField);

        firstNameField.setText(initial.getNome());
        lastNameField.setText(initial.getCognome());
        addressField.setText(initial.getIndirizzo());
        phoneField.setText(initial.getTelefono());
        // Una persona nuova ha età 0: il campo resta vuoto invece di proporre uno "0".
        ageField.setText(initial.equals(new Persona()) ? "" : String.valueOf(initial.getEta()));
    }

    /** Legge i campi (togliendo gli spazi ai lati) e restituisce tutti gli errori insieme, nell'ordine dei campi. */
    Result read() {
        Integer eta = parseAge(ageField.getText().trim());
        Persona p = new Persona(firstNameField.getText().trim(), lastNameField.getText().trim(),
                addressField.getText().trim(), phoneField.getText().trim(), eta == null ? 0 : eta);

        List<String> errors = new ArrayList<>(PersonaValidator.validate(p));
        if (eta == null) {
            errors.add(AGE_NOT_A_NUMBER); // l'età è l'ultimo campo: il suo errore va in fondo
        }
        return errors.isEmpty() ? new Result(p, List.of()) : new Result(null, List.copyOf(errors));
    }

    /** Testi delle etichette, dall'alto in basso (usato dai test). */
    List<String> labelTexts() {
        return Arrays.stream(getComponents())
                .filter(JLabel.class::isInstance)
                .map(c -> ((JLabel) c).getText())
                .toList();
    }

    private static Integer parseAge(String text) {
        try {
            return Integer.valueOf(text);
        } catch (NumberFormatException e) {
            return null;
        }
    }

    private void addRow(int row, String label, Component field) {
        JLabel jLabel = new JLabel(label);
        jLabel.setLabelFor(field);

        GridBagConstraints c = new GridBagConstraints();
        c.gridy = row;
        c.insets = new Insets(4, 4, 4, 4);

        c.gridx = 0;
        c.anchor = GridBagConstraints.LINE_END;
        add(jLabel, c);

        c.gridx = 1;
        c.anchor = GridBagConstraints.LINE_START;
        c.fill = field == ageField ? GridBagConstraints.NONE : GridBagConstraints.HORIZONTAL;
        c.weightx = 1;
        add(field, c);
    }
}
