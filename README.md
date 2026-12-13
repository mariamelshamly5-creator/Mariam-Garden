# 🌿 Mariam's Garden (حديقة مريم)

A personal habit-tracking, Salawat, and gratitude application built with **Java Swing** and **custom-implemented Data Structures from scratch**. 

Instead of traditional checklists, every daily habit, act of kindness, or moment of gratitude nurtures a specific living plant chosen for its spiritual or psychological meaning—growing through stages (**Seed → Sprout → Blooming Glow**) to form a harmonious daily ecosystem.

---

## ✨ Core Features
* **Intentional Botanical System:** Each habit grows a distinct custom-drawn plant (*Date Palm* for Quran revision, *Olive Tree* for daily prayers, *Blue Lotus* for Adhkar, *Rosemary* for learning new knowledge, *Crimson Rose* for positive actions, and *Sunflower* for daily gratitude).
* **Friday Sanctuary (ركن الجمعة):** A dedicated section combining Surah Al-Kahf reflections and a Salawat counter with multiple supplication formulas.
* **Emotional Check-In & History:** Log daily moods and browse past days' completed gardens.
* **Full Persistence:** Automatically saves and loads all gardens, reflections, and progress locally via `garden_data.txt`.

---

## 🧠 Custom Data Structures Architecture (`GardenStructures.java`)
All core data structures were implemented **from scratch** without relying on built-in Java collection libraries (`ArrayList`, `Stack`, `LinkedList`):

| Data Structure | Implementation | Time Complexity | Purpose in Application |
| :--- | :--- | :--- | :--- |
| **2D Array** (`GardenPlot`) | `Plant` | **$O(1)$** access/update | Represents the 5×5 garden grid for instant planting and plant inspection. |
| **Linked Stack** (`UndoStack`) | Custom `Node` (LIFO) | **$O(1)$** `push` / `pop` | Reverses the most recent planting or habit action cleanly. |
| **Linked Queue** (`HabitQueue`) | Custom `Node` (FIFO) | **$O(1)$** `enqueue` / `dequeue` | Tracks remaining daily habits in sequential order. |
| **Doubly Linked List** (`DayHistoryList`) | `DayNode` (`prev` & `next`) | **$O(1)$** navigation | Links daily records chronologically to browse previous and next days. |
| **Binary Search Tree** (`PlantBST`) | Keyed `Node` | **$O(\log n)$** average | Maps completed habits to their shared growing plant for fast lookup. |

---

## 🚀 How to Run
1. Clone or download this repository and extract the files.
2. Compile and run using **Java 17+**:
   ```bash
   javac -encoding UTF-8 *.java
   java MariamGardenApp
   ```
   *(Tip: Run `java MariamGardenApp --demo` to preview sample multi-day gardens).*

---

## 👩‍💻 Author
* **Mariam Elshamly**
