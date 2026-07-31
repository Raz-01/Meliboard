    # 🎹 MeliBoard — Week 1 Guide
> **March 30 – April 5, 2026**
> **Theme:** Foundations — Kotlin, Android project structure, how keyboards work, FastAPI basics

---

## What This Week Is About
By end of Week 1 you should understand how Android keyboard apps work at a system level, be comfortable reading and writing basic Kotlin, and have a FastAPI backend skeleton running locally. You are not building a working keyboard this week — you are laying the knowledge foundation so Week 2 doesn't break you.

---

## 📅 DAY 1 — Monday, Mar 30
### Environment Setup + First Android Project

**What to figure out:**
- Getting Android Studio, VS Code, Git and Python all confirmed working together
- Creating your first Android project in Kotlin
- Understanding what the generated files and folders actually mean
- Pushing your project to GitHub for the first time

**Resources:**
- 📺 [Android Studio Setup for Beginners (2024)](https://www.youtube.com/watch?v=EExSSotojVI) — Philipp Lackner
- 📺 [Your First Android App in Kotlin](https://www.youtube.com/watch?v=BBWyXo-3JDo) — Philipp Lackner
- 📖 [Android Studio official getting started guide](https://developer.android.com/studio/intro)

**Content hint:** Your audience wants to see where you're starting from. A Day 1 post that shows your setup, names the project, and states clearly what you're building — with your GitHub link — is a strong opener.

---

## 📅 DAY 2 — Tuesday, Mar 31
### Kotlin Fundamentals

**What to figure out:**
- Variables, functions, classes, control flow
- Null safety — this is one of Kotlin's biggest selling points and you'll use it constantly
- Data classes and when to use them
- Lambdas — they're everywhere in Android code, get comfortable with the syntax

**Resources:**
- 📺 [Kotlin Course for Beginners](https://www.youtube.com/watch?v=EExSSotojVI) — Philipp Lackner (full beginner series, pick the relevant episodes)
- 📺 [Kotlin in 100 Seconds](https://www.youtube.com/watch?v=xT8oP0wy-A0) — Fireship (quick mental model)
- 📖 [Kotlin official basic syntax docs](https://kotlinlang.org/docs/basic-syntax.html)
- 📖 [Kotlin Koans](https://play.kotlinlang.org/koans/overview) — interactive exercises, great for hands-on practice

**Content hint:** Kotlin null safety is genuinely interesting to non-developers too. A short post explaining what null safety is and why it matters (with a simple real-world analogy) tends to do well.

---

## 📅 DAY 3 — Wednesday, Apr 1
### How Android Keyboards Work (InputMethodService)

**What to figure out:**
- The difference between an Activity, a Service, and a View in Android — keyboards are Services, not Activities
- What `InputMethodService` is and its lifecycle methods
- How keyboards insert text into other apps (`commitText`)
- How keyboards read highlighted/selected text (`getSelectedText`) — this is the core of MeliBoard's AI feature
- How to declare a keyboard service in the Android Manifest

**Resources:**
- 📺 [How to Create a Custom Keyboard in Android](https://www.youtube.com/watch?v=0tDMKwMpxJ0) — highly recommended, watch this fully
- 📖 [InputMethodService official Android docs](https://developer.android.com/reference/android/inputmethodservice/InputMethodService) — read this slowly, don't skim
- 📖 [Creating an Input Method — Android guide](https://developer.android.com/develop/ui/views/touch-and-input/creating-input-method)

> ⚠️ **Important:** This is the most important day of Week 1. If you only deeply study one thing this week, make it this. Everything in Weeks 2 and 3 builds directly on understanding how `InputMethodService` works.

**Content hint:** "How does a keyboard app actually work on Android?" is a genuinely interesting educational post. Most people have no idea keyboards are system-level services. Teaching what you just learned the same day you learn it is a powerful content format.

---

## 📅 DAY 4 — Thursday, Apr 2
### Kotlin OOP + Android UI Basics

**What to figure out:**
- Kotlin classes, inheritance, interfaces, and the `override` keyword
- Companion objects — Kotlin's way of doing static methods
- How Android UI is built — the difference between building UI in XML vs programmatically in code
- Core Android View types you'll need: `LinearLayout`, `Button`, `TextView`, `GridLayout`
- Android measurement units: `dp`, `sp`, `px` — and why `dp` is what you'll almost always use

**Resources:**
- 📺 [Android UI Fundamentals](https://www.youtube.com/watch?v=lyR5nEAzMaM) — Philipp Lackner
- 📺 [Kotlin OOP Full Guide](https://www.youtube.com/watch?v=-pKnpEXGCX8) — Philipp Lackner
- 📖 [Layouts in Android docs](https://developer.android.com/develop/ui/views/layout/declaring-layout)

**Content hint:** A simple post showing your keyboard service now appearing in Android's keyboard settings (even if it's blank) makes for a great visual moment — screenshot or short screen recording.

---

## 📅 DAY 5 — Friday, Apr 3
### Kotlin Coroutines

**What to figure out:**
- What a coroutine is and why Android needs them (you can't make network calls on the main thread)
- `suspend` functions — what they are and when to use them
- `CoroutineScope`, `launch`, and `async`
- `Dispatchers.IO` vs `Dispatchers.Main` — when to use each
- `withContext()` — how to switch between dispatchers safely

**Resources:**
- 📺 [Kotlin Coroutines Full Guide for Android](https://www.youtube.com/watch?v=ShNhJ3wMpvQ) — Philipp Lackner (this is the definitive one, watch it fully)
- 📺 [Coroutines in 4 minutes](https://www.youtube.com/watch?v=ne6CD1ZhAI0) — quick overview first if you want context before the deep dive
- 📖 [Coroutines official guide](https://kotlinlang.org/docs/coroutines-overview.html)

> 💡 You don't need to master coroutines today — just understand the mental model. You'll actually wire them up in Week 3 when you make real API calls.

---

## 📅 DAY 6 — Saturday, Apr 4
### Python FastAPI Backend Basics

**What to figure out:**
- What FastAPI is and why it's used for AI/ML backends
- How to set up a Python virtual environment on Windows
- Creating API endpoints — GET and POST
- Pydantic models — how FastAPI validates request and response data
- Running a local server and testing endpoints using FastAPI's built-in `/docs` page

**Resources:**
- 📺 [FastAPI for Beginners — Full Course](https://www.youtube.com/watch?v=SORiTsvnU28) — Tech With Tim
- 📺 [FastAPI in 60 seconds](https://www.youtube.com/watch?v=0RS9W8MtZe4) — Fireship (mental model first)
- 📖 [FastAPI official getting started docs](https://fastapi.tiangolo.com/tutorial/)

**Content hint:** FastAPI auto-generates interactive API documentation at `/docs`. A screenshot of that is a clean, visual post — it looks impressive even at the beginner stage.

---

## 📅 DAY 7 — Sunday, Apr 5
### Review + Rest + Content

**What to figure out:**
- Nothing new today — this is consolidation day
- Go back over anything from Days 1–6 that didn't fully click
- Clean up your GitHub repo: make sure your README describes what MeliBoard is, your stack, and what's coming
- Write your Week 1 recap post

**Content hint:** A weekly recap post performs consistently well in the #buildinpublic space. The format that works: what you built, what you learned, what surprised you, what's coming next week. Honest > polished.

---

## 📌 WEEK 1 MILESTONES
By Sunday you should be able to say yes to all of these:
- [ ] Android project exists, runs on emulator, is on GitHub
- [ ] You can read Kotlin code without it looking alien
- [ ] You understand what `InputMethodService` is and its core methods
- [ ] Your keyboard service is declared in the manifest and shows up in emulator settings
- [ ] A FastAPI server runs locally and you can hit an endpoint via `/docs`
- [ ] At least 3 posts published across X and LinkedIn

---

## 📣 CONTENT GUIDE — WEEK 1

| Day | Post Angle |
|---|---|
| Day 1 | Announce the project — what it is, why you're building it, your stack, GitHub link |
| Day 3 | Educational — how Android keyboards actually work (teach what you just learned) |
| Day 4/5 | Visual — screenshot or screen record of MeliBoard appearing in keyboard settings |
| Day 6 | Behind the scenes — your FastAPI backend running locally |
| Day 7 | Week 1 recap — what you built, learned, and what's next |

**Hashtags — X:** `#buildinpublic` `#AndroidDev` `#Kotlin` `#100DaysOfCode` `#MLEngineering`
**Hashtags — LinkedIn:** `#buildinpublic` `#AndroidDevelopment` `#OpenSource` `#SoftwareEngineering`

---

## 🔜 WEEK 2 PREVIEW
Week 2 is where you build the actual keyboard — rows of keys, tap-to-type, backspace, spacebar. It's the most visual week and will give you your best content moments so far. Come back on Day 7 or when you're ready.

---
*MeliBoard · Build-in-Public Challenge · Week 1 of 8*
