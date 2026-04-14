---
description: Cancel the active Ralph Loop
---

1. Stop the loop and clear state:
```powershell
Remove-Item .gsd/ralph-loop.state.json -ErrorAction SilentlyContinue
echo "🛑 Ralph Loop Canceled."
```
