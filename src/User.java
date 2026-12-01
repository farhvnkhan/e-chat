/** just a user in the chat */
public class User {
    private String name;
    private String ip;
    private String country;

    public User(String name, String ip, String country) {
        this.name = name;
        this.ip = ip;
        this.country = country;
    }

    public String getName() {
        return name;
    }

    public String getIp() {
        return ip;
    }

    public String getCountry() {
        return country;
    }

    public boolean isAdmin() {
        return false;
    }
}
