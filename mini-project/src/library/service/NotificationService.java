package library.service;

import library.model.Member;

/** Contract for sending messages. Library depends on this interface, not on a concrete class. */
public interface NotificationService {
    void send(Member member, String message);
}
