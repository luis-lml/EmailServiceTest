package service;

import Model.User;

import java.io.IOException;

public final class UserCreator {

    private final TestDataProvider provider;

    public UserCreator(TestDataProvider provider) {
        this.provider = provider;
    }

    public User createValidUser() {
        return new User(
                provider.getTestData("username"),
                provider.getTestData("password")
        );
    }
}