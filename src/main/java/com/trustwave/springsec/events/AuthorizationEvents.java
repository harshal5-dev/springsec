package com.trustwave.springsec.events;

import org.springframework.context.event.EventListener;
import org.springframework.security.authorization.event.AuthorizationDeniedEvent;
import org.springframework.stereotype.Component;
import lombok.extern.slf4j.Slf4j;

@Component
@Slf4j
public class AuthorizationEvents {

  @EventListener
  public void onFailure(AuthorizationDeniedEvent<?> deniedEvent) {
    log.info("Authorization Failed for user : {} due to : {}",
        deniedEvent.getAuthentication().get().getName(),
        deniedEvent.getAuthorizationResult().toString());
  }
}
