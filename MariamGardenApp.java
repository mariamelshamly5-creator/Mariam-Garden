import javax.swing.*;
import javax.swing.Timer;
import java.awt.*;
import java.awt.event.*;
import java.awt.geom.*;
import java.awt.image.BufferedImage;
import javax.imageio.ImageIO;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Random;

/**
 * حديقة مريم - Swing user interface.
 */
public class MariamGardenApp extends JFrame {
    static final Color PAPER = new Color(0xF5F2EA), INK = new Color(0x39453D), SOFT = new Color(0x8B9289),
            GREEN = new Color(0x6D8A6C), MINT = new Color(0xE8ECE2), GOLD = new Color(0xC8A454), ROSE = new Color(0xB06A72),
            BLUE = new Color(0x7195AE), PURPLE = new Color(0x9083A8), LEAF = new Color(0x3F9B6C), DARK = new Color(0x256B4E);
    static final int SIZE = GardenStructures.SIZE, MILESTONE = 7;
    static final String[] MOODS = {"هادية", "مبسوطة", "ممتنة", "تعبانة"};
    static final int[][] SKIES = {{0xC9DCE0, 0xF6F1E2}, {0xEFD3C2, 0xF8F0DF}, {0xE9D9AE, 0xF8F4E4}, {0xCBC8D8, 0xEEE8E4}};

    // Species shortcuts
    static final GardenStructures.Species PALM = GardenStructures.Species.PALM, OLIVE = GardenStructures.Species.OLIVE,
            LOTUS = GardenStructures.Species.LOTUS, SAGE = GardenStructures.Species.SAGE,
            ROSE_BUSH = GardenStructures.Species.ROSE_BUSH, JASMINE = GardenStructures.Species.JASMINE,
            SUNFLOWER = GardenStructures.Species.SUNFLOWER, PEARL = GardenStructures.Species.PEARL;

    static final String[] TASKS = {"ورد الكُتّاب وتثبيت الحفظ", "الفجر", "الظهر", "العصر", "المغرب", "العشاء",
            "أذكار الصباح", "أذكار المساء", "بصيرة وعلم جديد", "أثر طيب وجبر خاطر", "قراءة سورة الكهف"};
    static final GardenStructures.Species[] KINDS = {PALM, OLIVE, OLIVE, OLIVE, OLIVE, OLIVE,
            LOTUS, LOTUS, SAGE, ROSE_BUSH, JASMINE};

    private static final String[] NAMES = {"الصلاة الإبراهيمية", "الصلاة التفريجية (لتفريج الكروب)", "صيغة الرزق والبركة",
            "صيغة الفهم والعلم (صلاة الفاتح)", "صيغة الفهم والعلم (صلاة نور الأنوار)", "صيغة مضاعفة الأجر"};
    private static final String[] TEXTS = {
            "اللهم صلِّ على محمد وعلى آل محمد، كما صليت على إبراهيم وعلى آل إبراهيم، إنك حميد مجيد، اللهم بارك على محمد وعلى آل محمد، كما باركت على إبراهيم وعلى آل إبراهيم، إنك حميد مجيد",
            "اللهم صلِّ صلاة كاملة، وسلِّم سلامًا تامًا على نبيٍّ تنحلُّ به العُقَد، وتنفرج به الكُرَب، وتُقضى به الحوائج، وتُنال به الرغائب وحسن الخواتيم، ويُستسقى الغمام بوجهه الكريم، وعلى آله",
            "اللهم صلِّ على سيدنا محمد صلاةً تُوسِّع بها علينا الأرزاق، وتُحسِّن بها لنا الأخلاق، وعلى آله وصحبه وسلم",
            "اللهم صلِّ على سيدنا محمد الفاتح لما أُغلق، والخاتم لما سبق، ناصر الحق بالحق، والهادي إلى صراطك المستقيم، وعلى آله حق قدره ومقداره العظيم",
            "اللهم صلِّ وسلم وبارك على سيدنا محمد نور الأنوار، وسر الأسرار، وترياق الأغيار، ومفتاح باب اليسار، سيدنا محمد المختار، وآله الأطهار، وأصحابه الأخيار، عدد نعم الله وإفضاله",
            "اللهم صلِّ على محمد وعلى آل محمد، عدد خلقك، ورضا نفسك، وزنة عرشك، ومداد كلماتك"};
    private static final String[] PRAISE = {"الله يتقبل منك يا مريم", "خطوة صغيرة، وأثرها باقي",
            "جنينتك كبرت بيكي", "على مهلك، كل زرعة محسوبة", "ربنا يبارك في وقتك"};

    // Data structures and file manager
    private final GardenStructures.DayHistoryList history = new GardenStructures.DayHistoryList();
    private final GardenStructures.UndoStack undo = new GardenStructures.UndoStack();
    private final GardenFileManager files = new GardenFileManager();

    // UI components
    private final List<Row> rows = new ArrayList<>();
    private final List<Btn> moodButtons = new ArrayList<>();
    private final Garden garden = new Garden();
    private final JComboBox<String> formula = new JComboBox<>(NAMES);
    private final Tap tap = new Tap();
    private final Hint learned = new Hint("إيه الفكرة أو المعلومة اللي نورت عقلك النهاردة؟", 2),
            deed = new Hint("موقف حلو، صلة رحم، أو مساعدة أسعدتِ بيها حد النهاردة...", 2),
            reflection = new Hint("إيه المعنى الجديد أو الآية اللي لمست قلبك في سورة الكهف النهاردة؟", 2);
    private final JPanel gratitudeCards = column(), insightCards = column(), deedCards = column();
    private JComponent learnedEntry, deedEntry;
    private GardenStructures.Day shown;
    private boolean loading;
    private int praised;
    private final Hint feeling = new Hint("حاسة بإيه؟ اكتبيه بكلامك، أو سيبيه فاضي", 1);
    private final Row friday = new Row(10);
    private final JLabel status = text("كل زرعة هنا وراها حكاية، المسيها", 14, SOFT);

    private final Hint words = new Hint("الحمد لله على نعمة...", 4);
    private final boolean demo;
    private LocalDate todayDate = LocalDate.now();

    public MariamGardenApp(boolean demo) {
        super("حديقة مريم");
        this.demo = demo;
        if (demo) seedDemo();
        else {
            GardenFileManager.Drafts drafts = files.load(history);
            if (!files.isSaveEnabled())
                JOptionPane.showMessageDialog(null, "مقدرتش أقرا ملف الجنينة، ومش هكتب فوقه:\n" + files.file()
                        + "\nأي حاجة هتعمليها دلوقتي مش هتتحفظ.");
            learned.setText(drafts.learned);
            deed.setText(drafts.deed);
            words.setText(drafts.words);
            openToday();
        }

        JPanel root = panel(new BorderLayout(20, 0));
        root.setOpaque(true);
        root.setBackground(PAPER);
        root.setBorder(BorderFactory.createEmptyBorder(20, 20, 16, 20));
        JPanel main = panel(new BorderLayout(0, 12));
        main.add(new Header(), BorderLayout.NORTH);
        main.add(garden);
        main.add(bottom(), BorderLayout.SOUTH);
        root.add(main);
        root.add(side(), BorderLayout.EAST);
        setContentPane(root);
        bind(feeling, text -> shown.feeling = text);
        reflection.getDocument().addDocumentListener(new javax.swing.event.DocumentListener() {
            private void keep() { if (shown != null && shown.date.equals(todayDate)) shown.kahf = reflection.getText(); }
            @Override public void insertUpdate(javax.swing.event.DocumentEvent e) { keep(); }
            @Override public void removeUpdate(javax.swing.event.DocumentEvent e) { keep(); }
            @Override public void changedUpdate(javax.swing.event.DocumentEvent e) { keep(); }
        });
        sync();
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(1240, 830);
        setMinimumSize(new Dimension(1120, 760));
        setLocationRelativeTo(null);
        new Timer(30, e -> {
            if (!LocalDate.now().equals(todayDate)) { // new day started while the app is open
                todayDate = LocalDate.now();
                undo.clear();
                openToday();
                sync();
            }
            garden.tick();
            friday.repaint();
        }).start();
        addWindowListener(new WindowAdapter() {
            @Override public void windowClosing(WindowEvent e) { save(); }
        });
    }

