# BD Bar Council Prep
**বাংলাদেশ বার কাউন্সিল প্রস্তুতি**

- **App ID:** `com.jadidmollik.barcouncilprep`
- **Developer:** Jadid Mollik
- **Institution:** Independent University Bangladesh (IUB)

## Features
- **Bilingual (English & বাংলা):** Toggle cleanly between English and Bangla across UI, Acts, topics, MCQs, citations, and explanations with bundled `Inter` and `Hind Siliguri` fonts.
- **7 Core Laws Question Bank (181+ High-Yield MCQs):** Modular files for CPC 1908, CrPC 1898, Penal Code 1860, Evidence Act 1872, Specific Relief Act 1877, Limitation Act 1908, and Bar Council Order & Rules 1972.
- **Non-Repeating Exam Engine:** Tracks attempted questions locally so no question repeats across exams; shuffles both question and A/B/C/D option order.
- **Strict One-Click Lock-In Mode:** Selecting an option immediately locks it with no undo/deselect, while hiding correctness until submission.
- **Flexible Exam Setup:** Topic-wise, Full Act, or Multi-Act Mock exams with custom counts, timers (amber < 5m, red < 1m, auto-submit at `00:00`), practice mode, and optional `-0.25` negative marking.
- **Post-Submission Review & History:** Score dashboard, filters (`All`, `Wrong Only`, `Correct Only`, `Unanswered`), Section/Order/Rule citations, explanations, Retake Wrong Questions, and persistent history.
- **PDF Import & JSON Tools:** Offline PDF text extraction (`pdfbox-android`) with smart English/Bangla MCQ parsing, draft editor, Study Reader, and unlimited JSON import/export.
- **Light / Dark Mode:** Deep Legal Navy (`#0F2942`) & Warm Brass Gold (`#C5A059`) theme saved locally.

## How to Download the APK from GitHub Actions
1. Push this repository to GitHub (`main` or `master` branch).
2. Open the repository on GitHub and click the **Actions** tab.
3. Select the latest **Build Android APK** workflow run (or click **Run workflow** manually via `workflow_dispatch`).
4. Once the build finishes with a green checkmark, scroll down to the **Artifacts** section.
5. Click **`bd-bar-council-prep-debug-apk`** to download the zip containing `app-debug.apk`.
6. Extract the zip, transfer `app-debug.apk` to your Android phone, and install it.
