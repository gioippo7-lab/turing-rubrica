package org.turing.addressbook.ui.startup;

import org.junit.jupiter.api.Test;
import org.turing.addressbook.persistence.StorageType;

import javax.swing.JOptionPane;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;

class StorageChooserTest {

    @Test
    void buttonsAreFolderThenDatabase() {
        assertEquals("Cartella", StorageType.FOLDER.getLabel());
        assertEquals("Database", StorageType.DATABASE.getLabel());
        assertEquals(Optional.of(StorageType.FOLDER), StorageChooser.fromAnswer(0));
        assertEquals(Optional.of(StorageType.DATABASE), StorageChooser.fromAnswer(1));
    }

    @Test
    void closingTheDialogChoosesNothing() {
        assertEquals(Optional.empty(), StorageChooser.fromAnswer(JOptionPane.CLOSED_OPTION));
        assertEquals(Optional.empty(), StorageChooser.fromAnswer(2));
    }
}
