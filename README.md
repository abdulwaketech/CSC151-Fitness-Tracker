# FitTrack — Fitness Tracker (Desktop GUI)

**CSC 151 Java Final Group Project**  
**Group members:** Abdul Memon and Yusupha Faal

## What is this?

FitTrack is a simple, **graphical Java Swing desktop application** to track food, calories, protein, carbohydrates, fat, and cardio/strength workouts. It was created to keep the essentials easy to access during a fitness or weight-loss journey without confusing menus, subscriptions, or an account. **This is a real windowed desktop application, not a text/console menu.**

### Features
- **Dashboard** with graphical colored progress bars, percentages, and an over-goal warning. Example: 2,100 / 2,000 kcal = **105%** and **100 kcal over**.
- **Food Diary** for breakfast, lunch, dinner, and snacks; manually enter food calories and macros, view and delete entries.
- **Workout Tracker** for cardio (minutes and distance in km) and strength (minutes, sets, and reps); view and delete entries.
- **Progress** table showing calories, macros, and workout minutes on saved dates; select a day to open its dashboard.
- **Goals** page for changing calorie and macro targets and display name.
- **Save and reload** records to a local text file automatically whenever an entry/goal changes.

**Design scope:** Users enter nutrition values manually. There is no online food database, login, paid feature, exercise calorie estimation, or phone app. Logging more than a daily goal does not block new entries.

## Requirements
- A **Java Development Kit (JDK) 21** is recommended. (The program uses standard JDK Java Swing; no downloads, Maven, Gradle, external libraries or other dependencies.)
- Windows, macOS, or Linux with a desktop environment.

## Method A: Run in IntelliJ IDEA (easiest)
1. Extract the ZIP.
2. In IntelliJ, choose **File > Open** and select the extracted `CSC151_Fitness_Tracker_Desktop_App` folder.
3. If prompted, choose **Trust Project** and configure the JDK under **File > Project Structure > Project > SDK** (Java 21 recommended).
4. If IntelliJ does not automatically recognize `src` as a source folder, right-click `src` > **Mark Directory as > Sources Root**.
5. Open **`src/FitnessTrackerGUI.java`**.
6. Click the green Run triangle next to **`public static void main(String[] args)`** and choose **Run 'FitnessTrackerGUI.main()'**.
7. A **separate graphical application window** opens; the Run console is used only to start it.

**If you already have an older text-based IntelliJ project:** Either create/open this as a *separate* project (recommended), or replace the old source files with the `src` contents of this version and run **`FitnessTrackerGUI`**, not `FitnessTracker`. The old console version is **not included** in this updated project.

## Method B: Run from Windows Command Prompt
Open CMD in the extracted project root (the directory containing `src`), then run:

```cmd
javac -encoding UTF-8 src\*.java
java -cp src FitnessTrackerGUI
```

On macOS/Linux Terminal, use:

```bash
javac -encoding UTF-8 src/*.java
java -cp src FitnessTrackerGUI
```

The app opens in a desktop window. `java` and `javac` must be installed and accessible from the terminal. **No `.bat` file is required or included.**

## Sample demo for presenting
1. Open **Goals** and set daily targets to **2,000 kcal, 150 g protein, 200 g carbs, 65 g fat**.
2. On **Food Diary**, enter three foods for one date:

   | Meal | Food | Calories | Protein | Carbs | Fat |
   |---|---|---:|---:|---:|---:|
   | Breakfast | Eggs and toast | 450 | 35 | 45 | 14 |
   | Lunch | Chicken rice bowl | 900 | 65 | 90 | 30 |
   | Dinner | Dinner plate | 750 | 45 | 75 | 21 |

3. Under **Workouts**, add **Treadmill** (Cardio, 25 min, 3.5 km), then **Bench Press** (Strength, 30 min, 3 sets, 10 reps).
4. Open **Dashboard**: **2,100 kcal / 2,000 kcal (105%)**, **100 kcal over**, **145 g protein**, **210 g carbs**, **65 g fat**, **55 min workouts**.
5. Open **Progress** to compare dates. Close and reopen the app to demonstrate the saved data reloads.

These example entries are intended only for testing and demonstration.

## Java concepts from the project proposal

| Required concept | How our application meaningfully uses it |
|---|---|
| Classes and objects (mandatory) | `User`, `Food`, `DailyLog`, and workout objects store and organize actual tracked information using constructors and private fields. |
| Exception handling (mandatory) | `try/catch` safely parses numeric/date input and handles file errors; input constraints prevent invalid values. |
| Collections — ArrayList | `DailyLog` holds a changing number of food and workout objects; the app stores a list of days. |
| Inheritance and polymorphism | `CardioWorkout` and `StrengthWorkout` extend abstract `Workout` and provide their own `getDescription()` implementation. |
| Bonus: File I/O | `DataManager.save()` and `.load()` persist entries across app sessions. |
| Bonus: Abstract class | `Workout` is an abstract parent of both concrete workout types. |

### Source files
- `FitnessTrackerGUI.java` — Swing window, navigation, forms, graphical progress bars, validation and dashboard.
- `User.java` — user display name and goals.
- `Food.java` — individual diary entries.
- `DailyLog.java` — ArrayLists for each calendar day's foods and workouts, total calculations.
- `Workout.java` — abstract parent class for workouts.
- `CardioWorkout.java` — cardio subtype with distance.
- `StrengthWorkout.java` — strength subtype with sets and reps.
- `DataManager.java` — local text file persistence.

## Saved information and GitHub
- The app writes `fittrack_data.txt` in its working directory when you first save an entry or goals. The location is usually the IntelliJ project root when running inside IntelliJ, or your current directory when using CMD.
- This file contains real user-entered food/workout data, so **do not upload it to GitHub**. Keep it private and do not commit it to GitHub.
- This repository contains the required `src/` Java files and `README.md`. No compiled `.class` files, IntelliJ `.idea/` folder, `.jar`, or presentation are required to compile the source.

**Deadline:** Both group members must individually submit the public repository link to Blackboard by **Wednesday, December 2, 2026, at 11:59 PM**. Do not make repository changes after the deadline, including presentation changes, or the group will incur a 10-point deduction under the assignment instructions.
