import java.time.LocalDate;

/**
 * حديقة مريم - Data layer.
 *
 * Custom data structures:
 *   GardenPlot     - 2D array Plant[5][5]
 *   UndoStack      - linked stack (LIFO)
 *   HabitQueue     - linked queue (FIFO)
 *   DayHistoryList - doubly linked list of days
 *   PlantBST       - binary search tree
 *   NoteList       - doubly linked list of written notes
 */
public final class GardenStructures {
    private GardenStructures() { }

    /** Garden grid side length. */
    public static final int SIZE = 5;
    /** Number of daily habits. */
    public static final int TASK_COUNT = 11;
    /** Number of salawat formulas with a counter. */
    public static final int FORMULA_COUNT = 6;

    // =====================================================================
    //  Models
    // =====================================================================

    /** Plant types, each linked to a habit. */
    public enum Species {
        PALM("النخلة", "ورد الكُتّاب وتثبيت الحفظ", "مثل المؤمن كمثل النخلة: جذور ثابتة وثمر دائم."),
        OLIVE("شجرة الزيتون", "الصلاة في وقتها", "ثبات ونور."),
        LOTUS("اللوتس الأزرق", "أذكار الصباح والمساء", "ألا بذكر الله تطمئن القلوب"),
        SAGE("إكليل الجبل", "بصيرة وعلم جديد", "صفاء الذهن وقوة الذاكرة."),
        ROSE_BUSH("الوردة", "أثر طيب وجبر خاطر", "دفء ومحبة بتوصل لغيرك."),
        JASMINE("ياسمين النور", "قراءة سورة الكهف", "سنة الجمعة، ونور في أي يوم."),
        SUNFLOWER("عباد الشمس", "الشكر", "لئن شكرتم لأزيدنكم"),
        PEARL("زهرة الصلاة على النبي", "الصلاة على النبي ﷺ", "إن الله وملائكته يصلون على النبي");

        public final String plantName, habit, meaning;

        Species(String plantName, String habit, String meaning) {
            this.plantName = plantName;
            this.habit = habit;
            this.meaning = meaning;
        }
    }

    /** A single plant. row and col are managed by GardenPlot. */
    public static final class Plant {
        public final Species kind;
        public String note;
        public double growth, target = 3;
        /** Grid position, or -1 if not planted. */
        public int row = -1, col = -1;

        public Plant(Species kind, String note) {
            this.kind = kind;
            this.note = note;
        }
    }

    /** One day: mood, garden, completed and pending habits. */
    public static final class Day {
        public final LocalDate date;
        public int mood = -1;
        public String feeling = "";
        public String kahf = "";
        public final GardenPlot plot = new GardenPlot();
        /** Species.ordinal to the shared plant of that habit. */
        public final PlantBST done = new PlantBST();
        /** Count per salawat formula. */
        public final int[] counts = new int[FORMULA_COUNT];
        /** Checked habits, in the same order as TASKS in the UI. */
        public final boolean[] checked = new boolean[TASK_COUNT];
        /** Unchecked habits, in order. */
        public final HabitQueue pending = new HabitQueue();
        /** Written notes of the day: gratitude, new knowledge, good deeds. */
        public final NoteList gratitudes = new NoteList(), insights = new NoteList(), deeds = new NoteList();

        public Day(LocalDate date) {
            this.date = date;
            rebuildPending();
        }

        /** Rebuilds the pending queue from checked. O(TASK_COUNT) */
        public void rebuildPending() {
            pending.clear();
            for (int task = 0; task < TASK_COUNT; task++)
                if (!checked[task]) pending.enqueue(task);
        }

        public Plant doneFor(Species kind) { return done.find(kind.ordinal()); }
        public void markDone(Species kind, Plant plant) { done.insert(kind.ordinal(), plant); }
        public void unmarkDone(Species kind) { done.remove(kind.ordinal()); }
    }

    // =====================================================================
    //  GardenPlot - 2D array
    // =====================================================================

    /**
     * 5x5 garden grid.
     * get / put / remove: O(1). plant: O(1), checks at most 25 cells.
     */
    public static final class GardenPlot {
        /** Planting order, spreading plants evenly across the grid. */
        private static final int[] ORDER = {17, 11, 13, 21, 23, 7, 15, 19, 2, 5, 9, 1, 3, 16, 18, 12, 20, 24, 6, 8, 10, 14, 0, 4, 22};
        private final Plant[][] cells = new Plant[SIZE][SIZE];
        private int count;

        /** Plant at the given position of the planting order, or null. O(1) */
        public Plant inPlantingOrder(int index) { return cells[ORDER[index] / SIZE][ORDER[index] % SIZE]; }

        /** Plant at (row, col), or null. O(1) */
        public Plant get(int row, int col) { return cells[row][col]; }

