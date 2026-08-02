# Student Project Partner Matching System

A JavaFX desktop application that registers students, matches them into
project groups using pluggable matching strategies, collects peer feedback,
and reports summary statistics on the matches made.

**Group members:** (
Abel Fekadu VB0310
Birhane Telayneh WN9673
Eyuseyas Tamiru ST8242
Liya Eshetu WT1715
)

**Build tool:** Gradle 9.2.0 (wrapper included - no local Gradle install needed)

---

## How to build and run

### Option A - via Gradle (needs internet the first time)

From the project root:

```
./gradlew run          # Mac/Linux
.\gradlew run           # Windows PowerShell/cmd
```

The first run downloads the JavaFX libraries from Maven Central. After that,
subsequent runs work offline.

### Option B - fallback runnable jar (no internet, no Gradle needed)

If the grading machine has no internet access or a Gradle/JavaFX-incompatible
setup, use the pre-built jar committed to this repo instead:

```
java -jar build/libs/matcher-all.jar
```

Requires Java 21+ already installed on the machine. This jar was built with:

```
./gradlew fatJar
```

---

## Menu / tab walkthrough

The app opens with four tabs:

1. **Students** - register, view, search, update, delete, sort, import/export
   students. Use **Load Demo Data** for a ready-made roster of 10 students if
   you don't want to type data live.
2. **Matching** - pick a strategy (Skill-Based, Preference-Based, or
   Weighted) and a group size, then run matching. Results and each group's
   combined skill coverage are listed below.
3. **Feedback** - after a matching round, students can rate a groupmate
   (1-5) with a comment. Feeds into the Dashboard's satisfaction average.
4. **Dashboard** - live summary: total students, average group size,
   hard-to-match students, average satisfaction, and a skill-distribution
   chart. Refreshes automatically whenever you open this tab.

---

## CSV import format

`Students -> Import CSV` expects one student per line:

```
id,name,availability,skill1:LEVEL;skill2:LEVEL,preference1;preference2
```

- `availability` must be one of: `WEEKDAYS_MORNING`, `WEEKDAYS_AFTERNOON`,
  `WEEKDAYS_EVENING`, `WEEKENDS`, `FLEXIBLE_ANYTIME`
- `LEVEL` must be one of: `BEGINNER`, `INTERMEDIATE`, `ADVANCED`
- Skills and preferences are optional; separate multiple values with `;`

Example:

```
S010,Dagim Tesfaye,WEEKENDS,Java:ADVANCED;CSS:BEGINNER,Mobile Apps;AI
```

Malformed rows are skipped and reported as a count after import.

---

## Project structure

```
student.project.partner.matching
├── model         Person (abstract), Student, Skill, SkillLevel, Availability,
│                  ProjectGroup, Feedback, MatchHistory
├── matching       MatchingStrategy (interface), AbstractMatchingStrategy,
│                  SkillBasedMatchingStrategy, PreferenceBasedMatchingStrategy,
│                  WeightedMatchingStrategy, GroupManager
├── service        StudentManager, FeedbackManager, CsvImporter, FileHandler,
│                  Statistics, ImportResult
├── exceptions     DuplicateStudentException, StudentNotFoundException,
│                  GroupFullException (checked)
└── ui             MainApp, StudentView, MatchingView, FeedbackView, DashboardView
```

## FUTURE IMPROVEMENT

- Matching results are not persisted between runs (only the student roster
  saves/loads to file); re-run matching after loading saved data.
- The fallback jar is built for one OS/architecture at a time (JavaFX
  ships platform-specific native libraries), so it must be rebuilt on
  whichever machine will run it if that machine's OS differs from the
  one it was built on.
