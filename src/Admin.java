/** user who got in w/ the admin pw. only admins got kick/ban perms */
public class Admin extends User {

    public Admin(String name, String ip, String country) {
        super(name, ip, country);
    }

    public boolean isAdmin() {
        return true;
    }
}
