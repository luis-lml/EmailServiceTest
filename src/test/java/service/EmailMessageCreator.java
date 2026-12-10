package service;

import Model.EmailMessage;

public class EmailMessageCreator {
    private EmailMessageCreator() {
    }

    public static EmailMessage createEmailMessage() {
        return new EmailMessage(
                "test@example.com",
                "Test Subject",
                "Test Body"
        );
    }
}