    private GardenStructures.Day cur() { return history.current(); }

    private void seedDemo() {
        for (int i = 0; i < 3; i++) history.insertSorted(new GardenStructures.Day(LocalDate.now().minusDays(2 - i)));
        int[][] dummy = {{0, 1, 2, 3, 8}, {0, 1, 2, 3, 4, 5, 6, 7, 9, 10}, {1, 2, 6, 9}};
        int d = 0;
        for (GardenStructures.DayNode node = history.first(); node != null; node = node.next(), d++) {
            GardenStructures.Day day = node.day();
            for (int task : dummy[d]) set(day, task, true, "");
            addGratitude(day, "ممتنة لأهلي ولصحتي");
            if (d == 0) addNote(day, 8, "الاستمرار على القليل أحب إلى الله من الكثير المنقطع");
            else addNote(day, 9, "كلمت جدتي واطمنت عليها");
            if (d == 2) {
                addNote(day, 9, "ساعدت زميلتي في المذاكرة لحد ما فهمت الدرس كله");
                addGratitude(day, "الحمد لله على يوم هادي وكوباية شاي مع ماما");
            }
            plant(day, PEARL, TEXTS[0]);
            day.counts[0] = d < 2 ? 7 : 12;
            day.mood = new int[]{3, 2, 0}[d];
            if (d < 2)
                for (int r = 0; r < SIZE; r++)
                    for (int c = 0; c < SIZE; c++) {
                        GardenStructures.Plant p = day.plot.get(r, c);
                        if (p != null) p.growth = p.target;
                    }
        }
        history.moveTo(todayDate);
    }

    private void openToday() {
        if (history.find(todayDate) == null) history.insertSorted(new GardenStructures.Day(todayDate));
        history.moveTo(todayDate);
    }

    private GardenFileManager.Drafts drafts() {
        return new GardenFileManager.Drafts(learned.getText(), deed.getText(), words.getText());
    }

    private void save() {
        if (demo) return;
        if (!files.save(history, drafts())) status.setText("الحفظ ما نجحش، هنجرب تاني");
    }

    /** Plants in the first free cell, or returns null if the garden is full. */
    private GardenStructures.Plant plant(GardenStructures.Day day, GardenStructures.Species s, String words) {
        GardenStructures.Plant p = new GardenStructures.Plant(s, words);
        if (day.plot.plant(p)) return p;
        status.setText("الجنينة مليانة ورد، الحمد لله");
        return null;
    }

    /** Checks or unchecks a task. Tasks of the same kind share one plant. */
    private void set(GardenStructures.Day day, int task, boolean on, String words) {
        GardenStructures.Species kind = KINDS[task];
        day.checked[task] = on;
        day.rebuildPending();
        int total = 0, count = 0;
        for (int i = 0; i < KINDS.length; i++)
            if (KINDS[i] == kind) { total++; if (day.checked[i]) count++; }
        GardenStructures.Plant p = day.doneFor(kind);
        if (count == 0) { day.plot.remove(p); day.unmarkDone(kind); return; }
        if (p == null) {
            p = plant(day, kind, words.isBlank() ? kind.habit : words.trim());
            if (p == null) return;
            day.markDone(kind, p);
        }
        p.target = 1 + 2.0 * count / total + 0.1 * Math.max(0, Math.min(5, notesFor(day, kind) - 1));
    }

    /** Extra notes make the rosemary and rose plants grow a little more. */
    private int notesFor(GardenStructures.Day day, GardenStructures.Species kind) {
        return kind == SAGE ? day.insights.size() : kind == ROSE_BUSH ? day.deeds.size() : 0;
    }

    /** Saves a gratitude note, plants its sunflower and returns the undo step. */
    private Runnable addGratitude(GardenStructures.Day day, String words) {
        GardenStructures.Note note = day.gratitudes.add(words);
        GardenStructures.Plant p = plant(day, SUNFLOWER, words);
        return () -> { day.gratitudes.remove(note); day.plot.remove(p); };
    }

    /** Saves a note for task 8 or 9, ticks the task and returns the undo step. */
    private Runnable addNote(GardenStructures.Day day, int task, String words) {
        GardenStructures.NoteList notes = task == 8 ? day.insights : day.deeds;
        boolean wasChecked = day.checked[task];
        GardenStructures.Note note = notes.add(words);
        set(day, task, true, "");
        return () -> { notes.remove(note); set(day, task, wasChecked, ""); };
    }

    private boolean today() {
        if (cur().date.equals(todayDate)) return true;
        status.setText("اليوم ده بقى ذكرى حلوة، ارجعي للنهارده وازرعي");
        return false;
    }

    private static JScrollPane scroll(JComponent c, int height) {
        if (c instanceof JTextArea a) a.setRows(0);
        JScrollPane pane = new JScrollPane(c);
        pane.setBorder(BorderFactory.createEmptyBorder());
        pane.setPreferredSize(new Dimension(340, height));
        return pane;
    }

