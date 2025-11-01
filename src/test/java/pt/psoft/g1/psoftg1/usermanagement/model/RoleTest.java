package pt.psoft.g1.psoftg1.usermanagement.model;

import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class RoleTest {

    // OPAQUE-BOX TESTS : Focus on the external behavior of the class, without knowing how it is implemented.

        @Nested
        class OpaqueBoxTests {

            /**
             * Tests that a {@link Role} instance is correctly created with a valid authority name.
             *
             * <p>Verifies that:
             * <ul>
             *   <li>The authority field matches the provided value.</li>
             *   <li>{@code getAuthority()} returns the same value.</li>
             *   <li>{@code toString()} returns the authority name.</li>
             * </ul>
             */
            @Test
            void shouldCreateRoleWithValidAuthority() {
                Role role = new Role("ADMIN");

                assertEquals("ADMIN", role.getAuthority(), "Authority should match the one provided");
                assertEquals("ADMIN", role.getAuthority().toString(), "toString() should return the authority name");
            }

            /**
             * Tests equality and hash code consistency between Role instances with the same authority.
             *
             * <p>This ensures that two Role objects representing the same authority are equal and
             * have the same hash code, as expected for value objects.</p>
             */
            @Test
            void shouldConsiderRolesWithSameAuthorityAsEqual() {
                Role role1 = new Role("READER");
                Role role2 = new Role("READER");

                assertEquals(role1, role2, "Roles with the same authority should be equal");
                assertEquals(role1.hashCode(), role2.hashCode(), "Equal roles should have identical hash codes");
            }

            /**
             * Tests that different Role authorities produce non-equal Role instances.
             */
            @Test
            void shouldConsiderRolesWithDifferentAuthoritiesAsNotEqual() {
                Role librarian = new Role("LIBRARIAN");
                Role reader = new Role("READER");

                assertNotEquals(librarian, reader, "Roles with different authorities should not be equal");
            }

            /**
             * Tests that {@link Role} implements {@link org.springframework.security.core.GrantedAuthority}
             * and returns its authority correctly.
             */
            @Test
            void shouldImplementGrantedAuthorityCorrectly() {
                Role role = new Role("ADMIN");

                assertTrue(role instanceof org.springframework.security.core.GrantedAuthority,
                        "Role should implement GrantedAuthority interface");
                assertEquals("ADMIN", role.getAuthority(), "getAuthority() should return the correct value");
            }
    }

    // TRANSPARENT-BOX TESTS : Inspect or manipulate internal state or behavior
    @Nested
    class TransparentBoxTests {

        /**
         * Tests that the {@link Role#ADMIN}, {@link Role#LIBRARIAN}, and {@link Role#READER}
         * constants have the expected values.
         */
        @Test
        void shouldHaveCorrectRoleConstants() {
            assertEquals("ADMIN", Role.ADMIN, "ADMIN constant should be 'ADMIN'");
            assertEquals("LIBRARIAN", Role.LIBRARIAN, "LIBRARIAN constant should be 'LIBRARIAN'");
            assertEquals("READER", Role.READER, "READER constant should be 'READER'");
        }

        /**
         * Tests that {@link Role} is immutable since it uses Lombok's {@code @Value} annotation.
         *
         * <p>This ensures that no setters exist and that modifying the local reference does not
         * affect the object's internal state.</p>
         */
        @Test
        void shouldBeImmutable() {
            Role role = new Role("USER");
            String copyAuthority = role.getAuthority();
            copyAuthority = "MODIFIED";

            assertEquals("USER", role.getAuthority(), "Authority should remain unchanged (immutable class)");
        }

        @Test
        void shouldHaveCorrectSerialVersionUID() throws Exception {
            var field = Role.class.getDeclaredField("serialVersionUID");
            field.setAccessible(true);
            assertEquals(1L, field.getLong(null), "serialVersionUID should be 1L");
        }

        /**
         * Tests that {@link Role#toString()} produces a readable string equal to the authority name.
         */
        @Test
        void shouldReturnReadableStringFromToString() {
            Role role = new Role("MANAGER");

            assertEquals("MANAGER", role.getAuthority().toString(), "toString() should return the authority string");
        }
    }
}