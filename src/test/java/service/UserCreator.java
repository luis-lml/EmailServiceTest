package service;

import Model.User;

import java.io.IOException;

public final class UserCreator {

    private UserCreator() {
    }

    public static User createValidUser() throws IOException {
        TestDataReader reader = new TestDataReader();

        return new User(
                reader.getTestData("username"),
                reader.getTestData("password")
        );
    }
}