    private JComponent side() {
        CardLayout pages = new CardLayout();
        JPanel body = panel(pages);
        JPanel tabs = panel(new GridLayout(1, 3, 6, 0));
        boolean isFriday = todayDate.getDayOfWeek() == DayOfWeek.FRIDAY;
        boolean star = isFriday && font(Font.BOLD, 14).canDisplay('★');
        String[] titles = {"عاداتي", star ? "★ ركن الجمعة" : "ركن الجمعة", "الامتنان"};
        Color[] idle = {MINT, new Color(isFriday ? 0xF6C453 : 0xFCEBB6), MINT};
        Color[] active = {GREEN, new Color(0xB57A0E), GREEN};
        Btn[] buttons = new Btn[3];
        for (int i = 2; i >= 0; i--) {
            int tab = i;
            buttons[i] = new Btn(titles[i], i == 0 ? active[i] : idle[i], i == 0 ? Color.WHITE : INK, e -> {
                pages.show(body, titles[tab]);
                for (int j = 0; j < 3; j++) buttons[j].colors(j == tab ? active[j] : idle[j], j == tab ? Color.WHITE : INK);
            });
            tabs.add(buttons[i]);
        }

        Column list = new Column();
        put(list, new Row(0));
        put(list, text("صلواتي الخمس • نور واستقامة ليومي", 13, SOFT));
        put(list, chips(1, 5));
        put(list, text("حصن الصباح والمساء • طمأنينة القلب", 13, SOFT));
        put(list, chips(6, 2));
        put(list, new Row(8));
        learnedEntry = entry(learned, 8);
        put(list, learnedEntry);
        list.add(insightCards);
        put(list, new Row(9));
        deedEntry = entry(deed, 9);
        put(list, deedEntry);
        list.add(deedCards);
        body.add(cardScroll(list), titles[0]);

        // Friday corner: Surah Al-Kahf and salawat
        JPanel corner = panel(null);
        corner.setLayout(new BoxLayout(corner, BoxLayout.Y_AXIS));
        put(corner, friday);
        put(corner, scroll(reflection, 62));
        put(corner, new Btn("احفظي خاطرتك وازرعي النور", new Color(0xF6C453), INK, e -> {
            if (!today()) return;
            GardenStructures.Day day = cur();
            if (reflection.getText().isBlank()) { status.setText("اكتبي اللي لمس قلبك، ولو سطر واحد"); return; }
            if (!day.checked[10]) {
                set(day, 10, true, "");
                undo.push(() -> set(day, 10, false, ""));
            }
            status.setText("خاطرتك محفوظة، ونورها في جنينتك");
            sync();
        }));
        put(corner, text("مجلس الصلاة على النبي ﷺ", 16, new Color(0x8A5A00)));
        formula.setFont(font(Font.BOLD, 14));
        formula.setBackground(Color.WHITE);
        put(corner, formula);
        JTextArea full = new JTextArea(TEXTS[0]);
        field(full);
        full.setEditable(false);
        full.setFont(font(Font.PLAIN, 16));
        put(corner, scroll(full, 108));
        tap.setPreferredSize(new Dimension(340, 176));
        put(corner, tap);
        put(corner, text("كل " + MILESTONE + " صلوات بتفتّح زهرة", 12, SOFT));
        formula.addActionListener(e -> {
            full.setText(TEXTS[formula.getSelectedIndex()]);
            full.setCaretPosition(0);
            tap.repaint();
        });
        tap.addActionListener(e -> {
            if (!today()) return;
            GardenStructures.Day day = cur();
            int f = formula.getSelectedIndex();
            day.counts[f]++;
            GardenStructures.Plant p = day.counts[f] % MILESTONE == 0 ? plant(day, PEARL, TEXTS[f]) : null;
            undo.push(() -> { if (p != null) day.plot.remove(p); day.counts[f]--; });
            if (p != null) status.setText("زهرة جديدة فتحت بالصلاة على النبي ﷺ");
            tap.repaint();
            save();
        });
        JPanel cornerHolder = panel(new BorderLayout());
        cornerHolder.add(corner, BorderLayout.NORTH);
        body.add(cornerHolder, titles[1]);

        JPanel thanks = panel(new BorderLayout(0, 10));
        thanks.add(text("نعم أستشعرها اليوم", 20, INK), BorderLayout.NORTH);
        JPanel box = panel(new BorderLayout(0, 10));
        JPanel writing = panel(new BorderLayout(0, 10));
        writing.add(scroll(words, 120));
        JPanel buttonHolder = panel(new BorderLayout());
        buttonHolder.add(new Btn("ازرعي عباد الشمس", GOLD, INK, e -> {
            if (!today()) return;
            String w = words.getText().trim();
            if (w.isEmpty()) { status.setText("احكيلي الأول، ولو بكلمتين"); return; }
            GardenStructures.Day day = cur();
            status.setText("الحمد لله، امتنانك بيزهر");
            undo.push(addGratitude(day, w)); // may replace the status if the garden is full
            words.setText("");
            sync();
        }), BorderLayout.NORTH);
        writing.add(buttonHolder, BorderLayout.SOUTH);
        box.add(writing, BorderLayout.NORTH);
        Column saved = new Column();
        saved.add(gratitudeCards);
        box.add(cardScroll(saved));
        thanks.add(box);
        body.add(thanks, titles[2]);

        JPanel side = panel(new BorderLayout(0, 14));
        side.setPreferredSize(new Dimension(350, 0));
        side.add(tabs, BorderLayout.NORTH);
        side.add(body);
        return side;
    }

    private JComponent bottom() {
        JPanel moods = panel(new FlowLayout(FlowLayout.CENTER, 6, 0));
        for (int i = 0; i < MOODS.length; i++) {
            int m = i;
            Btn b = new Btn(MOODS[i], MINT, INK, e -> {
                GardenStructures.Day day = cur();
                day.mood = day.mood == m ? -1 : m;
                sync();
            });
            moodButtons.add(b);
            moods.add(b);
        }
        JPanel nav = panel(new FlowLayout(FlowLayout.CENTER, 6, 0));
        nav.add(new Btn("اليوم السابق", MINT, INK, e -> go(-1)));
        nav.add(new Btn("اليوم التالي", MINT, INK, e -> go(1)));
        nav.add(new Btn("تراجع", new Color(0xF0EAE0), INK, e -> {
            if (!today()) return;
            if (undo.isEmpty()) { status.setText("كل حاجة في مكانها"); return; }
            undo.pop().run();
            status.setText("رجعنا خطوة");
            sync();
        }));
        JPanel bar = panel(new BorderLayout(0, 8));
        bar.add(moods, BorderLayout.WEST);
        bar.add(nav, BorderLayout.EAST);
        status.setHorizontalAlignment(SwingConstants.CENTER);
        bar.add(scroll(feeling, 46), BorderLayout.NORTH);
        return bar;
    }

    private void bind(Hint field, java.util.function.Consumer<String> keep) {
        field.getDocument().addDocumentListener(new javax.swing.event.DocumentListener() {
            private void changed() { if (!loading && shown != null && shown.date.equals(todayDate)) keep.accept(field.getText()); }
            @Override public void insertUpdate(javax.swing.event.DocumentEvent e) { changed(); }
            @Override public void removeUpdate(javax.swing.event.DocumentEvent e) { changed(); }
            @Override public void changedUpdate(javax.swing.event.DocumentEvent e) { changed(); }
        });
    }

    /** Moves to the previous or next day. */
    private void go(int step) {
        if (step < 0) history.movePrevious(); else history.moveNext();
        sync();
    }

    private void sync() {
        GardenStructures.Day day = cur();
        for (Row row : rows) row.setSelected(day.checked[row.task]);
        loading = true;
        if (shown != day) {
            feeling.setText(day.feeling);
            String saved = day.kahf;
            shown = null; // do not record while loading
            reflection.setText(saved);
            shown = day;
        }
        learnedEntry.setVisible(day.date.equals(todayDate)); // past days are read only
        deedEntry.setVisible(day.date.equals(todayDate));
        showCards(insightCards, day, day.insights, null);
        showCards(deedCards, day, day.deeds, null);
        showCards(gratitudeCards, day, day.gratitudes, "لسه مفيش امتنان مكتوب في اليوم ده");
        feeling.setEditable(day.date.equals(todayDate));
        loading = false;
        revalidate();
        reflection.setEditable(day.date.equals(todayDate));
        for (int i = 0; i < moodButtons.size(); i++)
            moodButtons.get(i).colors(i == day.mood ? GREEN : MINT, i == day.mood ? Color.WHITE : INK);
        repaint();
        save();
    }

    /** Input box with its add button. */
    private JComponent entry(Hint input, int task) {
        JPanel line = panel(new BorderLayout(6, 0));
        line.add(scroll(input, 64));
        Btn add = new Btn("إضافة", MINT, INK, e -> {
            if (!today()) return;
            String w = input.getText().trim();
            if (w.isEmpty()) { status.setText("اكتبي اللي في بالك الأول"); return; }
            status.setText(PRAISE[praised++ % PRAISE.length]);
            undo.push(addNote(cur(), task, w));
            input.setText("");
            sync();
        });
        line.add(add, BorderLayout.WEST);
        return line;
    }

