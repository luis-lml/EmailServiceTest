package Model;

public record User(String username, String password) {

    @Override
    public String toString() {
        return "valid-user";
    }
}
