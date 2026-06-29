package nl.davidstranders.democlaudecode1.controller;

import io.micrometer.core.annotation.Timed;
import jakarta.validation.Valid;
import nl.davidstranders.democlaudecode1.dto.LoginRequest;
import nl.davidstranders.democlaudecode1.dto.TokenResponse;
import nl.davidstranders.democlaudecode1.security.JwtService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/auth")
public class AuthController {

  private final UserDetailsService userDetailsService;
  private final PasswordEncoder passwordEncoder;
  private final JwtService jwtService;
  private final long jwtExpiration;

  public AuthController(
      UserDetailsService userDetailsService,
      PasswordEncoder passwordEncoder,
      JwtService jwtService,
      @Value("${spring.security.jwt.expiration}") long jwtExpiration
  ) {
    this.userDetailsService = userDetailsService;
    this.passwordEncoder = passwordEncoder;
    this.jwtService = jwtService;
    this.jwtExpiration = jwtExpiration;
  }

  @PostMapping("/login")
  @Timed(value = "api.auth.login", description = "Time taken to authenticate and generate JWT token")
  public ResponseEntity<TokenResponse> login(@Valid @RequestBody LoginRequest request) {
    var userDetails = userDetailsService.loadUserByUsername(request.username());

    if (!passwordEncoder.matches(request.password(), userDetails.getPassword())) {
      throw new BadCredentialsException("Invalid username or password");
    }

    var token = jwtService.generateToken(userDetails);
    var response = new TokenResponse(token, jwtExpiration);

    return ResponseEntity.ok(response);
  }

}