    /** Rebuilds a card list, newest note first. */
    private void showCards(JPanel cards, GardenStructures.Day day, GardenStructures.NoteList notes, String emptyText) {
        boolean editable = day.date.equals(todayDate);
        cards.removeAll();
        for (GardenStructures.Note note = notes.last(); note != null; note = note.prev()) {
            GardenStructures.Note n = note;
            cards.add(new NoteCard(n.text, editable ? e -> askEdit(day, notes, n) : null,
                    editable ? e -> askDelete(day, notes, n) : null));
            cards.add(Box.createVerticalStrut(6));
        }
        if (notes.isEmpty() && emptyText != null) {
            JLabel empty = text(emptyText, 13, SOFT);
            empty.setAlignmentX(Component.CENTER_ALIGNMENT);
            cards.add(empty);
        }
        cards.revalidate();
        cards.repaint();
    }

    private void askEdit(GardenStructures.Day day, GardenStructures.NoteList notes, GardenStructures.Note note) {
        JTextArea input = new JTextArea(note.text, 4, 24);
        field(input);
        String[] options = {"حفظ", "إلغاء"};
        int choice = JOptionPane.showOptionDialog(this, new JScrollPane(input), "تعديل", JOptionPane.DEFAULT_OPTION,
                JOptionPane.PLAIN_MESSAGE, null, options, options[0]);
        String w = input.getText().trim();
        if (choice != 0 || w.equals(note.text) || !today()) return;
        if (w.isEmpty()) { status.setText("الخانة فاضية، لو عايزة تشيليها دوسي مسح"); return; }
        undo.push(editNote(day, notes, note, w));
        status.setText("اتعدلت");
        sync();
    }

    private void askDelete(GardenStructures.Day day, GardenStructures.NoteList notes, GardenStructures.Note note) {
        String[] options = {"امسحي", "إلغاء"};
        int choice = JOptionPane.showOptionDialog(this, "تمسحي الملاحظة دي؟", "مسح", JOptionPane.DEFAULT_OPTION,
                JOptionPane.QUESTION_MESSAGE, null, options, options[1]);
        if (choice != 0 || !today()) return;
        undo.push(deleteNote(day, notes, note));
        status.setText("اتمسحت");
        sync();
    }

    /** The sunflower planted for a gratitude note, or null. */
    private GardenStructures.Plant sunflowerFor(GardenStructures.Day day, String words) {
        for (int i = 0; i < SIZE * SIZE; i++) {
            GardenStructures.Plant p = day.plot.inPlantingOrder(i);
            if (p != null && p.kind == SUNFLOWER && p.note.equals(words)) return p;
        }
        return null;
    }

    /** Changes a note's text and returns the undo step. */
    private Runnable editNote(GardenStructures.Day day, GardenStructures.NoteList notes,
                              GardenStructures.Note note, String words) {
        String old = note.text;
        GardenStructures.Plant p = notes == day.gratitudes ? sunflowerFor(day, old) : null;
        note.text = words;
        if (p != null) p.note = words;
        return () -> { note.text = old; if (p != null) p.note = old; };
    }

    /** Deletes a note (and its sunflower) and returns the undo step. */
    private Runnable deleteNote(GardenStructures.Day day, GardenStructures.NoteList notes, GardenStructures.Note note) {
        GardenStructures.Note following = note.next();
        GardenStructures.Plant p = notes == day.gratitudes ? sunflowerFor(day, note.text) : null;
        int row = p == null ? -1 : p.row, col = p == null ? -1 : p.col;
        notes.remove(note);
        if (p != null) day.plot.remove(p);
        regrow(day, notes);
        return () -> {
            notes.insertBefore(note, following);
            if (p != null) {
                if (day.plot.get(row, col) == null) day.plot.put(row, col, p);
                else day.plot.plant(p);
            }
            regrow(day, notes);
        };
    }

    /** Updates the size of the rosemary or rose after its notes change. */
    private void regrow(GardenStructures.Day day, GardenStructures.NoteList notes) {
        int task = notes == day.insights ? 8 : notes == day.deeds ? 9 : -1;
        if (task >= 0 && day.checked[task]) set(day, task, true, "");
    }

    private static JPanel column() {
        JPanel p = panel(null);
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
        p.setAlignmentX(Component.CENTER_ALIGNMENT);
        return p;
    }

