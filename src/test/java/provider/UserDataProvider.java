package provider;

import org.testng.annotations.DataProvider;
import service.TestDataProvider;
import service.TestDataReader;
import service.UserCreator;

import java.io.IOException;

public final class UserDataProvider {

    private UserDataProvider() {
    }

    @DataProvider(name = "validUsers")
    public static Object[][] validUsers() throws IOException {
        TestDataProvider provider = new TestDataReader();
        UserCreator userCreator = new UserCreator(provider);

        return new Object[][] {
                { userCreator.createValidUser() }
        };
    }
}