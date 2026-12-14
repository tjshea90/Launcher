package com.tj.launcher;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import java.util.Arrays;
import org.junit.Test;

/** DD1 / HS7: the power-menu entry texts to search for: the tablet's own system strings (any language) first, English last, and NO built-in list of any language (Tj, 2026-12-14). */
public class MenuLabelsTest {
    @Test public void englishTabletSearchesOnlyEnglish() { assertEquals(Arrays.asList("Screenshot"), MenuLabels.merge("Screenshot", "Screenshot", "Screenshot")); }
    @Test public void theSystemsOwnTextComesFirstEnglishLast() { assertEquals(Arrays.asList("Captura de pantalla", "Screenshot"), MenuLabels.merge("Screenshot", "Captura de pantalla", null)); }
    @Test public void noResourceReadMeansEnglishOnly() { assertEquals(Arrays.asList("Power off"), MenuLabels.merge("Power off", (String) null, null)); }
    @Test public void anyLanguageWorksTheSameWay() { assertEquals(Arrays.asList("\u00c9teindre", "Restart"), MenuLabels.merge("Restart", "\u00c9teindre", "")); }
    @Test public void duplicatesAndBlanksAreDroppedIgnoringCase() { assertEquals(Arrays.asList("Apagar", "power off"), MenuLabels.merge("Power off", " Apagar ", "APAGAR", "power off")); }
    @Test public void englishIsAlwaysThere() { assertEquals(Arrays.asList("Restart"), MenuLabels.merge("Restart", (String[]) null)); }
    @Test public void noBuiltInSpanishOrOtherLanguageList() throws Exception {
        java.io.File f = new java.io.File("src/main/java/com/tj/launcher/MenuLabels.java"); if (!f.exists()) f = new java.io.File("app/src/main/java/com/tj/launcher/MenuLabels.java");
        String src = new String(java.nio.file.Files.readAllBytes(f.toPath()), java.nio.charset.StandardCharsets.UTF_8);
        String code = src.replaceAll("(?s)/\\*.*?\\*/", "").replaceAll("//[^\\n]*", "");
        for (String w : new String[] { "Apagar", "Reiniciar", "Captura", "\"es\"", "getLanguage" }) assertFalse("MenuLabels must not carry a language list: " + w, code.contains(w));
    }
}
