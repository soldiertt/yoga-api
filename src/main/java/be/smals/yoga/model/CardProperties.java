package be.smals.yoga.model;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.Period;

import lombok.Getter;
import lombok.Setter;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Component
@ConfigurationProperties(prefix = "cards")
@Getter
@Setter
public class CardProperties {

  private Card longCard = new Card();
  private Card shortCard = new Card();
  private Card mediumCard = new Card();

  @Getter
  @Setter
  public static class Card {
    private Float price;
    private Integer capacity;
    private Period validity;
    private LocalDate expiration;

    public LocalDateTime expirationTime() {
      return validity != null ? LocalDateTime.now().plus(validity) : expiration.atStartOfDay();
    }
  }
}
