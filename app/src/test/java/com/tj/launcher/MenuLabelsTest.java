package com.tj.launcher;

import static org.junit.Assert.assertEquals;
import java.util.Arrays;
import org.junit.Test;

/** DD1: the power-menu entry texts to search for, per language (Tj's tablet set to Spanish showed "Captura de pantalla"). */
public class MenuLabelsTest {
    @Test public void englishTabletSearchesOnlyEnglish() { assertEquals(Arrays.asList("Screenshot"), MenuLabels.merge("Screenshot", "en", "Captura de pantalla", "Screenshot", "Screenshot")); }
    @Test public void theSystemsOwnSpanishTextComesFirstEnglishLast() { assertEquals(Arrays.asList("Captura de pantalla", "Screenshot"), MenuLabels.merge("Screenshot", "es", "Captura de pantalla", "Captura de pantalla", null)); }
    @Test public void spanishFallbackWorksWhenNoResourceCouldBeRead() { assertEquals(Arrays.asList("Apagar", "Power off"), MenuLabels.merge("Power off", "es", "Apagar", (String) null, null)); }
    @Test public void spanishFallbackIsNotUsedOnOtherLanguages() { assertEquals(Arrays.asList("Éteindre", "Restart"), MenuLabels.merge("Restart", "fr", "Reiniciar", "Éteindre", "")); }
    @Test public void duplicatesAndBlanksAreDroppedIgnoringCase() { assertEquals(Arrays.asList("Apagar", "Power off"), MenuLabels.merge("Power off", "es", "apagar", " Apagar ", "APAGAR", "power off")); }
    @Test public void englishIsAlwaysThere() { assertEquals(Arrays.asList("Restart"), MenuLabels.merge("Restart", "de", "x", (String[]) null)); }
}
