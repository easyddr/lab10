import java.util.Locale;
import java.util.UUID;

class SkiPass {
    final String id = UUID.randomUUID().toString().substring(0, 8).toUpperCase(Locale.ROOT);
    final PassType type;
    int rides;
    boolean blocked;
    SkiPass(PassType type) { this.type = type; this.rides = type.rides; }
}