        /** Places a plant in a cell, or clears it if null. O(1) */
        public void put(int row, int col, Plant p) {
            if (p != null) remove(p);
            Plant old = cells[row][col];
            if (old != null) { old.row = -1; old.col = -1; count--; }
            cells[row][col] = p;
            if (p != null) { p.row = row; p.col = col; count++; }
        }

        /** Plants in the first free cell. Returns false if the garden is full. */
        public boolean plant(Plant p) {
            if (isFull()) return false;
            for (int slot : ORDER) {
                int r = slot / SIZE, c = slot % SIZE;
                if (cells[r][c] == null) { put(r, c, p); return true; }
            }
            return false;
        }

        /** Removes a plant using its stored position. O(1) */
        public boolean remove(Plant p) {
            if (p == null || p.row < 0 || cells[p.row][p.col] != p) return false;
            cells[p.row][p.col] = null;
            p.row = -1;
            p.col = -1;
            count--;
            return true;
        }

        public int count() { return count; }
        public boolean isFull() { return count == SIZE * SIZE; }
    }

    // =====================================================================
    //  NoteList - doubly linked list
    // =====================================================================

    /** One written note. */
    public static final class Note {
        public String text;
        private Note prev, next;

        private Note(String text) { this.text = text; }

        public Note prev() { return prev; }
        public Note next() { return next; }
    }

    /** Notes in the order they were written. */
    public static final class NoteList {
        private Note head, tail;
        private int size;

        /** Appends a note and returns it. O(1) */
        public Note add(String text) {
            Note note = new Note(text);
            if (tail == null) head = note;
            else { tail.next = note; note.prev = tail; }
            tail = note;
            size++;
            return note;
        }

        /** Puts a removed note back before another one, or at the end if null. O(1) */
        public void insertBefore(Note note, Note following) {
            note.next = following;
            note.prev = following == null ? tail : following.prev;
            if (note.prev == null) head = note; else note.prev.next = note;
            if (following == null) tail = note; else following.prev = note;
            size++;
        }

        /** Removes a note that belongs to this list. O(1) */
        public void remove(Note note) {
            if (note.prev == null && head != note) return; // already removed
            if (note.prev == null) head = note.next; else note.prev.next = note.next;
            if (note.next == null) tail = note.prev; else note.next.prev = note.prev;
            note.prev = null;
            note.next = null;
            size--;
        }

        /** Oldest note. */
        public Note first() { return head; }
        /** Newest note. */
        public Note last() { return tail; }
        public int size() { return size; }
        public boolean isEmpty() { return head == null; }
    }

    // =====================================================================
    //  UndoStack - linked-node stack (LIFO)
    // =====================================================================

    /** Stack of undo actions. */
    public static final class UndoStack {
        private static final class Node {
            final Runnable action;
            final Node below;
            Node(Runnable action, Node below) { this.action = action; this.below = below; }
        }

        private Node top;
        private int size;

        /** O(1) */
        public void push(Runnable action) {
            top = new Node(action, top);
            size++;
        }

        /** Removes and returns the last action. O(1) */
        public Runnable pop() {
            if (top == null) throw new IllegalStateException("UndoStack is empty");
            Runnable action = top.action;
            top = top.below;
            size--;
            return action;
        }

        public boolean isEmpty() { return top == null; }
        public int size() { return size; }

        /** O(1) */
        public void clear() {
            top = null;
            size = 0;
        }
    }

    // =====================================================================
    //  HabitQueue - linked-node queue (FIFO)
    // =====================================================================

    /** Queue of habit indexes. */
    public static final class HabitQueue {
        private static final class Node {
            final int task;
            Node next;
            Node(int task) { this.task = task; }
        }

        private Node head, tail;
        private int size;

        /** Adds to the back. O(1) */
        public void enqueue(int task) {
            Node node = new Node(task);
            if (tail == null) head = node; else tail.next = node;
            tail = node;
            size++;
        }

        /** Removes and returns the front. O(1) */
        public int dequeue() {
            if (head == null) throw new IllegalStateException("HabitQueue is empty");
            int task = head.task;
            head = head.next;
            if (head == null) tail = null;
            size--;
            return task;
        }

        /** Returns the front without removing it. O(1) */
        public int peek() {
            if (head == null) throw new IllegalStateException("HabitQueue is empty");
            return head.task;
        }

        public boolean isEmpty() { return head == null; }
        public int size() { return size; }

        public void clear() {
            head = null;
            tail = null;
            size = 0;
        }
    }

    // =====================================================================
    //  DayHistoryList - doubly linked list
    // =====================================================================

    /** A day node with links to the previous and next days. */
    public static final class DayNode {
        private final Day day;
        private DayNode prev, next;

        private DayNode(Day day) { this.day = day; }

        public Day day() { return day; }
        public DayNode prev() { return prev; }
        public DayNode next() { return next; }
    }

    /**
     * Days sorted by date, with a cursor on the displayed day.
     * Previous / next: O(1). Appending the newest day: O(1).
     */
    public static final class DayHistoryList {
        private DayNode head, tail, cursor;
        private int size;

