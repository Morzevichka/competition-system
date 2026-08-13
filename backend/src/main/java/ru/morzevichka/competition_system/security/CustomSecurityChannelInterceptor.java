package ru.morzevichka.competition_system.security;

import org.jspecify.annotations.Nullable;
import org.springframework.messaging.Message;
import org.springframework.messaging.MessageChannel;
import org.springframework.messaging.simp.stomp.StompCommand;
import org.springframework.messaging.simp.stomp.StompHeaderAccessor;
import org.springframework.messaging.support.ChannelInterceptor;
import org.springframework.messaging.support.MessageHeaderAccessor;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authorization.AuthorizationDecision;
import org.springframework.security.authorization.AuthorizationEventPublisher;
import org.springframework.security.authorization.AuthorizationResult;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.context.SecurityContextHolderStrategy;
import org.springframework.stereotype.Component;
import ru.morzevichka.competition_system.model.UserRole;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.function.Supplier;

@Component
public class CustomSecurityChannelInterceptor implements ChannelInterceptor {

    private final SecurityContextHolderStrategy strategy =
            SecurityContextHolder.getContextHolderStrategy();

    private AuthorizationEventPublisher eventPublisher = new NoopAuthorizationEventPublisher();

    private final static String ADMIN = UserRole.ADMIN.name();
    private final static String JUDGE = UserRole.JUDGE.name();

    private final static String PUBLIC_TOPIC = "/topic/competition/.*/public";
    private final static String JUDGE_TOPIC = "/topic/competition/.*/judge";
    private final static String ADMIN_TOPIC = "/topic/competition/.*/admin";

    private final static String ADMIN_APP = "/app/admin";
    private final static String JUDGE_APP = "/app/judge";

    @Override
    public @Nullable Message<?> preSend(Message<?> message, MessageChannel channel) {
        StompHeaderAccessor accessor = MessageHeaderAccessor.getAccessor(
                message,
                StompHeaderAccessor.class
        );

        if (accessor == null) {
            return message;
        }

        Supplier<Authentication> authentication = () ->
                strategy.getContext().getAuthentication();

        AuthorizationResult result = checkAuthorization(authentication.get(), accessor);

        eventPublisher.publishAuthorizationEvent(authentication, message, result);

        if (!result.isGranted()) {
            throw new AccessDeniedException("Access Denied");
        }

        return message;
    }

    private AuthorizationResult checkAuthorization(Authentication authentication, StompHeaderAccessor accessor) {
        StompCommand command = accessor.getCommand();
        String destination = accessor.getDestination();

        if (command == StompCommand.CONNECT || command == StompCommand.DISCONNECT) {
            return new AuthorizationDecision(true);
        }

        if (command == StompCommand.SUBSCRIBE) {

            if (destination == null)  {
                return new AuthorizationDecision(false);
            }

            if (destination.matches(PUBLIC_TOPIC)) {
                return new AuthorizationDecision(true);
            }
        }

        if (authentication == null || !authentication.isAuthenticated()) {
            return new AuthorizationDecision(false);
        }

        if (command == StompCommand.SUBSCRIBE) {
            if (destination.matches(JUDGE_TOPIC)) {
                return hasAuthority(authentication, ADMIN, JUDGE);
            }

            if (destination.matches(ADMIN_TOPIC)) {
                return hasAuthority(authentication, ADMIN);
            }
        }

        if (command == StompCommand.SEND) {
            if (destination == null) {
                return new AuthorizationDecision(false);
            }

            if (destination.startsWith(JUDGE_APP)) {
                return hasAuthority(authentication, ADMIN, JUDGE);
            }

            if (destination.startsWith(ADMIN_APP)) {
                return hasAuthority(authentication, ADMIN);
            }
        }

        return new AuthorizationDecision(false);
    }


    public void setAuthorizationEventPublisher(AuthorizationEventPublisher publisher) {
        this.eventPublisher = publisher;
    }

    private AuthorizationResult hasAuthority(Authentication authentication, String... authorities) {
        return Authentications.hasAuthority(authentication, authorities)
                ? new AuthorizationDecision(true)
                : new AuthorizationDecision(false);
    }

    private static class NoopAuthorizationEventPublisher implements AuthorizationEventPublisher {

        @Override
        public <T> void publishAuthorizationEvent(Supplier<Authentication> authentication, T object, @Nullable AuthorizationResult result) {

        }
    }
}