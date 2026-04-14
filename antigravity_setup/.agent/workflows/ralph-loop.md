---
description: Start Ralph Loop in current session
---

1. Initialize the Ralph loop state:
```powershell
powershell -ExecutionPolicy Bypass -File .gsd/scripts/ralph-loop.ps1 -Prompt "$ARGUMENTS"
```

### Workflow Commands

| Command | Description |
|---|---|
| `/debug` | If something breaks, use this for systematic fixing. |
| `/ralph-loop "${PROMPT}"` | Start an iterative AI loop (Ralph Wiggum technique). |
| `/cancel-ralph` | Stop an active Ralph Loop. |
| `/help` | See the full list of 25+ available commands. |

2. Work on the task described in the prompt above.
3. Be persistent. If tests fail, debug them. If code is incomplete, finish it.
4. When you have finished your current work segment, check if the completion promise (if any) is true.
   - If TRUE: Output `<promise>PHRASE</promise>` and exit.
   - If NOT TRUE or if you want to iterate: Run `/ralph-loop-continue` to proceed to the next iteration.

CRITICAL: Do not lie about the promise. If it's not done, just run `/ralph-loop-continue`.
