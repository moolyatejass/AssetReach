# PROJECT_RULES.md — Canonical Methodology rules

> **System Goal**: Professional, spec-driven, iterative development.

---

## 1. Core Principles

1.  **Plan Before You Build**: Never write code without an approved technical plan (usually `TECHNICAL_PLAN.md` or as part of a GSD `/plan`).
2.  **State Is Sacred**: Always update `STATE.md` after every significant task or at the end of a session.
3.  **Context Hygiene**: Keep chat history focused. If complexity grows, perform a "State Dump" and fresh session.
4.  **Verification Empirically**: Every task is incomplete until it is proven to work with tests or logs. No "it should work."

---

## 2. GSD (Get Shit Done) Workflow

Agents MUST follow these phases when building features:

- **Phase 1: Planning**: Decompose requirements into a `ROADMAP.md` and a specific technical plan.
- **Phase 2: Execution**: Implement tasks one-by-one with atomic commits.
- **Phase 3: Review**: Audit code for quality and security.
- **Phase 4: Verification**: Run automated and manual tests to prove correctness.

---

## 3. Ralph Loop (Iterative Logic)

For complex, non-deterministic tasks (debugging, complex refactors):

- **Persistence**: Work iteratively until the goal is met.
- **Completion Promise**: Only output the agreed-upon `<promise>` tag when the task is 100% verified.
- **State Management**: Use `.gsd/ralph-loop.state.json` to track iterations.

---

## 4. State Management Standards

- **`STATE.md`**: Tracks high-level progress, current blockers, and next steps.
- **`ROADMAP.md`**: Tracks phases and overall project status.
- **Atomic Commits**: `feat(scope): task description` format preferred.

---

## 5. Failure Guardrails (The 3-Strike Rule)

> **CRITICAL**: If a command fails 3 times with the same error, STOP.

- **Do NOT** brute-force system permissions, ACLs, or OS-level settings.
- **Do NOT** retry the same failing command in a loop.
- **DO** report the error clearly to the user and ask them to fix it manually.
- **DO** move on to other tasks that don't depend on the blocked action.

### Common Traps to Avoid:
| Trap | Correct Response |
|:---|:---|
| `git add` fails with "Permission denied" | Tell user to fix permissions manually. Do not touch ACLs. |
| File locked by another process | Tell user to close the locking application. |
| Network/API timeout | Retry once, then report and skip. |

---

## 6. Agent-Specific Integration

This file is the source of truth. Agent-specific rules (like `.cursorrules`, `CLAUDE.md`, `.windsurfrules`) should point to this file and enhance it with platform-specific instructions.
