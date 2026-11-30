import java.io.IOException;
import java.util.*;
import java.util.logging.*;

public class SkiPassApp {
    private static final Logger LOG = Logger.getLogger(SkiPassApp.class.getName());
    private static final Map<String, SkiPass> passes = new LinkedHashMap<>();
    private static Locale locale = Locale.forLanguageTag("uk");
    private static ResourceBundle msg;

    public static void main(String[] args) {
        setupLogger();
        loadBundle();
        LOG.info("Application started");
        try (Scanner in = new Scanner(System.in)) {
            boolean run = true;
            while (run) {
                menu();
                String choice = in.nextLine().trim();
                switch (choice) {
                    case "1" -> issue(in);
                    case "2" -> scan(in);
                    case "3" -> block(in);
                    case "4" -> list();
                    case "5" -> stats();
                    case "6" -> byType();
                    case "7" -> language(in);
                    case "0" -> run = false;
                    default -> { LOG.warning("Invalid menu option: " + choice); System.out.println(msg.getString("invalid")); }
                }
                System.out.println();
            }
        }
        LOG.info("Application stopped");
    }

    private static void setupLogger() {
        try {
            Logger root = Logger.getLogger("");
            root.setLevel(Level.ALL);
            ConsoleHandler console = new ConsoleHandler();
            console.setLevel(Level.WARNING);
            console.setFormatter(new SimpleFormatter());
            root.addHandler(console);
            FileHandler file = new FileHandler("skypass.log", true);
            file.setLevel(Level.INFO);
            file.setFormatter(new SimpleFormatter());
            root.addHandler(file);
            LOG.setLevel(Level.ALL);
            LOG.fine("FINE: this message is filtered by both handlers");
        } catch (IOException e) {
            System.err.println("Logger setup error: " + e.getMessage());
        }
    }

    private static void loadBundle() {
        msg = ResourceBundle.getBundle("location.messages", locale);
    }

    private static void menu() {
        System.out.println(msg.getString("title"));
        String[] keys = {"issue","scan","block","all","total","types","language","exit"};
        for (int i=0;i<keys.length;i++) System.out.println((i+1)+ " - " + msg.getString(keys[i]));
        System.out.print(msg.getString("choice"));
    }

    private static void issue(Scanner in) {
        PassType[] types = PassType.values();
        for (int i=0;i<types.length;i++)
            System.out.println((i+1)+" - "+msg.getString("type."+types[i].name()));
        System.out.print(msg.getString("typePrompt"));
        int n = number(in);
        if (n<1 || n>types.length) { LOG.warning("Invalid pass type"); System.out.println(msg.getString("invalid")); return; }
        SkiPass p = new SkiPass(types[n-1]);
        passes.put(p.id,p);
        LOG.info("Issued pass "+p.id+" type "+p.type);
        System.out.println(msg.getString("created")+p.id);
    }

    private static void scan(Scanner in) {
        System.out.print(msg.getString("idPrompt"));
        String id=in.nextLine().trim().toUpperCase(Locale.ROOT);
        SkiPass p=passes.get(id);
        if (p==null) { LOG.warning("Unknown pass "+id); System.out.println(msg.getString("missing")); }
        else if (p.blocked) { LOG.warning("Blocked pass scan "+id); System.out.println(msg.getString("blocked")); }
        else if (p.rides==0) { LOG.warning("No rides left "+id); System.out.println(msg.getString("empty")); }
        else {
            if (p.rides>0) p.rides--;
            LOG.info("Pass accepted "+id);
            System.out.println(msg.getString("accepted"));
        }
    }

    private static void block(Scanner in) {
        System.out.print(msg.getString("idPrompt"));
        String id=in.nextLine().trim().toUpperCase(Locale.ROOT);
        SkiPass p=passes.get(id);
        if (p==null) { LOG.warning("Cannot block missing pass "+id); System.out.println(msg.getString("missing")); }
        else { p.blocked=true; LOG.warning("Pass blocked "+id); System.out.println(msg.getString("blockDone")); }
    }

    private static void list() {
        if (passes.isEmpty()) { System.out.println(msg.getString("emptyList")); return; }
        for (SkiPass p:passes.values())
            System.out.println(p.id+" | "+msg.getString("type."+p.type.name())+" | "+
                    (p.rides<0?msg.getString("unlimited"):p.rides)+" | "+
                    (p.blocked?msg.getString("blockedStatus"):msg.getString("activeStatus")));
    }

    private static void stats() {
        long blocked=passes.values().stream().filter(p->p.blocked).count();
        System.out.println(msg.getString("total")+passes.size());
        System.out.println(msg.getString("blockedCount")+blocked);
        System.out.println(msg.getString("activeCount")+(passes.size()-blocked));
    }

    private static void byType() {
        for (PassType t:PassType.values()) {
            long count=passes.values().stream().filter(p->p.type==t).count();
            System.out.println(msg.getString("type."+t.name())+": "+count);
        }
    }

    private static void language(Scanner in) {
        System.out.println("1 - Українська\\n2 - English\\n3 - Polski");
        System.out.print(msg.getString("choice"));
        switch(in.nextLine().trim()) {
            case "1" -> locale=Locale.forLanguageTag("uk");
            case "2" -> locale=Locale.ENGLISH;
            case "3" -> locale=Locale.forLanguageTag("pl");
            default -> { LOG.warning("Invalid language selection"); System.out.println(msg.getString("invalid")); return; }
        }
        loadBundle();
        LOG.info("Language changed to "+locale);
        System.out.println(msg.getString("languageChanged"));
    }

    private static int number(Scanner in) {
        try { return Integer.parseInt(in.nextLine().trim()); }
        catch(NumberFormatException e) { LOG.warning("Expected integer input"); return -1; }
    }
}