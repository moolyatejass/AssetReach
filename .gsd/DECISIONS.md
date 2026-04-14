# DECISIONS.md — Architecture Decision Records

## ADR-001: Use Firebase as Backend
**Date**: 2026-03-09
**Status**: Accepted
**Context**: Need a backend that provides authentication, database, file storage, and push notifications with minimal server-side code.
**Decision**: Use Firebase (Auth + Firestore + Cloud Storage + FCM) as the complete backend.
**Rationale**: Firebase provides all required services out of the box, has excellent Android SDK support, and eliminates the need for custom server deployment — ideal for a college project with a single developer.

## ADR-002: MVVM + Clean Architecture
**Date**: 2026-03-09
**Status**: Accepted
**Context**: Need a scalable architecture that separates concerns and follows Android best practices.
**Decision**: Use MVVM pattern with Clean Architecture layers (UI → ViewModel → Repository → Data Source).
**Rationale**: Recommended by Google, well-supported by Hilt and Jetpack libraries, and demonstrates strong software engineering skills for a final year project.

## ADR-003: Jetpack Compose for UI
**Date**: 2026-03-09
**Status**: Accepted
**Context**: Need a modern UI framework for building the application's screens.
**Decision**: Use Jetpack Compose with Material Design 3.
**Rationale**: Compose is the modern declarative UI toolkit for Android, reduces boilerplate vs XML, and is the current industry standard.
