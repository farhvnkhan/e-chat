import java.net.URL;
import java.net.URLConnection;
import java.util.Scanner;

/** checks what country an ip is from using the free ip-api.com api */
public class CountryLookup {

    public static String find(String ip) {
        try {
            URLConnection connection = new URL("http://ip-api.com/json/" + ip + "?fields=country").openConnection();
            connection.setConnectTimeout(3000);   // 3 sec max timeout, aint waiting forever
            connection.setReadTimeout(3000);
            String json = new Scanner(connection.getInputStream(), "UTF-8").useDelimiter("\\A").next();
            return json.split("\"")[3];   // grabs Pakistan from {"country":"Pakistan"}
        } catch (Exception e) {
            return "Unknown";   // no wifi, api down, or localhost ip like 127.0.0.1 (api just gives {})
        }
    }
}
