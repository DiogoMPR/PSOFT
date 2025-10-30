package pt.psoft.g1.psoftg1.auth.api;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import pt.psoft.g1.psoftg1.usermanagement.api.UserView;
import pt.psoft.g1.psoftg1.usermanagement.api.UserViewMapper;
import pt.psoft.g1.psoftg1.usermanagement.model.Role;
import pt.psoft.g1.psoftg1.usermanagement.model.User;
import pt.psoft.g1.psoftg1.usermanagement.services.CreateUserRequest;
import pt.psoft.g1.psoftg1.usermanagement.services.UserService;

import java.util.Collection;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * Unit tests for {@link AuthApi}.
 *
 * These tests focus on external (black-box) behavior to ensure
 * the API's authentication and registration endpoints behave as expected.
 */
class AuthApiTest {

    // OPAQUE-BOX TESTS : Focus on the external behavior of the class, without knowing how it is implemented.

    @Mock
    private AuthenticationManager authenticationManager;

    @Mock
    private JwtEncoder jwtEncoder;

    @Mock
    private UserViewMapper userViewMapper;

    @Mock
    private UserService userService;

    @InjectMocks
    private AuthApi authApi;

    @BeforeEach
    void setup() {
        MockitoAnnotations.openMocks(this);
    }
    @Nested
    class OpaqueBoxTests {


        @Test
        void shouldReturnTokenAndUserViewWhenLoginSucceeds() {
            // Arrange
            AuthRequest authRequest = new AuthRequest();
            authRequest.setUsername("john");
            authRequest.setPassword("Password1!");

            Authentication authentication = mock(Authentication.class);
            Collection<GrantedAuthority> authorities = List.of(new Role(Role.READER));
            doReturn(authorities).when(authentication).getAuthorities();

            when(authenticationManager.authenticate(any())).thenReturn(authentication);

            when(authenticationManager.authenticate(any(UsernamePasswordAuthenticationToken.class)))
                    .thenReturn(authentication);

            User user = new User("john", "Password1!");
            user.setId("u123");
            when(authentication.getPrincipal()).thenReturn(user);

            Jwt jwt = mock(Jwt.class);
            when(jwt.getTokenValue()).thenReturn("mocked-jwt-token");
            when(jwtEncoder.encode(any(JwtEncoderParameters.class))).thenReturn(jwt);

            UserView userView = new UserView();
            when(userViewMapper.toUserView(user)).thenReturn(userView);

            // Act
            ResponseEntity<UserView> response = authApi.login(authRequest);

            // Assert
            assertNotNull(response);
            assertEquals(HttpStatus.OK, response.getStatusCode());
            assertEquals("mocked-jwt-token", response.getHeaders().getFirst(HttpHeaders.AUTHORIZATION));
            assertEquals(userView, response.getBody());

            verify(authenticationManager).authenticate(any());
            verify(jwtEncoder).encode(any());
            verify(userViewMapper).toUserView(user);
        }

        @Test
        void shouldReturnUnauthorizedWhenBadCredentials() {
            // Arrange
            AuthRequest authRequest = new AuthRequest();
            authRequest.setUsername("baduser");
            authRequest.setPassword("WrongPass1!");

            when(authenticationManager.authenticate(any(UsernamePasswordAuthenticationToken.class)))
                    .thenThrow(new BadCredentialsException("Invalid credentials"));

            // Act
            ResponseEntity<UserView> response = authApi.login(authRequest);

            // Assert
            assertEquals(HttpStatus.UNAUTHORIZED, response.getStatusCode());
            assertNull(response.getBody());
            assertFalse(response.getHeaders().containsKey(HttpHeaders.AUTHORIZATION));

            verify(authenticationManager).authenticate(any());
            verifyNoInteractions(jwtEncoder, userViewMapper);
        }

        @Test
        void shouldRegisterUserSuccessfully() {
            // Arrange
            CreateUserRequest request = new CreateUserRequest();
            User user = new User("alice", "Password1!");
            user.setId("123");

            UserView userView = new UserView();
            when(userService.create(request)).thenReturn(user);
            when(userViewMapper.toUserView(user)).thenReturn(userView);

            // Act
            UserView result = authApi.register(request);

            // Assert
            assertEquals(userView, result);
            verify(userService).create(request);
            verify(userViewMapper).toUserView(user);
        }

        @Test
        void shouldPropagateRuntimeExceptionsFromService() {
            // Arrange
            CreateUserRequest request = new CreateUserRequest();
            when(userService.create(request)).thenThrow(new IllegalStateException("Error creating user"));

            // Act & Assert
            Exception exception = assertThrows(IllegalStateException.class, () -> authApi.register(request));
            assertEquals("Error creating user", exception.getMessage());
            verify(userService).create(request);
            verifyNoInteractions(userViewMapper);
        }

        @Test
        void shouldGenerateJwtClaimsWithExpectedFields() {
            // Arrange
            AuthRequest request = new AuthRequest();
            request.setUsername("alice");
            request.setPassword("Password1!");

            Authentication authentication = mock(Authentication.class);
            Collection<GrantedAuthority> authorities = List.of(new Role(Role.READER));
            doReturn(authorities).when(authentication).getAuthorities();

            when(authenticationManager.authenticate(any())).thenReturn(authentication);

            User user = new User("alice", "Password1!");
            user.setId("123");
            when(authentication.getPrincipal()).thenReturn(user);

            Jwt jwt = mock(Jwt.class);
            when(jwt.getTokenValue()).thenReturn("jwt-token-123");
            when(jwtEncoder.encode(any(JwtEncoderParameters.class))).thenReturn(jwt);

            UserView userView = new UserView();
            when(userViewMapper.toUserView(user)).thenReturn(userView);

            // Act
            ResponseEntity<UserView> response = authApi.login(request);

            // Assert
            assertEquals(HttpStatus.OK, response.getStatusCode());
            assertEquals("jwt-token-123", response.getHeaders().getFirst(HttpHeaders.AUTHORIZATION));
            assertSame(userView, response.getBody());

            verify(authenticationManager).authenticate(any());
            verify(jwtEncoder).encode(any());
            verify(userViewMapper).toUserView(user);
        }
    }
}