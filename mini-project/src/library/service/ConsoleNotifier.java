package library.service;

import library.model.Member;

public class ConsoleNotifier implements NotificationService {

    @Override
    public void send(Member member, String message) {
        System.out.println("  >> To " + member.getName() + ": " + message);
    }
}
