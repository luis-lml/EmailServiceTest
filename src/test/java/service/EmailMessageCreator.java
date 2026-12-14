package service;

import Model.EmailMessage;

import java.util.UUID;

public class EmailMessageCreator {
    private EmailMessageCreator() {
    }

    public static EmailMessage createEmailMessage() {
        return new EmailMessage(
                "test@example.com",
                "Test Subject " + UUID.randomUUID(),
                "Test Body"
        );
    }
}
