package be.smals.yoga.controller;

import be.smals.yoga.entity.UserCard;
import be.smals.yoga.entity.YogaUser;
import be.smals.yoga.model.CardProperties;
import be.smals.yoga.service.*;
import jakarta.mail.MessagingException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import static be.smals.yoga.model.MailText.*;
import static be.smals.yoga.model.Settings.ADMIN_EMAIL;

@RestController
@RequestMapping("/private/cards")
@RequiredArgsConstructor
public class PrivateCardApi {

  private final DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd-MM-yyyy");
  private final UserCardService userCardService;
  private final UserService userService;
  private final MailService mailService;
  private final CardProperties cardProperties;

  @PostMapping("/long")
  public UserCard createLong() throws MessagingException {
    return saveCard(cardProperties.getLongCard());
  }

  @PostMapping("/short")
  public UserCard createShort() throws MessagingException {
    return saveCard(cardProperties.getShortCard());
  }

  @PostMapping("/medium")
  public UserCard createMedium() throws MessagingException {
    return saveCard(cardProperties.getMediumCard());
  }

  private UserCard saveCard(final CardProperties.Card card) throws MessagingException {
    final YogaUser user = userService.findByUserId(userId());
    final LocalDateTime expirationTime = card.expirationTime();
    final Float cardPrice = card.getPrice();
    final Integer capacity = card.getCapacity();
    final var newCard = new UserCard(cardPrice, expirationTime, capacity, user);
    mailService.sendSimpleMessage(user.getEmail(), SUBJECT_USER_CARD_REQUEST,
        String.format(BODY_USER_CARD_REQUEST, capacity, cardPrice, expirationTime.format(formatter)));
    mailService.sendSimpleMessage(ADMIN_EMAIL, SUBJECT_ADMIN_CARD_REQUEST, BODY_ADMIN_CARD_REQUEST);
    user.getCards().add(newCard);
    userService.save(user);
    return Sanitizer.forPrivateCard(userCardService.save(newCard));
  }

  private static String userId() {
    final var authentication = SecurityContextHolder.getContext().getAuthentication();
    return authentication.getName();
  }
}
