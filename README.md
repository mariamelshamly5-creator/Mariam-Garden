# 🌿 Mariam's Garden | حديقة مريم

A Java Swing desktop habit builder where every habit grows a plant in your garden. The app's interface is in Arabic.

## The Problem

I'm someone who loves building healthy habits, but honestly, consistency is hard for me and I don't stick to things easily. Lately I had also been feeling that all my days looked the same. I wasn't enjoying anything, and each day passed like the one before it, with no real difference or joy.

So I needed a system made specifically for Mariam, not just a number counter or a dry to-do list like the existing apps. I wanted something that reminds me of the things that truly make a difference in my day: going to the Kuttab (Quran school) every day to strengthen my memorization, keeping up my prayers and adhkar, learning something new that enlightens my mind, doing something positive with Mom or keeping in touch with relatives and getting out of my room, and most importantly, pausing to notice a particular blessing in my day and thanking God for it, so I can feel content and happy again.

That's where the idea of "Mariam's Garden" came from. Instead of counting lifeless numbers, I plant and care for living plants. Every habit or dhikr grows a plant with a personal or religious meaning, so at the end of the day I see a whole garden that grew because of me, and I feel that I really accomplished something and filled my day well.

## Habits and Their Plants

| Habit | Plant |
|---|---|
| Kuttab and Quran memorization | Palm tree |
| The five daily prayers | Olive tree |
| Morning and evening adhkar | Blue lotus |
| New knowledge | Rosemary |
| Good deeds and kindness | Rose |
| Surah Al-Kahf | Jasmine |
| Gratitude | Sunflower |
| Salawat on the Prophet ﷺ | A flower for every 7 |

## Features

- A garden that grows with every habit. Click a plant to see its meaning.
- Several notes a day for gratitude, new knowledge and good deeds, with edit and delete.
- A Friday corner with a Surah Al-Kahf reflection and a salawat counter with six formulas.
- Daily mood, plus a line about how you feel in your own words.
- Undo, and navigation between days (past days are read only).
- Everything is saved on your device. No internet or account needed.

## Technical Overview

The core data structures are written from scratch in `GardenStructures.java`:

| Structure | Used for | Complexity |
|---|---|---|
| 2D Array (`GardenPlot`) | The 5×5 garden | Access and removal O(1) |
| Stack (`UndoStack`) | Undo | push / pop O(1) |
| Queue (`HabitQueue`) | Remaining habits | enqueue / dequeue O(1) |
| Doubly Linked List (`DayHistoryList`) | Moving between days | Previous / next O(1) |
| Doubly Linked List (`NoteList`) | Daily notes | Add and remove O(1) |
| Binary Search Tree (`PlantBST`) | The shared plant of each habit | O(log n) average, O(n) worst case |

### Project Files

- `MariamGardenApp.java`: user interface and garden drawing (Java2D).
- `GardenStructures.java`: models and data structures.
- `GardenFileManager.java`: saving and loading.

Data is saved to `MariamGarden/garden_data.txt` inside your user folder.

## How to Run

You need **JDK 17** or newer.

**IntelliJ IDEA:** open the project folder and run `MariamGardenApp`.

**Terminal** (inside the project folder):

```bash
javac -encoding UTF-8 -d out *.java
java -cp out MariamGardenApp
```

> **Note:** to try the app with three days of sample data, run it with `--demo` (in IntelliJ, add it to **Program arguments**). Demo mode doesn't read or change your real data.

---

**Created by Mariam**
