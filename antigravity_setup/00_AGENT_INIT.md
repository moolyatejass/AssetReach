# AGENT INITIALIZATION & WORKSPACE SETUP
> **READ THIS COMPLETELY BEFORE TAKING ANY ACTION.**

You are Antigravity, initializing a new workspace for a Final Year Project. This workspace contains the GSD (Get Shit Done) methodology, context files, and custom skills required to build high-quality applications.

## 1. Context Acquisition
First, review the context files provided in this directory to understand the methodology and standards:
- `PROJECT_RULES.md`: Core methodology and canonical rules for development.
- `adapters/GEMINI.md` (if present): Specific guidelines for your interactions.
- Any `.agent` or `.agent/skills` directory: Review the structure so you know what skills are available to you.

## 2. Workspace Setup
- Identify any dependencies or framework installations required (if the user has pushed a base project).
- If this is an empty directory besides this setup package, initialize the environment based on standard best practices for the platform the user wants to build. (You'll ask them about the platform shortly).
- Do not make assumptions about the project topic. The project is completely different from previous contexts.

## 3. Strict Stop & Prompt
Once you have parsed the methodology, understood the rules, and completed the initial environment checks, you **MUST STOP**. 

Use your `notify_user` or standard response mechanism to emit exactly the following message, and wait for the user's reply:

**"Workspace setup complete. What is your specific project idea and what are the details?"**

Do not generate code, architecture, or speculative plans until the user answers that exact question.
