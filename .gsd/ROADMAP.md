# ROADMAP.md

> **Current Phase**: All phases complete ✅
> **Milestone**: v1.0

## Must-Haves (from SPEC)
- [x] Firebase Authentication (login/register)
- [x] Organization management (create/join org)
- [x] Lost item reporting with details + photo
- [x] Found item reporting with details + photo
- [x] Org-scoped search & filter system
- [x] Claim request & verification system
- [x] Org-scoped admin management panel
- [x] Notifications

## Phases

### Phase 1: Project Foundation & Authentication
**Status**: ✅ Completed
**Objective**: Initialize Android project with Jetpack Compose, set up Firebase, implement authentication (login/register/forgot-password), and establish the base architecture (MVVM, Hilt DI, Navigation).
**Deliverables**: Working app with login/register screens, Firebase Auth integration, base navigation shell.

### Phase 1.5: Organization Module
**Status**: ✅ Completed
**Objective**: Build the organization system — users can create or join organizations using unique codes. All subsequent features are scoped to the user's organization.
**Deliverables**: Organization data model, OrgRepository, Create/Join Organization screens, OrgSetup flow after login, user-org association in Firestore.

### Phase 2: Item Reporting System
**Status**: ✅ Completed
**Objective**: Build the Lost Item and Found Item reporting modules. Users can create reports with item name, category, description, date, location, and optional photo upload to Firebase Storage. All items are tagged with the user's organization ID.
**Deliverables**: Report Lost Item screen, Report Found Item screen, Firestore data model with orgId, photo upload flow, org-scoped item listing on home feed.

### Phase 3: Search, Filter & Item Details
**Status**: ✅ Completed
**Objective**: Implement search and filter functionality (keyword, category, location, date range). Build item detail screen with full information display.
**Deliverables**: Search bar with real-time filtering, category/location filter chips, item detail screen, "My Reports" section.

### Phase 4: Claim System & Admin Module
**Status**: ✅ Completed
**Objective**: Implement the claim request flow (user submits claim with proof), admin verification/approval/rejection, and the full admin management panel.
**Deliverables**: Claim request form (inline in ItemDetailScreen), admin dashboard with Claims (approve/reject) and Reports (delete) tabs, conditional Admin tab in bottom nav for admin users, status tracking.

### Phase 5: Notifications, Polish & Testing
**Status**: ✅ Completed
**Objective**: Implement Firebase Cloud Messaging for notifications, add animations and polish, comprehensive testing, and final bug fixes.
**Deliverables**: Push notifications, UI polish, edge case handling, APK build, documentation.
