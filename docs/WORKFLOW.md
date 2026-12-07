# Workflow

How the app helps you get things out of your head and get them done. It follows **Getting Things Done** (GTD), tailored to how I work.

This is a design document. It describes where the app is going, not what is built today. Open questions are marked as such.

## The five phases

| Phase | What happens | In the app |
|---|---|---|
| **1. Capture** | Everything that takes up space in your head goes out of it | The capture field → the inbox |
| **2. Clarify** | What is it, and what is the next action? | Processing the inbox, one item at a time |
| **3. Organize** | Put it on the right list | The result of processing |
| **4. Reflect** | Keep the lists up to date | Daily: empty the inbox. Weekly: review everything |
| **5. Engage** | Choose what to do now | Next actions, filtered by context and time |

## The start screen

When the app opens, it offers two choices:

- **Capture**: get a thought out of your head.
- **Process the inbox**: clarify what has been captured, one item at a time. The button shows how many items are waiting, for example «Process the inbox (12)».

More choices come later, such as **Next actions**. Each choice is its own page in the Angular app, with its own address (`/capture`, `/process`, `/next`).

## 1. Capture

- One text field. Type and press Enter. Nothing else is asked.
- Capturing must be faster than not doing it, so nothing is decided here.
- Everything lands in the **inbox**.
- **Optional: which project it belongs to.** When you empty your head, you often think about one project at a time. The project can be added while capturing, but never has to be:
  - as a prefix, the way I already write titles: `Teaching: solution for the web group`
  - later with quick syntax: `Solution for the web group +Teaching`
  - or by choosing from recent projects next to the capture field

  The project is only a **suggestion**. While processing, it is chosen in advance, and can be changed.

## 2. Clarify: processing the inbox

### The pages

| Page | Address | What it shows |
|---|---|---|
| Inbox | `/inbox` | The capture field, a **Process the inbox (5)** button, and the items, oldest first |
| Processing | `/inbox/process` | One item at a time |
| Next actions | `/next` | The todos (later grouped by context) |

The items in the inbox are not edited or ticked off there. Every decision is made while processing.

### Two ways into processing

The processing page is the same either way. Only the start and the end differ:

| Started with | After a decision |
|---|---|
| **Process the inbox** (the main call to action) | The next item appears right away, oldest first, until the inbox is empty. Then a «Done! 🎉» page |
| **Tapping one item** in the inbox | Back to the inbox overview |

### One item at a time

Processing shows **only one item**, and hides the rest, so you can focus on one decision at a time.

- In the full review, the screen shows how far you have come, for example «3 of 12».
- A close button ends the review at any time. Items not processed stay in the inbox.
- There is **no skip button**. GTD processes the inbox from the top, one item at a time, and never puts anything back, so the uncomfortable items do not stay there for weeks. Tapping a single item is the exception, for when something is urgent.

### The flowchart as a guide

While learning the method, the flowchart below can be shown **next to the item** being processed, with the current question highlighted. Each answer moves the highlight to the next question, so you see where you are in the process.

When you know the questions by heart, the flowchart can be hidden.

### The questions

```mermaid
flowchart TD
    A[What is it?] --> B{Does it need an action?}
    B -- No --> C[Trash]
    B -- No --> D[Someday/maybe]
    B -- No --> E[Reference]
    B -- Yes --> F{More than one step?}
    F -- Yes --> G[Project + its first next action]
    F -- No --> H{Less than two minutes?}
    H -- Yes --> I[Do it now → done]
    H -- No --> J{Is it mine to do?}
    J -- No --> K[Waiting for: who + follow-up date]
    J -- Yes --> L{Must it happen at a set time?}
    L -- Yes --> M[Calendar]
    L -- No --> N{Should it come back later?}
    N -- Yes --> O[Defer until a date]
    N -- No --> P{Should it repeat?}
    P -- Yes --> Q[Recurrence]
    P -- No --> R[Next actions, with a context]
```

The same, as text:

```
What is it?
│
├─ Does it need an action?
│  └─ No  → Trash  /  Someday/maybe  /  Reference
│
└─ Yes → More than one step?          → Project (+ its first next action)
         Less than two minutes?        → Do it now → done
         Is it mine to do?             → No: Delegate → Waiting for (who + follow-up date)
         Must it happen at a set time? → Calendar (date, and maybe a time)
         Should it come back later?    → Defer until a date (it reappears then)
         Should it repeat?             → Recurrence (every day / week / month …)
         Otherwise                     → Next actions, with a context (@pc, @phone …)
```

### The two-minute rule

If something takes less than two minutes, it is faster to do it than to organize it.

- The processing screen has a **two-minute countdown**.
- Start it, do the task, and tick it off. It is saved as **done** and never lands on a list.
- The countdown is a help, not a lock. You can tick it off at any time.
- When the time runs out, nothing is forced. The clock says the time is up and asks: **done anyway**, or **make it a next action**? Maybe you only forgot to watch the clock, or you are a few seconds from done.

## 3. Organize: the outcomes

Each answer in the flowchart becomes a field on the todo:

| Question | Field |
|---|---|
| Which list? | `status`: next action, waiting, someday, done |
| Which project? | `projectId` |
| Where can it be done? | context (a tag such as `@phone`) |
| A set time? | `scheduledAt` |
| When should it come back? | `deferUntil` |
| Who am I waiting for? | `waitingFor` + `followUpOn` |
| Does it repeat? | a recurrence rule |

The lists in the app are **views** of these fields:

| List | Shows |
|---|---|
| **Inbox** | Everything captured, not yet clarified |
| **Today** | What is scheduled for today, and follow-ups that are due |
| **Next actions** | What can be done now, grouped or filtered by context |
| **Waiting for** | What others are doing, sorted by follow-up date |
| **Projects** | Projects in up to three levels, each with its next actions |
| **Someday/maybe** | Ideas and things for later |

### Projects

- A project page has its own capture field. A thought that clearly belongs to a project that already exists can go **straight into it** as a next action, without passing through the inbox. It has already been clarified.
- While processing, a next action can get a **context** that says what it needs: `@email` for «Send the offer to Per», `@phone` for «Call Terje», `@pc`, `@errands`. Next actions can then be shown by context, so that when you have the phone in your hand, you see every call you need to make.

### What this means for the status

Some statuses are progress, others are where a todo lives:

```
Progress:    not started  →  in progress  →  done
Where:       next actions  /  waiting for  /  someday/maybe
```

In the **Next actions** list there are only two things to do with a todo: **tick it off** when it is done, and maybe mark that it is **in progress**. Moving a todo to *Waiting for* or *Someday/maybe* is a move to another list. It is done while processing, or in a detail view, not from a checkbox.

### Reference: the archive

Some things need no action, but are worth keeping: a manual, a source, a contract, a recipe. In GTD this is **reference material**, kept in an archive that is easy to search.

- An item goes to the archive while processing: *Does it need an action? No → Reference*.
- A reference is not a todo. It has a title and can have a note, a link, and later an attached file.
- The archive is its own list (and its own table), so it never mixes with what needs doing. It is searched, not reviewed.

## 4. Reflect

- **Daily:** empty the inbox.
- **Weekly review:** go through every list. Projects without a next action, waiting-for items to follow up, someday/maybe items to activate or drop.

## 5. Engage

Choose from *Next actions*, filtered by where you are (context), how much time you have, and how much energy you have.

## Open questions

- Is *in progress* worth keeping, or is it enough to tick things off?
- How should recurrence work: a new todo when the old one is done, or on fixed dates?
