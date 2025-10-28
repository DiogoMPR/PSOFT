package pt.psoft.g1.psoftg1.shared.model;

import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.owasp.html.PolicyFactory;

import java.lang.reflect.Field;
import java.lang.reflect.Modifier;

import static org.junit.jupiter.api.Assertions.*;

class StringUtilsCustomTest {

    // OPAQUE-BOX TESTS : Focus on the external behavior of the class, without knowing how it is implemented.
    @Nested
    class OpaqueBoxTests {

        @Test
        void isAlphanumeric_ShouldReturnTrue_ForLettersNumbersAndSpaces() {
            assertTrue(StringUtilsCustom.isAlphanumeric("John Doe 123"),
                    "Expected true for letters, spaces, and numbers");
        }

        @Test
        void isAlphanumeric_ShouldReturnTrue_ForAccentedLetters() {
            assertTrue(StringUtilsCustom.isAlphanumeric("José Álvarez"),
                    "Expected true for accented characters");
        }

        @Test
        void isAlphanumeric_ShouldReturnTrue_ForAllowedSymbols() {
            assertTrue(StringUtilsCustom.isAlphanumeric("O'Connor-Smith"),
                    "Expected true for apostrophes and hyphens");
        }

        @Test
        void isAlphanumeric_ShouldReturnFalse_ForSymbolsOrSpecialCharacters() {
            assertFalse(StringUtilsCustom.isAlphanumeric("John@Doe!"),
                    "Expected false for special symbols like @ and !");
        }

        @Test
        void startsOrEndsInWhiteSpace_ShouldReturnTrue_WhenNoLeadingOrTrailingSpaces() {
            assertTrue(StringUtilsCustom.startsOrEndsInWhiteSpace("Hello World"),
                    "Expected true for no leading or trailing spaces");
        }

        @Test
        void startsOrEndsInWhiteSpace_ShouldReturnFalse_WhenStartsWithSpace() {
            assertFalse(StringUtilsCustom.startsOrEndsInWhiteSpace(" Hello"),
                    "Expected false when string starts with space");
        }

        @Test
        void startsOrEndsInWhiteSpace_ShouldReturnFalse_WhenEndsWithSpace() {
            assertFalse(StringUtilsCustom.startsOrEndsInWhiteSpace("Hello "),
                    "Expected false when string ends with space");
        }

        @Test
        void sanitizeHtml_ShouldRemoveScriptTagsAndKeepSafeTags() {
            String maliciousHtml = "<b>Hello</b><script>alert('x')</script>";
            String sanitized = StringUtilsCustom.sanitizeHtml(maliciousHtml);

            assertTrue(sanitized.contains("<b>Hello</b>"),
                    "Expected safe <b> tag to remain");
            assertFalse(sanitized.contains("<script>"),
                    "Expected script tags to be removed");
        }

        @Test
        void sanitizeHtml_ShouldReturnSameString_WhenNoHtmlProvided() {
            String input = "plain text";
            String result = StringUtilsCustom.sanitizeHtml(input);
            assertEquals(input, result, "Expected plain text to remain unchanged");
        }

        @Test
        void sanitizeHtml_ShouldAllowLinksAndFormattingTags() {
            String html = "<a href='http://example.com'>link</a><i>italic</i>";
            String sanitized = StringUtilsCustom.sanitizeHtml(html);
            assertTrue(sanitized.contains("<a href"),
                    "Expected <a> tag to be allowed");
            assertTrue(sanitized.contains("<i>italic</i>"),
                    "Expected <i> tag to be allowed");
        }
    }

    // TRANSPARENT-BOX TESTS : Inspect or manipulate internal state or behavior
    @Nested
    class TransparentBoxTests {
        @Test
        void sanitizerField_ShouldBePrivateStaticFinalPolicyFactory() throws Exception {
            Field field = StringUtilsCustom.class.getDeclaredField("sanitizer");
            assertTrue(Modifier.isPrivate(field.getModifiers()),
                    "sanitizer field should be private");
            assertTrue(Modifier.isStatic(field.getModifiers()),
                    "sanitizer field should be static");
            assertTrue(Modifier.isFinal(field.getModifiers()),
                    "sanitizer field should be final");
            assertEquals(PolicyFactory.class, field.getType(),
                    "sanitizer field should be of type PolicyFactory");
        }

        @Test
        void isAlphanumeric_ShouldUseCorrectRegexPattern() throws Exception {
            String test = "ValidName 123";
            boolean result = StringUtilsCustom.isAlphanumeric(test);
            assertTrue(result, "Expected regex to match letters, digits, and spaces");
        }

        @Test
        void startsOrEndsInWhiteSpace_ShouldBeFalse_WhenBothStartAndEndHaveSpaces() {
            assertFalse(StringUtilsCustom.startsOrEndsInWhiteSpace(" text "),
                    "Expected false when both start and end contain spaces");
        }

        @Test
        void sanitizeHtml_ShouldUseConfiguredPolicyFactory() throws Exception {
            Field field = StringUtilsCustom.class.getDeclaredField("sanitizer");
            field.setAccessible(true);
            PolicyFactory sanitizer = (PolicyFactory) field.get(null);

            String unsafe = "<script>alert('XSS')</script>";
            String safe = sanitizer.sanitize(unsafe);

            assertFalse(safe.contains("<script>"),
                    "Sanitizer should remove <script> tags");
        }
    }
}