        /** Inserts in date order, searching from the newest day. O(n) worst case. */
        public void insertSorted(Day day) {
            DayNode node = new DayNode(day);
            size++;
            if (head == null) { head = node; tail = node; cursor = node; return; }
            DayNode at = tail;
            while (at != null && at.day.date.isAfter(day.date)) at = at.prev;
            if (at == null) { // oldest day becomes the head
                node.next = head;
                head.prev = node;
                head = node;
            } else {
                node.prev = at;
                node.next = at.next;
                if (at.next != null) at.next.prev = node; else tail = node;
                at.next = node;
            }
        }

        /** The displayed day, or null if the list is empty. */
        public Day current() { return cursor == null ? null : cursor.day; }

        public boolean hasPrevious() { return cursor != null && cursor.prev != null; }
        public boolean hasNext() { return cursor != null && cursor.next != null; }

        /** Moves to the previous day. O(1) */
        public boolean movePrevious() {
            if (!hasPrevious()) return false;
            cursor = cursor.prev;
            return true;
        }

        /** Moves to the next day. O(1) */
        public boolean moveNext() {
            if (!hasNext()) return false;
            cursor = cursor.next;
            return true;
        }

        /** Finds a day by date, newest first. O(n) */
        public Day find(LocalDate date) {
            DayNode node = locate(date);
            return node == null ? null : node.day;
        }

        /** Moves the cursor to a date. O(n) */
        public boolean moveTo(LocalDate date) {
            DayNode node = locate(date);
            if (node == null) return false;
            cursor = node;
            return true;
        }

        private DayNode locate(LocalDate date) {
            for (DayNode n = tail; n != null; n = n.prev) {
                if (n.day.date.equals(date)) return n;
                if (n.day.date.isBefore(date)) break;
            }
            return null;
        }

        /** Oldest day, the start of the list. */
        public DayNode first() { return head; }
        public int size() { return size; }
        public boolean isEmpty() { return head == null; }

        public void clear() {
            head = null;
            tail = null;
            cursor = null;
            size = 0;
        }
    }

    // =====================================================================
    //  PlantBST - binary search tree
    // =====================================================================

    /**
     * Binary search tree of plants keyed by int (Species.ordinal in the app).
     * Search, insert and remove: O(log n) average, O(n) worst case.
     */
    public static final class PlantBST {
        private static final class Node {
            int key;
            Plant plant;
            Node left, right;
            Node(int key, Plant plant) { this.key = key; this.plant = plant; }
        }

        private Node root;
        private int size;

        /** Inserts a plant, replacing any with the same key. */
        public void insert(int key, Plant plant) {
            root = insert(root, key, plant);
        }

        private Node insert(Node node, int key, Plant plant) {
            if (node == null) { size++; return new Node(key, plant); }
            if (key < node.key) node.left = insert(node.left, key, plant);
            else if (key > node.key) node.right = insert(node.right, key, plant);
            else node.plant = plant;
            return node;
        }

        /** Returns the plant for a key, or null. */
        public Plant find(int key) {
            Node node = root;
            while (node != null) {
                if (key == node.key) return node.plant;
                node = key < node.key ? node.left : node.right;
            }
            return null;
        }

        public boolean contains(int key) { return find(key) != null; }

        /** Removes a key and returns its plant, or null. */
        public Plant remove(int key) {
            Plant[] removed = new Plant[1];
            root = remove(root, key, removed);
            return removed[0];
        }

        private Node remove(Node node, int key, Plant[] removed) {
            if (node == null) return null;
            if (key < node.key) node.left = remove(node.left, key, removed);
            else if (key > node.key) node.right = remove(node.right, key, removed);
            else {
                removed[0] = node.plant;
                size--;
                if (node.left == null) return node.right;
                if (node.right == null) return node.left;
                Node successor = node.right; // in-order successor
                while (successor.left != null) successor = successor.left;
                node.key = successor.key;
                node.plant = successor.plant;
                node.right = removeMin(node.right);
            }
            return node;
        }

        private Node removeMin(Node node) {
            if (node.left == null) return node.right;
            node.left = removeMin(node.left);
            return node;
        }

        /** Plant with the smallest key. O(h) */
        public Plant min() {
            if (root == null) return null;
            Node node = root;
            while (node.left != null) node = node.left;
            return node.plant;
        }

        /** Plant with the largest key. O(h) */
        public Plant max() {
            if (root == null) return null;
            Node node = root;
            while (node.right != null) node = node.right;
            return node.plant;
        }

        public int size() { return size; }
        public boolean isEmpty() { return root == null; }
        public int height() { return height(root); }

        private int height(Node node) {
            return node == null ? 0 : 1 + Math.max(height(node.left), height(node.right));
        }

        public void clear() {
            root = null;
            size = 0;
        }
    }
}
