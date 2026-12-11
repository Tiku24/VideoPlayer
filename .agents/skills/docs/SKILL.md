---
name: app-documentation
description: Write a beginner-friendly guide explaining an app - what it is, the problem it solves, real-world uses, why each technology was chosen, and how to build it step by step. Use this whenever the user wants to document an app or project, write a README or project guide, explain "how this app works" or "why we used X", prepare a project explanation for teammates, juniors or interviews, or help others rebuild an app, even if they never say "documentation". Works for Android (Kotlin, Java, Compose, XML) and other apps.
---

# App Documentation

Produce a guide that lets someone who has never seen the app understand it and build their own version. The reader wants to know **why** as much as **how**: code shows what was done, but rarely the reason.

## Step 1: Collect the facts

Read the project before asking anything. For Android, check:

| Look at | To learn |
|---|---|
| `settings.gradle(.kts)` | Modules |
| `build.gradle(.kts)`, `libs.versions.toml` | Libraries, versions, min and target SDK |
| `AndroidManifest.xml` | Screens, permissions, services |
| UI, ViewModel, repository and data folders | Architecture and data flow |
| Existing README, commit history | Purpose and past decisions |

For other apps, check the equivalents: dependency file, entry point, routes or screens, data layer, config.

Then ask the user only for what the files cannot tell you, in one short batch:

1. What problem does the app solve, and for whom?
2. Who will read this guide (beginner, teammate, interviewer, client)?
3. Why were the main choices made?
4. What was hard while building it?

If there is no code yet, only an idea, write the same guide as a build plan and mark it **Planned** at the top.

## Step 2: Write the guide

Save it as `APP_GUIDE.md`. Use this order, so the reader gets the purpose before the detail.

```
# [App name]
One sentence: what it does and for whom.

## 1. What is it?
Short plain-language description and main features.

## 2. Why does it exist?
The problem, how people manage without the app, and what improves.

## 3. Real-world applications
2-4 concrete situations: who uses it, when, and what they get.

## 4. Tools and why we use them
| Tool | What it is | Why used here | Alternative | Real-life comparison |

## 5. How it is structured
A Mermaid diagram of the layers, then one line per part.

## 6. How data flows
Follow one real user action from tap to screen update.

## 7. Build it step by step
For each step: goal, what to do, key code, why, how to check it works.

## 8. Run it
Requirements, setup, run and test commands.

## 9. Problems and fixes
Symptom, cause, fix.

## 10. Limits and next improvements

## 11. Glossary
Every technical term used above, one line each.
```

Skip a section only if it truly does not apply. For a small app, keep each section short.

## Writing rules

- **Plain words first.** Define a term the first time it appears.
- **Give a reason for every choice.** "We use Room" teaches nothing. "We use Room so saved notes stay available offline" does.
- **Use everyday comparisons.** For example, a repository is like a shop counter: you ask for an item without caring which shelf or warehouse it came from.
- **Keep code short.** Show the 5-20 lines that carry the idea, with the file name, not whole files.
- **Order build steps so something runs early**: setup, one screen, data, logic, polish.

## Keep it truthful

- Describe only features and libraries that are in the project or that the user confirmed. A reader who follows an invented step gets stuck.
- If a reason is your own inference, mark it "likely reason" and ask the user to confirm.
- Replace API keys, passwords, tokens and private URLs with placeholders such as `YOUR_API_KEY`.
- Do not claim a command or code sample works unless you ran it. List what was not tested.

## Step 3: Check before handing over

- Could a newcomer say what the app does after reading the first three sections?
- Does every tool in the table have a reason?
- Can the build steps be followed in order with nothing missing?
- Are all secrets removed?

Then give the user the file and list any open questions or unconfirmed points.

## Example

**Request:** "Document my expense tracker app so my juniors can build it."

**Part of the tools table:**

| Tool | What it is | Why used here | Alternative | Real-life comparison |
|---|---|---|---|---|
| Room | Library for a local database | Expenses must be saved without internet | SQLite directly (more manual code) | A notebook you always carry |
| ViewModel | Holds screen data | Totals survive screen rotation | Keeping data in the Activity (lost on rotation) | A whiteboard that stays when you turn your chair |
