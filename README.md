# GENESIS 22 — Android App

Native Android application (Kotlin, Jetpack Compose, Material 3) for **GENESIS 22** (SUST 36th Batch · Department of Genetic Engineering and Biotechnology, 22nd Batch).

## Features
- **Home Dashboard**: Live next-class countdown, next SUST student bus ETA, upcoming exams & pending tasks summary, latest department notice, workspace tool shortcuts, and academic holiday strip.
- **Class Routine**: Live class console, Day Focus & Weekly Board views, Theory/Lab filters, cloud-synced personal room/note overrides, and `.ics` calendar export.
- **SUST Bus Tracker**: 36 daily trips across 22 city stops with home-stop ETA predictions, wave/direction filters, pinned routes, text sharing, and offline PNG schedule export.
- **Academic Hub**:
  - **OBE Syllabus**: Complete 8-semester GEB curriculum (75 courses, 162 credits) with search, filters, and detailed course outcomes/contents.
  - **Study Planner**: Pomodoro focus timer, study task checklist, exam countdowns, and 75% attendance advisor per course.
  - **GPA / CGPA Calculator**: Official SUST grading scale, SGPA/CGPA calculations, Canvas SGPA trend graph, saved semester records, and target CGPA planner.
  - **Academic Calendar, Program Overview & Exam Simulator**: Nov 2026–Jun 2027 holiday grid, GEB PEOs/POs/rules, practice quizzes, and 2-streak wrong-question mastery notebook.
- **Studios & Batch Services**:
  - **Cover Page Maker**: 10 academic cover templates, 5 color palettes, 5 font styles, Photo Picker crest support, live A4 preview, and native PDF export.
  - **DNA ID Card Studio**: UTF-8 to 2-bit DNA sequence encoder, UV gel electrophoresis visualizer, 3D flip card with verification QR code, and PNG export.
  - **Batch Funds Ledger**: Contribution & expense tracking with bKash/Nagad QR dialog and admin ledger controls.
  - **Notice Board, Library, Faculty Directory, Community Help Desk & Batch Gallery**.
- **Google Sign-In & Cloud Sync**: Credential Manager Google Sign-In backed by Firebase Authentication and Firestore (`students/{uid}`, `hub_public/live_state`, `help_submissions/{id}`).
