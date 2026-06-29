package nl.davidstranders.democlaudecode1.config;

import nl.davidstranders.democlaudecode1.security.JwtService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.security.core.userdetails.User;
import org.springframework.stereotype.Component;

import java.util.Collections;

@Component
public class DevelopmentTokenLogger {

  private static final Logger log = LoggerFactory.getLogger(DevelopmentTokenLogger.class);

  private final JwtService jwtService;

  public DevelopmentTokenLogger(JwtService jwtService) {
    this.jwtService = jwtService;
  }

  @EventListener(ApplicationReadyEvent.class)
  public void logDevelopmentToken() {
    var userDetails = User.builder()
        .username("admin")
        .password("admin")
        .authorities(Collections.emptyList())
        .build();

    var token = jwtService.generateToken(userDetails);

    log.info("\n" +
        "═══════════════════════════════════════════════════════════════════════════════\n" +
        "  DEVELOPMENT JWT TOKEN (valid for 24 hours)\n" +
        "═══════════════════════════════════════════════════════════════════════════════\n" +
        "  Username: admin\n" +
        "  Password: admin\n" +
        "  \n" +
        "  Token:\n" +
        "  {}\n" +
        "  \n" +
        "  Usage:\n" +
        "  Authorization: Bearer <token>\n" +
        "  \n" +
        "  Or login at: POST http://localhost:8080/auth/login\n" +
        "  Body: {{\"username\":\"admin\",\"password\":\"admin\"}}\n" +
        "═══════════════════════════════════════════════════════════════════════════════",
        token
    );
  }

}
