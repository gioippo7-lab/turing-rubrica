package org.turing.addressbook;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class AppTest {

    @Test
    void ignoredFilesMessageUsesSingularAndPlural() {
        assertEquals("1 file non valido nella cartella informazioni è stato ignorato.",
                App.ignoredFilesMessage(1, "informazioni"));
        assertEquals("3 file non validi nella cartella informazioni sono stati ignorati.",
                App.ignoredFilesMessage(3, "informazioni"));
    }
}
