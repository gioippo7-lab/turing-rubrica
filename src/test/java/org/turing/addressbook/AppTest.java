package org.turing.addressbook;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class AppTest {

    @Test
    void ignoredLinesMessageUsesSingularAndPlural() {
        assertEquals("1 riga non valida di informazioni.txt è stata ignorata.",
                App.ignoredLinesMessage(1, "informazioni.txt"));
        assertEquals("3 righe non valide di informazioni.txt sono state ignorate.",
                App.ignoredLinesMessage(3, "informazioni.txt"));
    }
}
