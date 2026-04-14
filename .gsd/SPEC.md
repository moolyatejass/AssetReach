# SPEC.md — Project Specification

> **Status**: `FINALIZED`

## Vision
AssetReach is a Lost & Found Management Android application that provides a centralized digital platform for reporting, searching, and claiming lost and found items within specific organizations. Users belong to an organization (college, office, etc.) and only interact with items reported within their organization. It replaces inefficient traditional methods (notice boards, manual reporting) with a structured, mobile-first solution.

## Goals
1. **Centralized Lost & Found Reporting** — Users can report lost items or register found items with rich details (name, category, description, date, location, optional photo).
2. **Efficient Search & Discovery** — Powerful search and filter system to quickly locate matching lost/found items by keyword, category, date, and location.
3. **Secure Claim Verification** — A claim request mechanism with admin oversight to verify ownership before items are returned.
4. **Administrative Control** — Dedicated admin module to manage reports, verify claims, remove false/duplicate entries, and maintain platform integrity.
5. **Real-time Notifications** — Push-style notifications to inform users about new items matching their reports and claim status updates.
6. **User Authentication** — Secure registration/login with role-based access (regular user vs. admin).

## Non-Goals (Out of Scope)
- Cross-institution federation (sharing data between multiple campuses)
- Real-time chat between users (communication happens through claims)
- Payment or reward system for found items
- iOS or web version (Android-only for BCA final year scope)
- Image recognition / AI-based item matching (future scope)

## Users
- **Organization Admins** — Create organizations, share join codes, manage reports, verify claims
- **Students/Staff** — Join an org by code, report lost items, browse found items, submit claim requests
- **Finders** — Register found items with details and photos within their org

## Constraints
- **Platform**: Android (API 26+, Kotlin, Jetpack Compose)
- **Backend**: Firebase (Authentication + Firestore + Cloud Storage + FCM)
- **Timeline**: Final year BCA project (focused scope)
- **Architecture**: MVVM + Clean Architecture with Repository pattern
- **UI**: Material Design 3 with Jetpack Compose

## Success Criteria
- [ ] User can register, log in, and manage profile
- [ ] User can create or join an organization using a unique code
- [ ] User can report a lost item with full details + optional photo
- [ ] User can report a found item with full details + optional photo
- [ ] Items are scoped to the user's organization
- [ ] Items are searchable by keyword, category, location, and date within the org
- [ ] User can submit a claim request on a found item
- [ ] Admin can approve/reject claim requests within their org
- [ ] Admin can delete false or duplicate reports within their org
- [ ] Notifications are sent for claim status updates
- [ ] App runs smoothly on Android devices API 26+
