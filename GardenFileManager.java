import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.Base64;

/**
 * Saves and loads garden data (garden_data.txt).
 *
 * Tab-separated lines, text fields in Base64:
 *   V = format version, D = day, K = Al-Kahf reflection, F = feeling, P = plant,
 *   G = gratitude, I = new knowledge, A = good deed, T = drafts
 */
public class GardenFileManager {

    /** Text typed in the input fields but not yet planted. */
    public static final class Drafts {
        public final String learned, deed, words;

        public Drafts(String learned, String deed, String words) {
            this.learned = learned;
            this.deed = deed;
            this.words = words;
        }

        public static Drafts empty() { return new Drafts("", "", ""); }
    }

    private final Path file;
    private boolean saveEnabled = true;
    private String lastSaved = "";

    public GardenFileManager() {
        this(Path.of(System.getProperty("user.home"), "MariamGarden", "garden_data.txt"));
    }

    public GardenFileManager(Path file) {
        this.file = file;
    }

    public Path file() { return file; }

    /** Folder for custom plant images, next to the data file. */
    public Path imagesDirectory() { return file.resolveSibling("images"); }

    /** False if the data file could not be read, so it is never overwritten. */
    public boolean isSaveEnabled() { return saveEnabled; }

    private static String pack(String text) {
        return Base64.getEncoder().encodeToString(text.getBytes(StandardCharsets.UTF_8));
    }

    private static String unpack(String text) {
        return new String(Base64.getDecoder().decode(text), StandardCharsets.UTF_8);
    }

    /**
     * Fills history from the file and returns the saved drafts.
     * If the file cannot be read, history is cleared and saving is disabled.
     */
    public Drafts load(GardenStructures.DayHistoryList history) {
        if (!Files.exists(file)) return Drafts.empty();
        Drafts drafts = Drafts.empty();
        try {
            GardenStructures.Day day = null;
            boolean versioned = false;
            for (String line : Files.readAllLines(file)) {
                String[] f = line.split("\t", -1);
                switch (f[0]) {
                    case "V" -> versioned = true;
                    case "D" -> {
                        day = new GardenStructures.Day(LocalDate.parse(f[1]));
                        day.mood = Integer.parseInt(f[2]);
                        String[] counts = f[3].split(",");
                        for (int i = 0; i < counts.length; i++) day.counts[i] = Integer.parseInt(counts[i]);
                        for (String task : f[4].split(",")) if (!task.isEmpty()) day.checked[Integer.parseInt(task)] = true;
                        day.rebuildPending();
                        history.insertSorted(day);
                    }
                    case "K" -> day.kahf = unpack(f[1]);
                    case "F" -> day.feeling = unpack(f[1]);
                    case "P" -> {
                        GardenStructures.Plant p = new GardenStructures.Plant(GardenStructures.Species.valueOf(f[3]), unpack(f[7]));
                        p.growth = Double.parseDouble(f[4]);
                        p.target = Double.parseDouble(f[5]);
                        day.plot.put(Integer.parseInt(f[1]), Integer.parseInt(f[2]), p);
                        if (Boolean.parseBoolean(f[6])) day.markDone(p.kind, p);
                    }
                    case "G" -> day.gratitudes.add(unpack(f[1]));
                    case "I" -> day.insights.add(unpack(f[1]));
                    case "A" -> day.deeds.add(unpack(f[1]));
                    case "T" -> drafts = new Drafts(unpack(f[1]), unpack(f[2]), unpack(f[3]));
                    default -> { }
                }
            }
            if (!versioned) drafts = upgrade(history, drafts);
        } catch (IOException | RuntimeException e) {
            saveEnabled = false;
            history.clear();
            return Drafts.empty();
        }
        return drafts;
    }

    /** Turns the notes stored on plants by the first file format into note lists. */
    private static Drafts upgrade(GardenStructures.DayHistoryList history, Drafts drafts) {
        String learned = drafts.learned, deed = drafts.deed;
        for (GardenStructures.DayNode node = history.first(); node != null; node = node.next()) {
            GardenStructures.Day day = node.day();
            for (int i = 0; i < GardenStructures.SIZE * GardenStructures.SIZE; i++) {
                GardenStructures.Plant p = day.plot.inPlantingOrder(i);
                if (p == null || p.note.isBlank() || p.note.equals(p.kind.habit)) continue;
                GardenStructures.NoteList list = switch (p.kind) {
                    case SUNFLOWER -> day.gratitudes;
                    case SAGE -> day.insights;
                    case ROSE_BUSH -> day.deeds;
                    default -> null;
                };
                if (list == null) continue;
                list.add(p.note.trim());
                // the input box held the same text, so don't leave it there as a draft
                if (p.note.equals(learned)) learned = "";
                if (p.note.equals(deed)) deed = "";
            }
        }
        return new Drafts(learned, deed, drafts.words);
    }

    private static void append(StringBuilder out, String tag, GardenStructures.NoteList notes) {
        for (GardenStructures.Note note = notes.first(); note != null; note = note.next())
            out.append(tag).append('\t').append(pack(note.text)).append('\n');
    }

    /**
     * Writes all days and drafts. Returns false only if writing fails.
     * Skips the write when nothing changed or saving is disabled.
     */
    public synchronized boolean save(GardenStructures.DayHistoryList history, Drafts drafts) {
        if (!saveEnabled) return true;
        StringBuilder out = new StringBuilder("V\t2\n");
        for (GardenStructures.DayNode node = history.first(); node != null; node = node.next()) {
            GardenStructures.Day day = node.day();
            StringBuilder counts = new StringBuilder(), checked = new StringBuilder();
            for (int i = 0; i < day.counts.length; i++) {
                if (i > 0) counts.append(',');
                counts.append(day.counts[i]);
            }
            for (int task = 0; task < day.checked.length; task++) {
                if (!day.checked[task]) continue;
                if (checked.length() > 0) checked.append(',');
                checked.append(task);
            }
            out.append(String.join("\t", "D", day.date.toString(), String.valueOf(day.mood),
                    counts.toString(), checked.toString())).append('\n');
            out.append("K\t").append(pack(day.kahf)).append('\n');
            out.append("F\t").append(pack(day.feeling)).append('\n');
            append(out, "G", day.gratitudes);
            append(out, "I", day.insights);
            append(out, "A", day.deeds);
            for (int r = 0; r < GardenStructures.SIZE; r++)
                for (int c = 0; c < GardenStructures.SIZE; c++) {
                    GardenStructures.Plant p = day.plot.get(r, c);
                    if (p == null) continue;
                    out.append(String.join("\t", "P", String.valueOf(r), String.valueOf(c), p.kind.name(),
                            String.valueOf(p.growth), String.valueOf(p.target),
                            String.valueOf(day.doneFor(p.kind) == p), pack(p.note))).append('\n');
                }
        }
        out.append(String.join("\t", "T", pack(drafts.learned), pack(drafts.deed), pack(drafts.words))).append('\n');
        String data = out.toString();
        if (data.equals(lastSaved)) return true;
        try {
            Files.createDirectories(file.getParent());
            Files.writeString(file, data);
            lastSaved = data;
            return true;
        } catch (IOException e) {
            lastSaved = "";
            return false;
        }
    }
}
