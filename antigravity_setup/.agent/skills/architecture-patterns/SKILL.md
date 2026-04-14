---
name: architecture-patterns
description: "Implement proven architecture patterns including Clean Architecture, Hexagonal Architecture, and Domain-Driven Design for building maintainable, testable, and scalable systems."
risk: unknown
source: community
---

# Architecture Patterns

Master proven architecture patterns including Clean Architecture, Hexagonal Architecture, and Domain-Driven Design to build maintainable, testable, and scalable systems.

## Use this skill when

- Designing new systems from scratch
- Refactoring monolithic applications for better maintainability
- Establishing architecture standards for your team
- Migrating from tightly coupled to loosely coupled architectures
- Implementing domain-driven design principles
- Creating testable and mockable codebases
- Planning module decomposition

## Do not use this skill when

- You only need small, localized refactors
- The system is primarily a simple CRUD without architectural complexity
- You need implementation details without architectural design

## Instructions

1. Clarify domain boundaries, constraints, and scalability targets.
2. Select an architecture pattern that fits the domain complexity.
3. Define module boundaries, interfaces, and dependency rules.
4. Provide migration steps and validation checks.

## CineGuide-Specific Architecture

For CineGuide, we use a **modular Clean Architecture** approach:

```
:app (presentation entry point)
  ├── depends on → :feature-camera
  ├── depends on → :feature-projects
  ├── depends on → :feature-assistant
  │
  └── features depend on →
        ├── :core-data (repository pattern, Room DB)
        └── :core-ai (Gemini API, prompt engineering)
```

### Dependency Rule
- **Features** can depend on **core** modules
- **Core** modules must NOT depend on features
- **Features** must NOT depend on each other
- **:app** orchestrates navigation between features

### Layer Separation within Modules
```
Each feature module:
  ├── ui/        → Composables (View layer)
  ├── viewmodel/ → ViewModels (Presentation logic)
  └── (uses repositories from :core-data)

Core modules:
  ├── entity/     → Data classes / Room entities
  ├── dao/        → Data Access Objects
  ├── repository/ → Repository pattern (abstraction over data sources)
  └── di/         → Hilt modules for dependency injection
```