    private static JScrollPane cardScroll(JComponent content) {
        JScrollPane pane = new JScrollPane(content, ScrollPaneConstants.VERTICAL_SCROLLBAR_AS_NEEDED,
                ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        pane.setBorder(BorderFactory.createEmptyBorder());
        pane.setOpaque(false);
        pane.getViewport().setOpaque(false);
        pane.getVerticalScrollBar().setUnitIncrement(16);
        return pane;
    }

    private static void put(JPanel list, JComponent c) {
        c.setAlignmentX(Component.CENTER_ALIGNMENT);
        c.setMaximumSize(new Dimension(Integer.MAX_VALUE, c.getPreferredSize().height));
        if (c instanceof JLabel) c.setMaximumSize(new Dimension(350, 22));
        list.add(c);
        list.add(Box.createVerticalStrut(6));
    }

    private JPanel chips(int first, int count) {
        JPanel line = panel(new GridLayout(1, count, 5, 0));
        for (int i = first + count - 1; i >= first; i--) line.add(new Row(i)); // right to left
        return line;
    }

    class Row extends JToggleButton {
        final int task;
        Row(int task) {
            this.task = task;
            bare(this);
            boolean chip = task >= 1 && task <= 7;
            setPreferredSize(new Dimension(chip ? 60 : 350, task == 10 ? 86 : chip ? 42 : 50));
            rows.add(this);
            addActionListener(e -> {
                if (!today()) { sync(); return; }
                GardenStructures.Day day = cur();
                boolean on = isSelected();
                set(day, task, on, "");
                undo.push(() -> set(day, task, !on, ""));
                if (on && day.pending.isEmpty()) status.setText("ما شاء الله، كمّلتي عادات يومك كلها");
                else status.setText(on ? PRAISE[praised++ % PRAISE.length] : "ولا يهمك، رجعناها");
                sync();
            });
        }
        private void centered(Graphics2D g, String s, int x, int y) {
            g.drawString(s, x - g.getFontMetrics().stringWidth(s) / 2, y);
        }
        /** Centered text followed (to its left, right-to-left) by a drawn checkmark. */
        private void checked(Graphics2D g, String s, int x, int y) {
            int width = g.getFontMetrics().stringWidth(s), left = x - (width + 16) / 2;
            g.drawString(s, left + 16, y);
            g.setStroke(new BasicStroke(2f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g.drawPolyline(new int[]{left, left + 4, left + 11}, new int[]{y - 5, y - 1, y - 9}, 3);
        }
        @Override protected void paintComponent(Graphics graphics) {
            Graphics2D g = aa(graphics);
            int w = getWidth(), h = getHeight();
            boolean on = isSelected();
            GardenStructures.Species kind = KINDS[task];
            if (task == 10) {
                boolean isFriday = history.current().date.getDayOfWeek() == DayOfWeek.FRIDAY;
                double pulse = Math.sin(System.currentTimeMillis() / 600.0);
                g.setPaint(new GradientPaint(0, 0, new Color(0xFFF3C4), w, h, new Color(0xF6C453)));
                g.fillRoundRect(0, 0, w, h, 28, 28);
                circle(g, 46, h / 2.0, 32 + pulse * (isFriday ? 6 : 2), new Color(255, 255, 255, 120));
                for (int i = 0; i < 8; i++) petal(g, 46, h / 2.0, i * 45, on ? 27 : 16, on ? 11 : 7, Color.WHITE);
                circle(g, 46, h / 2.0, 6, GOLD);
                g.setColor(new Color(0xD99A1E));
                g.setStroke(new BasicStroke(isFriday ? 3f : 1.5f));
                g.drawRoundRect(2, 2, w - 5, h - 5, 26, 26);
                g.setColor(new Color(0x5C4008));
                g.setFont(font(Font.BOLD, 20));
                centered(g, "سورة الكهف", w / 2 + 34, 36);
                g.setFont(font(Font.PLAIN, 13));
                if (on) checked(g, "نورها فتح في جنينتك", w / 2 + 34, 64);
                else centered(g, "دوسي لما تخلصي قراءتها", w / 2 + 34, 64);
            } else {
                g.setColor(on ? MINT : Color.WHITE);
                g.fillRoundRect(0, 0, w, h, 20, 20);
                if (on) { g.drawRoundRect(1, 1, w - 3, h - 3, 20, 20); }
                g.setColor(on ? GREEN.darker() : INK);
                g.setFont(font(Font.PLAIN, 14));
                if (task >= 1 && task <= 7) centered(g, TASKS[task], w / 2, h / 2 + 5);
                else {
                    centered(g, TASKS[task], w / 2, 21);
                    g.setFont(font(Font.PLAIN, 11));
                    String sub = task == 0 ? "غرس نخلة ثابتة الجذور" : kind.plantName;
                    if (on) checked(g, sub, w / 2, 39);
                    else centered(g, sub, w / 2, 39);
                }
            }
            g.dispose();
        }
    }

    /** Vertical list that follows the width of its scroll pane. */
    static class Column extends JPanel implements Scrollable {
        Column() {
            setOpaque(false);
            setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
        }
        @Override public Dimension getPreferredScrollableViewportSize() { return getPreferredSize(); }
        @Override public int getScrollableUnitIncrement(Rectangle r, int orientation, int direction) { return 16; }
        @Override public int getScrollableBlockIncrement(Rectangle r, int orientation, int direction) { return r.height; }
        @Override public boolean getScrollableTracksViewportWidth() { return true; }
        @Override public boolean getScrollableTracksViewportHeight() { return false; }
    }

    /** Rounded card showing one saved note, with edit and delete buttons for today. */
    static class NoteCard extends JPanel {
        private static final int WIDTH = 330;
        NoteCard(String note, ActionListener edit, ActionListener delete) {
            super(new BorderLayout());
            setOpaque(false);
            setAlignmentX(Component.CENTER_ALIGNMENT);
            JTextArea body = new JTextArea(note);
            field(body);
            body.setFont(font(Font.PLAIN, 14));
            body.setEditable(false);
            body.setFocusable(false);
            body.setOpaque(false);
            body.setSize(WIDTH, Short.MAX_VALUE); // wrap at the card width to measure the height
            int height = body.getPreferredSize().height;
            add(body);
            if (edit != null) {
                JPanel actions = panel(new FlowLayout(FlowLayout.LEFT, 6, 0));
                actions.setBorder(BorderFactory.createEmptyBorder(0, 4, 6, 4));
                actions.add(small("تعديل", MINT, edit));
                actions.add(small("مسح", new Color(0xF3E4E2), delete));
                add(actions, BorderLayout.SOUTH);
                height += actions.getPreferredSize().height;
            }
            Dimension size = new Dimension(WIDTH, height);
            setPreferredSize(size);
            setMaximumSize(size);
        }
        private static Btn small(String label, Color color, ActionListener action) {
            Btn b = new Btn(label, color, INK, action);
            b.setFont(font(Font.PLAIN, 12));
            b.setBorder(BorderFactory.createEmptyBorder(3, 10, 3, 10));
            return b;
        }
        @Override protected void paintComponent(Graphics graphics) {
            Graphics2D g = aa(graphics);
            g.setColor(Color.WHITE);
            g.fillRoundRect(0, 0, getWidth(), getHeight(), 20, 20);
            g.setColor(MINT);
            g.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 20, 20);
            g.dispose();
        }
    }

    static class Hint extends JTextArea {
        private final String hint;
        Hint(String hint, int rows) {
            super(rows, 20);
            this.hint = hint;
            field(this);
        }
        @Override protected void paintComponent(Graphics graphics) {
            super.paintComponent(graphics);
            if (!getText().isEmpty()) return;
            Graphics2D g = aa(graphics);
            g.setFont(font(Font.PLAIN, 13));
            g.setColor(new Color(0xA3ADA6));
            FontMetrics m = g.getFontMetrics();
            String line = "";
            int y = 10 + m.getAscent();
            for (String word : hint.split(" ")) {
                String longer = line.isEmpty() ? word : line + " " + word;
                if (m.stringWidth(longer) > getWidth() - 24 && !line.isEmpty()) {
                    g.drawString(line, getWidth() - 12 - m.stringWidth(line), y);
                    y += m.getHeight();
                    line = word;
                } else line = longer;
            }
            g.drawString(line, getWidth() - 12 - m.stringWidth(line), y);
            g.dispose();
        }
    }

    static class Header extends JComponent {
        Header() { setPreferredSize(new Dimension(0, 84)); }
        @Override protected void paintComponent(Graphics graphics) {
            Graphics2D g = aa(graphics);
            int w = getWidth();
            g.setPaint(new GradientPaint(0, 0, new Color(0xE8ECE2), w, 0, new Color(0xF0EAE0)));
            g.fillRoundRect(0, 0, w, 84, 36, 36);
            for (int i = 0; i < 10; i++) petal(g, 48, 42, i * 36, 32, 13, i % 2 == 0 ? ROSE : GOLD);
            circle(g, 48, 42, 17, Color.WHITE);
            g.setColor(DARK);
            g.setFont(font(Font.BOLD, 22));
            g.drawString("م", 48 - g.getFontMetrics().stringWidth("م") / 2, 49);
            g.setFont(new Font("Georgia", Font.ITALIC, 34));
            g.drawString("Mariam's Garden", 96, 54);
            g.setFont(font(Font.BOLD, 19));
            String hello = (LocalTime.now().getHour() < 12 ? "صباح الخير" : "مساء الخير") + " يا مريم";
            g.drawString(hello, w - 26 - g.getFontMetrics().stringWidth(hello), 37);
            g.setColor(SOFT);
            g.setFont(font(Font.PLAIN, 14));
            String line = "جنينتك مستنياكي";
            g.drawString(line, w - 26 - g.getFontMetrics().stringWidth(line), 62);
            g.dispose();
        }
    }

    class Tap extends JButton {
        Tap() { bare(this); }
        /** Centered text, shrunk if needed to stay inside maxWidth. */
        private void fitted(Graphics2D g, String s, int style, int size, int maxWidth, int x, int y) {
            g.setFont(font(style, size));
            while (size > 9 && g.getFontMetrics().stringWidth(s) > maxWidth) g.setFont(font(style, --size));
            g.drawString(s, x - g.getFontMetrics().stringWidth(s) / 2, y);
        }
        @Override protected void paintComponent(Graphics graphics) {
            Graphics2D g = aa(graphics);
            int n = history.current().counts[formula.getSelectedIndex()];
            int d = Math.max(80, Math.min(getWidth(), getHeight()) - 16), x = (getWidth() - d) / 2, y = (getHeight() - d) / 2;
            g.setColor(getModel().isPressed() ? new Color(0xCDE6DA) : Color.WHITE);
            g.fillOval(x, y, d, d);
            g.setStroke(new BasicStroke(6, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g.setColor(MINT);
            g.drawOval(x + 4, y + 4, d - 8, d - 8);
            g.setColor(GREEN);
            int part = n > 0 && n % MILESTONE == 0 ? MILESTONE : n % MILESTONE;
            if (part > 0) g.drawArc(x + 4, y + 4, d - 8, d - 8, 90, -360 * part / MILESTONE);
            int cx = getWidth() / 2, cy = getHeight() / 2;
            fitted(g, String.valueOf(n), Font.BOLD, d / 4, d * 2 / 3, cx, cy - d / 14);
            fitted(g, "صلِّ على", Font.PLAIN, 15, d * 2 / 3, cx, cy + d / 9);
            fitted(g, "النبي ﷺ", Font.PLAIN, 15, d * 2 / 3, cx, cy + d / 4 + 2);
            g.dispose();
        }
    }

    class Garden extends JPanel {
        private double t;
        private BufferedImage scene;
        private int sceneMood = -2;
        private final Map<GardenStructures.Species, BufferedImage> sprites = new EnumMap<>(GardenStructures.Species.class);
        private String message = "";
        private double since;

        Garden() {
            setOpaque(false);
            addMouseListener(new MouseAdapter() {
                @Override public void mousePressed(MouseEvent e) { inspect(e.getPoint()); }
            });
        }
        void tick() {
            t += 0.03;
            GardenStructures.Day day = history.current();
            for (int r = 0; r < SIZE; r++)
                for (int c = 0; c < SIZE; c++) {
                    GardenStructures.Plant p = day.plot.get(r, c);
                    if (p != null) p.growth = p.growth < p.target ? Math.min(p.target, p.growth + 0.025) : Math.max(p.target, p.growth - 0.05);
                }
            repaint();
        }
        private Point2D.Double slot(int r, int c) {
            return new Point2D.Double(getWidth() * (0.09 + c * 0.195 + (r % 2) * 0.04),
                    getHeight() * (0.50 + 0.108 * r) + Math.sin(c * 2.1 + r) * 9);
        }
        private double scale(int r) {
            return Math.min(getWidth() / 620.0, getHeight() / 580.0) * (0.85 + 0.09 * r);
        }
        private String escape(String s) { return s.replace("&", "&amp;").replace("<", "&lt;"); }
        private void inspect(Point at) {
            GardenStructures.Day day = history.current();
            for (int r = SIZE - 1; r >= 0; r--)
                for (int c = 0; c < SIZE; c++) {
                    GardenStructures.Plant p = day.plot.get(r, c);
                    Point2D.Double o = slot(r, c);
                    double k = scale(r);
                    if (p == null || !new Rectangle2D.Double(o.x - 35 * k, o.y - 90 * k, 70 * k, 100 * k).contains(at)) continue;
                    String safe = escape(p.note);
                    List<String> ticked = new ArrayList<>();
                    for (int i = 1; i <= 7; i++)
                        if (KINDS[i] == p.kind && day.checked[i]) ticked.add(TASKS[i]);
                    if (!ticked.isEmpty()) safe = String.join("، ", ticked);
                    String kahf = day.kahf;
                    if (p.kind == JASMINE && !kahf.isBlank()) safe = escape(kahf);
                    GardenStructures.NoteList notes = p.kind == SAGE ? day.insights : p.kind == ROSE_BUSH ? day.deeds : null;
                    if (notes != null && !notes.isEmpty()) {
                        StringBuilder joined = new StringBuilder();
                        for (GardenStructures.Note note = notes.first(); note != null; note = note.next())
                            joined.append("• ").append(escape(note.text)).append("<br>");
                        safe = joined.toString();
                    }
                    JLabel info = text("<html><div style='width:200px;text-align:right'><b>" + p.kind.plantName + "</b><br>"
                            + p.kind.habit + "<br><br>" + p.kind.meaning + "<br><br><font color='#2F7D64'>" + safe
                            + "</font></div></html>", 14, INK);
                    info.setBorder(BorderFactory.createEmptyBorder(14, 16, 14, 16));
                    JPopupMenu popup = new JPopupMenu();
                    popup.setBackground(Color.WHITE);
                    popup.setBorder(BorderFactory.createLineBorder(MINT));
                    popup.add(info);
                    popup.show(this, at.x, at.y);
                    return;
                }
        }

        @Override protected void paintComponent(Graphics graphics) {
            Graphics2D g = aa(graphics);
            g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BICUBIC);
            int w = getWidth(), h = getHeight();
            GardenStructures.Day day = history.current();
            g.clip(new RoundRectangle2D.Double(0, 0, w, h, 36, 36));
            if (scene == null || scene.getWidth() != w || scene.getHeight() != h || sceneMood != day.mood)
                scene = landscape(w, h, sceneMood = day.mood);
            g.drawImage(scene, 0, 0, null);
            for (int r = 0; r < SIZE; r++)
                for (int c = 0; c < SIZE; c++) {
                    GardenStructures.Plant p = day.plot.get(r, c);
                    if (p == null) continue;
                    Point2D.Double o = slot(r, c);
                    Graphics2D q = (Graphics2D) g.create();
                    q.translate(o.x, o.y);
                    q.scale(scale(r), scale(r));
                    draw(q, p, r + c * 1.7);
                    q.dispose();
                }
            g.setColor(INK);
            g.setFont(font(Font.PLAIN, 15));
            String mood = !day.feeling.isBlank() ? day.feeling : day.mood >= 0 ? MOODS[day.mood] : "";
            String date = day.date.equals(todayDate) ? "النهارده"
                    : day.date.format(DateTimeFormatter.ofPattern("EEEE d MMMM", Locale.forLanguageTag("ar-EG")));
            String info = mood.isBlank() ? date : date + " ، " + mood;
            g.drawString(info, w - 22 - g.getFontMetrics().stringWidth(info), 32);
            // encouragement message that fades out
            if (!status.getText().equals(message)) { message = status.getText(); since = t; }
            float fade = (float) Math.max(0, Math.min(1, (6 - (t - since)) / 1.5));
            if (fade > 0) {
                g.setComposite(AlphaComposite.SrcOver.derive(fade));
                g.setFont(font(Font.BOLD, 18));
                int width = g.getFontMetrics().stringWidth(message) + 48;
                g.setColor(new Color(255, 253, 247, 230));
                g.fillRoundRect((w - width) / 2, 56, width, 46, 46, 46);
                g.setColor(INK);
                g.drawString(message, (w - width) / 2 + 24, 85);
            }
            g.dispose();
        }

        /** Background scene, cached until the size or mood changes. */
        private BufferedImage landscape(int w, int h, int mood) {
            BufferedImage image = new BufferedImage(w, h, BufferedImage.TYPE_INT_ARGB);
            Graphics2D g = aa(image.createGraphics());
            Random rnd = new Random(4);
            Color sky = new Color(SKIES[Math.max(0, mood)][0]), light = new Color(SKIES[Math.max(0, mood)][1]);
            g.setPaint(new GradientPaint(0, 0, sky, 0, h * .5f, light));
            g.fillRect(0, 0, w, h);
            for (int i = 0; i < 700; i++) {
                double x = rnd.nextDouble() * w, y = h * .42 - Math.abs(rnd.nextGaussian()) * h * .05;
                circle(g, x, y, 8 + rnd.nextInt(18), new Color(105 + rnd.nextInt(30), 140 + rnd.nextInt(30), 115, 28));
            }
            g.setPaint(new GradientPaint(0, h * .4f, new Color(0xAFC29A), 0, h, new Color(0x5C7A4A)));
            g.fillRect(0, (int) (h * .42), w, h);
            for (int i = 0; i < 7000; i++) {
                double depth = i / 7000.0, x = rnd.nextDouble() * w, y = h * (.43 + .6 * depth);
                double len = 4 + depth * 15, bend = rnd.nextGaussian() * len * .35;
                int tone = rnd.nextInt(60);
                curve(g, x, y, x, y - len * .5, x + bend * .5, y - len * .8, x + bend, y - len, .7 + depth,
                        new Color(70 + tone, 100 + tone, 55 + tone / 2, 170));
            }
            for (int i = 0; i < 160; i++) {
                double depth = rnd.nextDouble();
                circle(g, rnd.nextDouble() * w, h * (.46 + .52 * depth), 1 + depth * 1.8,
                        rnd.nextBoolean() ? new Color(255, 252, 235, 210) : new Color(232, 205, 120, 210));
            }
            glow(g, w * .12, h * .08, h * .55f, new Color(0xFFF1C9), 150);
            g.dispose();
            return image;
        }

        private void draw(Graphics2D g, GardenStructures.Plant p, double phase) {
            // soil shadow
            Graphics2D shadow = (Graphics2D) g.create();
            shadow.scale(1, .35);
            glow(shadow, 0, 0, 36, new Color(0x2B2014), 140);
            shadow.dispose();
            if (p.growth < 2) {
                Random rnd = new Random(2);
                for (int i = 0; i < 60; i++)
                    circle(g, rnd.nextGaussian() * 8, rnd.nextGaussian() * 2.5, 1 + rnd.nextDouble() * 2,
                            new Color(90 + rnd.nextInt(40), 65 + rnd.nextInt(25), 45));
                if (p.growth >= 1) {
                    double top = -12 - 22 * (p.growth - 1);
                    curve(g, 0, 0, -3, top * .4, 3, top * .7, 0, top, 2.4, new Color(0x6F8A4A));
                    leaf(g, 0, top, -62, 17, 7, new Color(0x55753A), new Color(0xA5BF72));
                    leaf(g, 0, top, 58, 19, 8, new Color(0x4C6B34), new Color(0x93B066));
                } else leaf(g, 0, 0, 40, 10, 5, new Color(0x6B4A2E), new Color(0xC9A77A));
                return;
            }
            BufferedImage image = sprites.computeIfAbsent(p.kind, this::sprite);
            double grown = 0.5 + 0.5 * (p.growth - 2), height = 160 * grown, width = height * image.getWidth() / image.getHeight();
            g.rotate(Math.sin(t * 1.2 + phase) * 0.012);
            g.drawImage(image, (int) (-width / 2), (int) (-height * .94), (int) width, (int) height, null);
        }

        /** Uses images/<name>.png if present, otherwise draws the plant. */
        private BufferedImage sprite(GardenStructures.Species kind) {
            Path custom = files.imagesDirectory().resolve(kind.name().toLowerCase(Locale.ROOT) + ".png");
            if (Files.exists(custom)) {
                try {
                    BufferedImage own = ImageIO.read(custom.toFile());
                    if (own != null) return own;
                } catch (IOException e) { /* fall back to the drawn plant */ }
            }
            BufferedImage image = new BufferedImage(600, 720, BufferedImage.TYPE_INT_ARGB);
            Graphics2D g = aa(image.createGraphics());
            g.scale(2, 2);
            g.translate(150, 340);
            Random rnd = new Random(kind.ordinal() + 11);
            Color bark = new Color(0x6E5440);
            switch (kind) {
                case PALM -> {
                    for (int i = 0; i < 120; i++) {
                        double u = i / 120.0, x = Math.sin(u * 2.6) * 16, y = -u * 215, r = 13 - u * 6;
                        circle(g, x, y, r, mix(bark, rnd));
                        if (i % 6 == 0) curve(g, x - r, y, x - r / 2, y + 6, x + r / 2, y + 6, x + r, y, 2, new Color(0x4A382A));
                    }
                    double cx = Math.sin(2.6) * 16;
                    for (int f = 0; f < 13; f++) {
                        double dir = -1 + f / 6.0, ex = cx + dir * 135, ey = -215 + Math.abs(dir) * 75 - 30 + rnd.nextInt(20);
                        double ax = cx + dir * 55, ay = -300 + Math.abs(dir) * 45;
                        for (int j = 2; j < 34; j++) {
                            double u = j / 34.0, v = 1 - u;
                            double x = v*v*v*cx + 3*v*v*u*ax + 3*v*u*u*ex + u*u*u*ex;
                            double y = v*v*v*-215 + 3*v*v*u*ay + 3*v*u*u*ay + u*u*u*ey;
                            for (int side = -1; side <= 1; side += 2)
                                leaf(g, x, y, dir * 75 + side * (145 - 55 * u), 36 * (1 - u * .6), 3,
                                        mix(new Color(0x3E5F32), rnd), mix(new Color(0x8AA85A), rnd));
                        }
                    }
                    for (int i = 0; i < 90; i++)
                        circle(g, cx + rnd.nextGaussian() * 13, -196 + rnd.nextGaussian() * 9, 3.2, mix(new Color(0xB9772F), rnd));
                }
                case OLIVE -> foliage(g, rnd, bark, 90, 5, 13, 3, new Color(0x71866A), new Color(0xB7C4A2));
                case ROSE_BUSH, JASMINE, PEARL -> {
                    foliage(g, rnd, new Color(0x56603C), 62, 4, 15, 7, new Color(0x33522F), new Color(0x739558));
                    Color petals = kind == ROSE_BUSH ? new Color(0xA83245) : new Color(0xEFEADB);
                    int blooms = kind == JASMINE ? 40 : 11;
                    for (int i = 0; i < blooms; i++) {
                        double x = rnd.nextGaussian() * 38, y = -130 + rnd.nextGaussian() * 30;
                        if (kind == JASMINE)
                            for (int k = 0; k < 5; k++) leaf(g, x, y, k * 72 + i * 11, 10, 4.5, new Color(0xE9DFB8), Color.WHITE);
                        else for (int k = 0; k < 18; k++)
                            leaf(g, x, y, k * 137.5, 17 - k * .65, 11 - k * .4, petals.darker(), mix(petals, rnd));
                        circle(g, x, y, 2.5, GOLD);
                    }
                }
                case SAGE -> {
                    for (int i = 0; i < 46; i++) {
                        double x = rnd.nextGaussian() * 38, top = -80 - rnd.nextInt(85);
                        curve(g, x * .2, 0, x * .3, top * .4, x * .8, top * .7, x, top, 1.6, new Color(0x6B6A48));
                        for (int j = 3; j < 22; j++) {
                            double u = j / 22.0;
                            leaf(g, x * (.2 + .8 * u * u), top * u, j % 2 == 0 ? 48 : -48, 13, 1.8,
                                    mix(new Color(0x46624A), rnd), mix(new Color(0x9DB394), rnd));
                        }
                        if (i % 3 == 0) for (int k = 0; k < 7; k++)
                            circle(g, x + rnd.nextGaussian() * 3, top + k * 3, 2.4, mix(new Color(0x9586B5), rnd));
                    }
                }
                case LOTUS -> {
                    for (int i = 0; i < 5; i++) {
                        double x = rnd.nextGaussian() * 60, y = rnd.nextGaussian() * 8;
                        g.setPaint(new GradientPaint((float) x, (float) y - 14, new Color(0x6F9668), (float) x, (float) y + 14, new Color(0x355C40)));
                        g.fill(new Ellipse2D.Double(x - 36, y - 12, 72, 24));
                    }
                    for (int ring = 0; ring < 4; ring++)
                        for (int k = -4 + ring / 2; k <= 4 - ring / 2; k++)
                            leaf(g, 0, -8, k * (23 - ring * 4) + rnd.nextInt(6), 92 - ring * 15 - Math.abs(k) * 4, 23,
                                    new Color(0x4F7EA8), new Color(ring % 2 == 0 ? 0xC5DDEB : 0xEAF4F6));
                    for (int i = 0; i < 40; i++) circle(g, rnd.nextGaussian() * 9, -26 + rnd.nextGaussian() * 5, 1.8, GOLD);
                }
                case SUNFLOWER -> {
                    curve(g, 0, 0, -12, -60, 10, -120, 0, -190, 7, new Color(0x5A7A38));
                    for (int i = 0; i < 6; i++)
                        leaf(g, 0, -30 - i * 24, (i % 2 == 0 ? -1 : 1) * (60 + rnd.nextInt(25)), 68 - i * 5, 27,
                                new Color(0x3F6130), mix(new Color(0x87A552), rnd));
                    for (int ring = 0; ring < 2; ring++)
                        for (int i = 0; i < 26; i++)
                            leaf(g, 0, -200, i * 13.8 + ring * 7, 64 - ring * 10 - rnd.nextInt(7), 10,
                                    new Color(0xC07818), mix(new Color(0xF4CB45), rnd));
                    for (int i = 0; i < 320; i++) {
                        double a = i * 2.39996, d = Math.sqrt(i) * 1.6;
                        circle(g, Math.cos(a) * d, -200 + Math.sin(a) * d, 2.2, mix(new Color(i < 110 ? 0x4A3018 : 0x7A4E22), rnd));
                    }
                }
            }
            g.dispose();
            return image;
        }

        private void foliage(Graphics2D g, Random rnd, Color bark, double length, int depth, double leafLen,
                             double leafWidth, Color dark, Color lit) {
            List<Point2D.Double> tips = new ArrayList<>();
            branch(g, rnd, bark, 0, 0, -90, length * .75, depth, tips);
            for (Point2D.Double tip : tips)
                for (int i = 0; i < 26; i++)
                    leaf(g, tip.x + rnd.nextGaussian() * 11, tip.y + rnd.nextGaussian() * 9, rnd.nextInt(360),
                            leafLen, leafWidth, mix(dark, rnd), mix(lit, rnd));
        }

        private void branch(Graphics2D g, Random rnd, Color bark, double x, double y, double angle, double length,
                            int depth, List<Point2D.Double> tips) {
            double nx = x + Math.cos(Math.toRadians(angle)) * length, ny = y + Math.sin(Math.toRadians(angle)) * length;
            line(g, x, y, nx, ny, depth * 2.4, mix(bark, rnd));
            if (depth <= 1) { tips.add(new Point2D.Double(nx, ny)); return; }
            if (depth == 2) tips.add(new Point2D.Double(nx, ny));
            for (int side = -1; side <= 1; side += 2)
                branch(g, rnd, bark, nx, ny, angle + side * (20 + rnd.nextInt(22)), length * .72, depth - 1, tips);
        }

        private Color mix(Color c, Random rnd) {
            int d = rnd.nextInt(37) - 18;
            return new Color(Math.max(0, Math.min(255, c.getRed() + d)), Math.max(0, Math.min(255, c.getGreen() + d)),
                    Math.max(0, Math.min(255, c.getBlue() + d / 2)));
        }

        private void leaf(Graphics2D g, double x, double y, double degrees, double len, double wid, Color base, Color tip) {
            Graphics2D q = (Graphics2D) g.create();
            q.translate(x, y);
            q.rotate(Math.toRadians(degrees));
            Path2D path = new Path2D.Double();
            path.moveTo(0, 0);
            path.curveTo(-wid, -len * .25, -wid * .8, -len * .8, 0, -len);
            path.curveTo(wid * .8, -len * .8, wid, -len * .25, 0, 0);
            q.setPaint(new GradientPaint(0, 0, base, 0, (float) -len, tip));
            q.fill(path);
            q.dispose();
        }
    }

    static class Btn extends JButton {
        private Color bg;
        Btn(String label, Color bg, Color fg, ActionListener action) {
            super(label);
            bare(this);
            colors(bg, fg);
            setFont(font(Font.BOLD, 14));
            setBorder(BorderFactory.createEmptyBorder(10, 14, 10, 14));
            if (action != null) addActionListener(action);
        }
        void colors(Color background, Color fg) { bg = background; setForeground(fg); repaint(); }
        @Override protected void paintComponent(Graphics graphics) {
            Graphics2D g = aa(graphics);
            g.setColor(getModel().isRollover() ? bg.darker() : bg);
            g.fillRoundRect(0, 0, getWidth(), getHeight(), 20, 20);
            g.dispose();
            super.paintComponent(graphics);
        }
    }

    static void bare(AbstractButton b) {
        b.setContentAreaFilled(false);
        b.setBorderPainted(false);
        b.setFocusPainted(false);
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
    }
    static Graphics2D aa(Graphics graphics) {
        Graphics2D g = (Graphics2D) graphics.create();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        return g;
    }
    static void circle(Graphics2D g, double x, double y, double r, Color c) {
        g.setColor(c);
        g.fill(new Ellipse2D.Double(x - r, y - r, r * 2, r * 2));
    }
    static void line(Graphics2D g, double x1, double y1, double x2, double y2, double width, Color c) {
        g.setColor(c);
        g.setStroke(new BasicStroke((float) width, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g.draw(new Line2D.Double(x1, y1, x2, y2));
    }
    static void curve(Graphics2D g, double x1, double y1, double cx1, double cy1,
                      double cx2, double cy2, double x2, double y2, double width, Color c) {
        g.setColor(c);
        g.setStroke(new BasicStroke((float) width, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g.draw(new CubicCurve2D.Double(x1, y1, cx1, cy1, cx2, cy2, x2, y2));
    }
    static void glow(Graphics2D g, double x, double y, float r, Color c, int alpha) {
        Color in = new Color(c.getRed(), c.getGreen(), c.getBlue(), alpha);
        Color out = new Color(c.getRed(), c.getGreen(), c.getBlue(), 0);
        g.setPaint(new RadialGradientPaint(new Point2D.Double(x, y), r, new float[]{0f, 1f}, new Color[]{in, out}));
        g.fill(new Ellipse2D.Double(x - r, y - r, r * 2, r * 2));
    }
    static void petal(Graphics2D g, double x, double y, double degrees, double len, double wid, Color c) {
        Graphics2D q = (Graphics2D) g.create();
        q.translate(x, y);
        q.rotate(Math.toRadians(degrees));
        Path2D p = new Path2D.Double();
        p.moveTo(0, 0);
        p.curveTo(-wid, -len * .25, -wid * .8, -len * .8, 0, -len);
        p.curveTo(wid * .8, -len * .8, wid, -len * .25, 0, 0);
        q.setColor(c);
        q.fill(p);
        q.dispose();
    }
    static Font font(int style, int size) {
        Font f = new Font("Segoe UI", style, size);
        return f.getFamily().equals("Segoe UI") ? f : new Font(Font.SANS_SERIF, style, size);
    }
    static JLabel text(String s, int size, Color color) {
        JLabel l = new JLabel(s, SwingConstants.RIGHT);
        l.setFont(font(Font.PLAIN, size));
        l.setForeground(color);
        return l;
    }
    static JPanel panel(LayoutManager layout) {
        JPanel p = new JPanel(layout);
        p.setOpaque(false);
        return p;
    }
    static void field(javax.swing.text.JTextComponent c) {
        c.setFont(font(Font.PLAIN, 15));
        c.setForeground(INK);
        c.setBackground(Color.WHITE);
        c.setBorder(BorderFactory.createEmptyBorder(10, 12, 10, 12));
        c.applyComponentOrientation(ComponentOrientation.RIGHT_TO_LEFT);
        if (c instanceof JTextArea a) { a.setLineWrap(true); a.setWrapStyleWord(true); }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new MariamGardenApp(args.length > 0 && args[0].equals("--demo")).setVisible(true));
    }
}
