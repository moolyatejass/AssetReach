# AssetReach - Project Documentation

## 1. Project Synopsis
AssetReach is a comprehensive Android application designed to streamline the lost & found process within organizations (such as colleges, corporate offices, and institutions). The traditional approach to managing lost items often involves fragmented communication—like notice boards or unofficial chat groups—leading to unclaimed assets and inefficient recovery. AssetReach centralizes this workflow by providing a dedicated digital platform where users can securely report lost or found items, search through an active inventory, and submit claims. 

### 1.1 Purpose:
The main purpose of AssetReach is to digitize and standardize the lost and found process, ensuring that dropped or misplaced items are quickly, safely, and verifiably returned to their rightful owners within a specific organizational context.

### 1.2 Goals:
*   [Goal 1] Eliminate the reliance on inefficient, fragmented communication channels for lost items.
*   [Goal 2] Provide a secure claiming process that prevents fraudulent claims and protects user privacy.
*   [Goal 3] Offer organizational admins the tools necessary to oversee inventory and verify the return of items.

### 1.3 Intended Audience:
The target audience includes students, employees, and faculty within specific institutions or corporate offices who need a reliable way to report or recover items, as well as designated administrators responsible for overseeing the organization's facilities.

## 2. Project Objectives
### 2.1 Centralized Tracking
To provide a single, unified NoSQL database (Firebase) for reporting and tracking all lost and found items within a specific organization in real-time.

### 2.2 Organization Scoping
To prevent "organization sprawl" by implementing a structured Invite-Code system that ensures users only see and interact with items relevant to their specific institution or department.

### 2.3 Streamlined Claim Verification
To facilitate a secure and verifiable process for users to claim found items, including an Admin review step before sensitive contact information is fully revealed.

## 3. Project Outline
### 3.1 User Onboarding & Auth Module
Handles user registration, login, and the critical step of either creating a new organization (for Admins) or joining an existing one via an Invite Code.

### 3.2 Reporting & Inventory Module
Allows users to submit detailed reports of lost or found items (including names, descriptions, and categories) and provides a searchable, real-time feed of all active items within their organization.

### 3.3 Claim & Admin Verification Module
Manages the lifecycle of an item after it is found. Users submit claims, and Administrators use a dedicated dashboard to review the claimant's details and approve or reject the request, ultimately facilitating the successful return of the item.

### 3.4 Flow Diagram:
*[Insert a flow diagram illustrating the navigation from Login -> Organization Selection -> Home Dashboard -> Item Details -> Claim Submission -> Admin Approval]*

## 4. Technologies Used
*   **Programming Language:** Kotlin
*   **Development Platform:** Android (Minimum SDK 24, Target SDK 34)
*   **Database:** Firebase Firestore (NoSQL) & Firebase Authentication
*   **Other Tools:** Jetpack Compose (Declarative UI), MVVM Architecture, Hilt/Dagger (Dependency Injection), Kotlin Coroutines & Flow.

## 5. Screenshots
*[Insert screenshots of the mobile application. Provide captions or annotations where necessary.]*
*   [Screenshot 1: User Login & Organization Onboarding]
*   [Screenshot 2: Home Dashboard showing Lost/Found feed]
*   [Screenshot 3: Item Reporting Form]
*   [Screenshot 4: Item Details & Claim Submission]
*   [Screenshot 5: Admin Dashboard for Claim Verification]

## 6. Project Features
### 6.1 Feature 1: Organization-Scoped Environments
Users are strictly segregated into "Organizations" using unique invite codes, ensuring that the item feed is highly relevant and private to their specific community (e.g., a specific college campus).

### 6.2 Feature 2: Dual Reporting Streams & Robust Search
Dedicated workflows for both reporting a "Lost" item and a "Found" item. All items can be easily searched by name, category, or date reported directly from the main dashboard.

### 6.3 Feature 3: Secure Claim Management System
A structured flow where users submit formal claims on found items. The claim pends in an Admin Dashboard. Only upon Admin approval is the finder's contact data (like phone number) revealed to the claimant, ensuring privacy and security.

## 7. User Guide
### Installation Instructions:
*   **Step 1:** Download the AssetReach APK or install it from the provided distribution channel.
*   **Step 2:** Open the application and grant any necessary permissions (e.g., Internet, Camera for photos).
*   **Step 3:** Register for a new account using your email address and password.

### User Interface Guide:
*   **Onboarding:** Upon first login, select "Join Organization" and enter your institution's invite code.
*   **Home Screen:** Browse the feed of active items. Use the top search bar to find specific assets.
*   **Reporting:** Tap the "+" or "Report" button, fill in the item details, select "Lost" or "Found", and submit.
*   **Claiming an Item:** Tap on an item in the feed to view its details. If it's yours, tap "Claim", provide verification info, and wait for the Admin to approve it. Check back for contact details once approved.

## 8. Conclusion
Developing AssetReach highlighted the importance of real-time data synchronization and structured user scoping in mobile applications. By leveraging Firebase Firestore and Jetpack Compose, the app delivers a responsive, modern experience. The primary challenge was designing a secure claim verification flow that balances user privacy with the need for effective item recovery, which was successfully solved by introducing the Admin Module and organization invite codes.

## 9. References
*   [Reference 1] Android Developers Documentation: Jetpack Compose and MVVM guidelines. (https://developer.android.com/docs)
*   [Reference 2] Firebase Documentation: Authentication and Firestore configuration. (https://firebase.google.com/docs)
*   [Reference 3] Kotlin Language Reference: Coroutines and state flow management. (https://kotlinlang.org/docs/home.html)
