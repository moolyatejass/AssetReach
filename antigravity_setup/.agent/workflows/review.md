---
description: Run CodeRabbit AI code review on your changes
argument-hint: [all|committed|uncommitted] [--base <branch>]
---

1. Check if CodeRabbit CLI is available (via WSL):
```powershell
wsl coderabbit --version
```

2. If the above fails, inform the user they need to install WSL and the CodeRabbit CLI.

3. Run the review:
```powershell
$Type = if ("$ARGUMENTS" -match "committed") { "committed" } elseif ("$ARGUMENTS" -match "uncommitted") { "uncommitted" } else { "all" }
wsl coderabbit review --plain -t $Type
```

4. Group findings by severity and present them to the user.
5. Offer to fix critical issues.
