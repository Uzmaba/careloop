# CARELOOP — Complete Project Documentation
**Version:** 1.0  
**Project type:** Android-first chronic illness management and support application  
**Status:** Project specification / implementation blueprint  
**Design direction:** Sage green, cream, and white  
**Initial audience:** People living with chronic illnesses, with configurable conditions

---

## 1. Project overview

### 1.1 Project name
**CARELOOP**

### 1.2 Product statement
CARELOOP is an Android-first companion application that helps people living with chronic illnesses organize everyday health routines, record symptoms, review personal health history, prepare for medical appointments, and selectively connect with trusted caregivers.

### 1.3 Problem statement
Living with a chronic illness involves more than attending medical appointments. People may need to remember medication schedules, monitor recurring symptoms, record changes over time, keep medical documents organized, and communicate relevant information to caregivers and healthcare professionals.

These tasks are often spread across notes, calendars, paper records, and separate applications. CARELOOP aims to bring everyday self-management tools into one accessible, privacy-conscious application.

### 1.4 Proposed solution
Provide a patient-controlled app with:
- Medication schedules and dose logging.
- Symptom and daily wellbeing journals.
- Personal health history and simple trend visualizations.
- Appointment organization and visit preparation.
- Optional caregiver connections with explicit sharing controls.
- Exportable summaries that users can choose to share with healthcare professionals.

### 1.5 Product positioning
CARELOOP is a **health organization and self-management support tool**. It is not a medical device, diagnostic system, emergency response service, or replacement for professional medical advice.

---

## 2. Product goals and non-goals

### 2.1 Goals
1. Make common health-management tasks easier to organize.
2. Make symptom logging quick and low-effort.
3. Help users review their own recorded information over time.
4. Support patient autonomy and consent-based caregiver sharing.
5. Provide an accessible interface for users who may experience fatigue, pain, or cognitive load.
6. Demonstrate strong engineering practices across Android, backend development, databases, UI/UX, testing, and DevOps.

### 2.2 Non-goals
The initial product must not:
- Diagnose diseases or infer a user's medical condition.
- Recommend medication, dosage changes, or treatment.
- Predict flare-ups or medical emergencies.
- Claim that a symptom is caused by a particular trigger.
- Replace clinicians, pharmacists, or emergency services.
- Automatically share private health information with caregivers.
- Present generated summaries as verified medical conclusions.

---

## 3. Target users and use cases

### 3.1 Primary user: Patient
A person living with one or more long-term health conditions who wants to organize routines and personal health information.

### 3.2 Secondary user: Trusted caregiver
A family member or trusted person invited by the patient to view specifically selected information or receive selected updates.

### 3.3 Healthcare professional
Not an account role in the initial MVP. A patient may export a summary and choose to share it outside the application.

### 3.4 Example user stories
- As a patient, I want to record a medication schedule so that I can see what I planned to take.
- As a patient, I want to mark a scheduled dose as taken, skipped, or missed so that my history is accurate.
- As a patient, I want to record a symptom's severity and notes so that I can discuss my experience at an appointment.
- As a patient, I want to review symptom entries by date so that I can describe changes over time.
- As a patient, I want to create an appointment and record questions for the clinician.
- As a patient, I want to invite a caregiver and choose exactly what they can see.
- As a patient, I want to export a date-limited summary that I can review before sharing.

---

## 4. Scope and phased delivery

### 4.1 MVP — first usable release
The first release should prioritize a reliable, demonstrable core:
1. Sign up, login, logout, and patient profile.
2. Home dashboard.
3. Medication creation and schedule management.
4. Dose status logging.
5. Symptom journal.
6. Daily check-in.
7. Basic history views.
8. Local medication reminders.
9. Backend persistence and authenticated APIs.

### 4.2 Release 2
- Weekly/monthly charts and descriptive summaries.
- Appointment calendar and visit-preparation notes.
- PDF or CSV export of user-selected records.
- Push notification support where appropriate.
- Improved offline handling and synchronization.

### 4.3 Release 3
- Caregiver invitation and consent workflow.
- Granular sharing permissions.
- Caregiver view of explicitly shared information.
- Audit history for sharing and access events.

### 4.4 Future possibilities (not MVP commitments)
- Health-platform integrations, subject to platform availability and consent.
- Additional accessibility and localization options.
- More advanced analytics that remain descriptive and non-diagnostic.
- Web dashboard for account and caregiver workflows.

Do not start advanced ML or medical prediction features unless separately reviewed for clinical validity, safety, privacy, and regulatory implications.

---

## 5. Technology stack

Use the following as the default stack unless a technical constraint requires a documented change.

### Android
- Kotlin
- Jetpack Compose
- Android Jetpack libraries
- Navigation Compose
- ViewModel and Kotlin coroutines/Flow
- Room for carefully scoped local persistence or caching
- WorkManager / notification scheduling for dependable background work
- Retrofit or Ktor client for backend communication
- Material 3 components, customized through a CARELOOP design system

### Backend
- Python 3
- FastAPI
- Pydantic for request/response validation
- SQLAlchemy 2.x for database access
- Alembic for schema migrations
- Pytest for automated tests

### Database
- PostgreSQL as the authoritative server database.
- Room may be used on Android for local cache/offline-friendly features.
- Do not store secrets or sensitive health data in plain-text logs.

### Authentication
- Firebase Authentication for identity and sign-in.
- The Android client obtains a Firebase ID token.
- FastAPI verifies the token using the Firebase Admin SDK.
- Backend authorization must be enforced on every protected resource. Never trust a user ID supplied by the client without matching it to the verified identity.

### Notifications
- Android local notifications for medication reminders in the MVP.
- Firebase Cloud Messaging may be added for server-originated notifications in a later phase.
- Notifications should avoid exposing sensitive health details on a lock screen by default.

### DevOps and delivery
- Git and GitHub.
- Docker and Docker Compose for local backend/database development.
- GitHub Actions for linting, automated tests, and build checks.
- Environment-based configuration.
- A deployment platform can be selected after the local MVP is stable. Never commit credentials, service-account keys, `.env` files, database dumps, or real patient data.

### UI/UX
- Figma for flows, wireframes, components, and prototypes.
- Android implementation in Jetpack Compose.
- Accessibility checks throughout development.

---

## 6. High-level architecture

```text
                 +--------------------------+
                 |       CARELOOP App       |
                 | Android / Kotlin /       |
                 | Jetpack Compose          |
                 +------------+-------------+
                              |
                     Firebase ID token
                              |
                     HTTPS REST API
                              |
                 +------------v-------------+
                 |       FastAPI            |
                 | Authentication verify    |
                 | Authorization            |
                 | Validation / Services    |
                 +------------+-------------+
                              |
                      SQLAlchemy ORM
                              |
                 +------------v-------------+
                 |       PostgreSQL         |
                 | Users / Medications      |
                 | Dose logs / Symptoms     |
                 | Check-ins / Appointments |
                 | Sharing permissions      |
                 +--------------------------+

       GitHub repository -> GitHub Actions -> Tests/build checks
                                   |
                              Docker images
```

### Architectural principles
- Use a modular Android architecture: UI, ViewModel, repository, and data source layers.
- Keep business rules out of Compose UI components.
- Keep API route handlers thin; put domain logic in service modules.
- Use database migrations rather than manually changing production schemas.
- Use HTTPS for all deployed API communication.
- Enforce authorization server-side.
- Design for clear error states, loading states, and empty states.
- Treat health data as sensitive even in development.

---

## 7. Functional requirements

### 7.1 Authentication and profile
- Users can register and sign in through Firebase Authentication.
- Users can sign out.
- The app creates or retrieves a corresponding backend user profile.
- Profile fields may include display name, timezone, preferred units, and optional condition labels.
- Condition labels are user-entered organizational information, not a verified diagnosis.
- Users can edit profile details.
- Users can request account/data deletion; the backend must define and implement a safe deletion process.

### 7.2 Home dashboard
Show a concise overview:
- Greeting and date.
- Today's scheduled medication items.
- Quick symptom-log action.
- Daily check-in status.
- Upcoming appointment, if any.
- Shortcuts to medication, journal, history, and appointments.

The dashboard must not imply that an empty log means the user is healthy or that a missed entry means deterioration.

### 7.3 Medication management
A medication record may include:
- Name.
- Optional prescribed instructions entered by the user.
- Dose text as entered by the user.
- Route or form, optional.
- Schedule type and times.
- Start date and optional end date.
- Reminder preference.
- Active/archived status.

Dose log statuses:
- `taken`
- `skipped`
- `missed`
- `not_recorded`

Rules:
- The app records the user's schedule and actions; it does not prescribe or alter dosage.
- Do not automatically mark a dose as taken.
- A missed-dose notification must not tell the user to double a dose or change treatment.
- Allow users to edit or archive incorrect medication records.
- Store timestamps consistently and display them in the user's timezone.

### 7.4 Symptom journal
A symptom entry may include:
- Symptom name or free-text label.
- Severity scale, for example 1–10.
- Start date/time and optional end date/time.
- Optional body area.
- Optional notes.
- Optional user-selected tags or possible triggers.

Rules:
- Clearly label possible triggers as the user's own observations.
- Do not infer causation.
- Allow users to edit and delete entries.
- Provide a simple, low-friction logging flow.

### 7.5 Daily check-in
Possible fields:
- Overall self-reported wellbeing.
- Energy level.
- Sleep quality.
- Stress level.
- Optional notes.

Use plain, non-judgmental labels. Make every field optional except the date/time and authenticated user association.

### 7.6 Health history and insights
- Display entries chronologically.
- Filter by date range and record type.
- Show descriptive counts and trends.
- Explain that charts reflect only data the user recorded.
- Do not label a trend as a diagnosis or clinical risk.
- Handle sparse or missing data honestly.

### 7.7 Appointments
- Create, edit, and delete appointments.
- Store clinician/facility name as optional text.
- Store date, time, location, and notes.
- Let the user record questions to ask.
- Avoid implying that the app has booked an appointment with a provider.

### 7.8 Export
Later phase:
- User selects date range and record categories.
- Show a preview before export.
- Export only selected data.
- Clearly mark the report as a patient-entered record summary, not a medical report or diagnosis.
- Do not share or upload the export automatically.

### 7.9 Caregiver sharing
Later phase:
- Patient initiates invitation.
- Patient grants specific permissions.
- Patient can revoke access.
- Caregiver can only read records covered by active permissions.
- Record invitation, permission changes, access, and revocation in an audit trail where appropriate.
- Never expose all patient records by default.

---

## 8. Data model proposal

Use UUID primary keys and UTC timestamps. Add `created_at` and `updated_at` where appropriate.

### 8.1 `users`
- `id` UUID primary key
- `firebase_uid` unique, not null
- `display_name`
- `email` (only if required by the identity flow; avoid unnecessary duplication)
- `timezone`
- `created_at`
- `updated_at`

### 8.2 `user_conditions`
- `id`
- `user_id` foreign key to users
- `label`
- `created_at`

These are user-entered labels and must not be represented as clinically verified diagnoses.

### 8.3 `medications`
- `id`
- `user_id`
- `name`
- `dose_text`
- `instructions_text`
- `form`
- `schedule_type`
- `start_date`
- `end_date` nullable
- `is_active`
- `reminder_enabled`
- `created_at`
- `updated_at`

### 8.4 `medication_schedule_times`
- `id`
- `medication_id`
- `local_time`
- `timezone`
- `days_of_week` or a normalized schedule representation
- `created_at`

### 8.5 `dose_logs`
- `id`
- `user_id`
- `medication_id`
- `scheduled_for`
- `status`
- `recorded_at`
- `notes` nullable

### 8.6 `symptom_entries`
- `id`
- `user_id`
- `symptom_label`
- `severity` nullable
- `started_at`
- `ended_at` nullable
- `body_area` nullable
- `notes` nullable
- `created_at`
- `updated_at`

### 8.7 `symptom_tags`
- `id`
- `symptom_entry_id`
- `tag`

### 8.8 `daily_checkins`
- `id`
- `user_id`
- `checkin_date`
- `wellbeing_score` nullable
- `energy_score` nullable
- `sleep_score` nullable
- `stress_score` nullable
- `notes` nullable
- `created_at`
- `updated_at`

### 8.9 `appointments`
- `id`
- `user_id`
- `title`
- `provider_name` nullable
- `location` nullable
- `starts_at`
- `ends_at` nullable
- `notes` nullable
- `questions` nullable
- `created_at`
- `updated_at`

### 8.10 Later caregiver tables
`caregiver_invitations`, `caregiver_relationships`, `sharing_permissions`, and `access_audit_events`. Design these only when the caregiver feature is implemented. Use explicit scopes and revocation semantics.

### Data integrity requirements
- Every patient-owned record has a `user_id` or an unambiguous ownership path.
- Use foreign keys and appropriate indexes.
- Validate score ranges and enum values.
- Prevent cross-user reads and writes.
- Decide deletion and retention behavior before deployment.
- Never use real patient records for demos or automated tests.

---

## 9. API outline

Prefix: `/api/v1`

All patient-specific endpoints require a verified Firebase identity token.

### Profile
- `GET /me`
- `PATCH /me`

### Medications
- `GET /medications`
- `POST /medications`
- `GET /medications/{medication_id}`
- `PATCH /medications/{medication_id}`
- `DELETE /medications/{medication_id}` or archive operation
- `POST /medications/{medication_id}/dose-logs`
- `GET /dose-logs`

### Symptoms
- `GET /symptoms`
- `POST /symptoms`
- `GET /symptoms/{symptom_id}`
- `PATCH /symptoms/{symptom_id}`
- `DELETE /symptoms/{symptom_id}`

### Check-ins
- `GET /checkins`
- `POST /checkins`
- `PATCH /checkins/{checkin_id}`

### Appointments
- `GET /appointments`
- `POST /appointments`
- `PATCH /appointments/{appointment_id}`
- `DELETE /appointments/{appointment_id}`

### Insights
- `GET /insights/summary?from=YYYY-MM-DD&to=YYYY-MM-DD`

Insights should return descriptive aggregates only. Validate date ranges and ensure the response includes enough context to avoid misleading interpretation.

### API conventions
- Use Pydantic request and response schemas.
- Return appropriate HTTP status codes.
- Use consistent error response structures.
- Validate all user input on the server.
- Use pagination for potentially large histories.
- Never accept an arbitrary `user_id` as proof of ownership.
- Add rate limits and abuse protection before public deployment.
- Document the API using FastAPI's OpenAPI output.

---

## 10. UI/UX direction

### 10.1 Visual identity
Selected direction: **sage green, cream, and white**.

Suggested starting palette (review contrast before finalizing):
- Primary sage: `#6F8F78`
- Deep green: `#355C49`
- Soft sage background: `#E7F0E9`
- Warm cream: `#F7F5EF`
- Surface white: `#FFFFFF`
- Main text: `#24332B`
- Secondary text: `#647268`
- Error: use a sufficiently contrasting accessible red.

These are initial design tokens, not final accessibility certification.

### 10.2 Design principles
- Calm, supportive, and respectful; avoid a hospital or alarm-heavy aesthetic.
- Large readable text and clear hierarchy.
- High-contrast text and controls.
- Large touch targets.
- Avoid dense dashboards.
- Avoid guilt-inducing language around missed medication or incomplete logs.
- Provide clear undo/edit options for accidental entries.
- Support Android font scaling and screen readers.
- Do not rely on colour alone to communicate status.
- Provide empty, loading, offline, and error states.
- Keep common actions reachable with minimal navigation.

### 10.3 Proposed primary navigation
Bottom navigation:
1. Home
2. Medications
3. Journal
4. Insights
5. Profile

Appointments may be accessible from Home and Profile initially, or added to navigation if usability testing supports it.

### 10.4 Core screens
1. Splash / app launch.
2. Welcome and onboarding.
3. Sign up / login.
4. Profile setup.
5. Home dashboard.
6. Medication list.
7. Add/edit medication.
8. Medication details and dose history.
9. Symptom journal list.
10. Add symptom entry.
11. Daily check-in.
12. Health history / insights.
13. Appointment list and editor.
14. Profile, privacy, and settings.
15. Later: caregiver invitation and sharing controls.

### 10.5 UX research
Before finalizing the flow, test the prototype with a small number of people who can provide general usability feedback. Do not ask participants to disclose medical details. Test:
- Can a user add a medication without help?
- Can they record a symptom quickly?
- Can they understand the difference between scheduled, taken, skipped, and missed?
- Can they find and edit an earlier entry?
- Can they understand what information is shared?
- Is the interface usable with larger text?

---

## 11. Privacy, security, and safety requirements

Health information is sensitive. Build privacy into the product from the first commit.

### Required safeguards
- Use HTTPS in deployed environments.
- Verify Firebase tokens on the backend.
- Enforce per-user authorization in every database query.
- Never store passwords in the CARELOOP database.
- Never commit API keys, Firebase service-account credentials, signing keys, or `.env` files.
- Keep secrets in environment variables or a proper secrets manager.
- Avoid logging symptom notes, medication details, tokens, or other sensitive payloads.
- Use least-privilege database credentials.
- Validate and sanitize user input.
- Use secure backup and deletion procedures before production.
- Provide a clear privacy notice and consent flow before collecting real health data.
- Make caregiver sharing opt-in, granular, visible, and revocable.
- Use synthetic demo data only.
- Do not put sensitive health details in notification previews by default.
- Define retention, export, and account-deletion behavior.

### Safety language
Use wording such as:
- “Your recorded entries”
- “Based on the information you've logged”
- “This may be useful to discuss with your healthcare professional”

Avoid:
- “You are getting worse”
- “This symptom means…”
- “Your condition is under control”
- “You should change your medication”

For urgent or severe symptoms, the app should not attempt diagnosis. It should direct users to local emergency services or an appropriate healthcare professional, using carefully reviewed, location-appropriate wording.

### Compliance
Before real-world launch, assess applicable Indian privacy and data-protection requirements, platform policies, and any healthcare-related regulatory obligations with qualified legal/compliance support. A student portfolio prototype is not automatically compliant or clinically validated.

---

## 12. Testing strategy

### Android tests
- Unit tests for ViewModels and business logic.
- Repository tests.
- Compose UI tests for critical flows.
- Test loading, empty, error, and offline states.
- Test notification permission and scheduling behavior.
- Test timezone and daylight-saving edge cases where applicable.

### Backend tests
- Pytest unit tests for services and validation.
- API integration tests.
- Authentication verification tests.
- Authorization tests proving one user cannot access another user's data.
- Database migration tests.
- Invalid input and boundary tests.

### Essential acceptance tests
1. A new user can sign in and create a profile.
2. A user can add, edit, and archive a medication.
3. A user can record a dose status.
4. A user can create, edit, and delete a symptom entry.
5. A user can create a daily check-in.
6. A user can see only their own records.
7. An expired or invalid identity token is rejected.
8. A medication reminder does not mark a dose as taken.
9. A user can correct an accidental entry.
10. No secret or real health data appears in the repository or CI logs.

---

## 13. DevOps and repository plan

### Suggested repository structure

```text
careloop/
├── android/
│   ├── app/
│   ├── build.gradle.kts
│   └── settings.gradle.kts
├── backend/
│   ├── app/
│   │   ├── api/
│   │   ├── core/
│   │   ├── models/
│   │   ├── schemas/
│   │   ├── services/
│   │   └── main.py
│   ├── tests/
│   ├── alembic/
│   ├── requirements.txt
│   └── Dockerfile
├── design/
│   ├── user-flows/
│   └── design-system.md
├── docs/
│   ├── architecture.md
│   ├── api.md
│   └── privacy-and-safety.md
├── .github/
│   └── workflows/
│       └── ci.yml
├── docker-compose.yml
├── .env.example
├── .gitignore
└── README.md
```

### CI pipeline
On pull request and push:
1. Check formatting and lint.
2. Run backend unit and API tests.
3. Build backend Docker image.
4. Run Android unit tests.
5. Run Android build checks.
6. Publish test/build status.

Deployment should be a separate controlled workflow after tests pass. Do not deploy automatically to production from an unreviewed pull request.

### Initial GitHub issues
- Set up repository and project documentation.
- Create Android Compose project.
- Define design tokens and navigation.
- Set up FastAPI application.
- Set up PostgreSQL with Docker Compose.
- Integrate Firebase Authentication.
- Implement medication APIs and screens.
- Implement symptom APIs and screens.
- Add tests and CI workflow.

---

## 14. Definition of done

A feature is not complete merely because its screen exists.

A feature is complete when:
- The user flow is implemented.
- Input validation exists on client and server where appropriate.
- Loading, empty, success, and error states are handled.
- Data ownership and authorization are tested.
- Accessibility has been checked.
- Automated tests cover critical logic.
- Documentation is updated.
- No secrets or real patient information are committed.
- The feature has been manually tested on an Android emulator or device.

---

## 15. Suggested implementation order

### Milestone 0 — Project foundation
- Create GitHub repository.
- Add this documentation.
- Create Android project.
- Create FastAPI skeleton.
- Create Docker Compose for PostgreSQL.
- Add `.gitignore` and `.env.example`.
- Add basic CI.

### Milestone 1 — Android shell and design system
- Configure Compose and Material 3.
- Implement theme, typography, spacing, and reusable components.
- Implement navigation.
- Build static screen prototypes using synthetic data.

### Milestone 2 — Authentication and profile
- Configure Firebase project.
- Implement sign-in/sign-up.
- Verify ID tokens in FastAPI.
- Create user profile endpoint and database migration.

### Milestone 3 — Medication module
- Medication CRUD.
- Schedule and dose history.
- Local reminders.
- Unit and integration tests.

### Milestone 4 — Symptom journal and check-ins
- Create and edit symptom entries.
- Severity and notes.
- Daily check-in.
- History views.

### Milestone 5 — Insights and appointments
- Descriptive charts.
- Date filtering.
- Appointment CRUD.
- Export preview and generation.

### Milestone 6 — Caregiver sharing
- Invitation and acceptance.
- Explicit permissions.
- Revocation.
- Authorization and audit tests.

### Milestone 7 — Release preparation
- Accessibility review.
- Security review.
- CI checks.
- Demo data.
- Screenshots and demo video.
- Complete README and architecture documentation.

---

## 16. Instructions for an AI coding assistant (Claude)

Use this section as the working brief when asking Claude to help implement CARELOOP.

### Role
Act as a senior Android, backend, UI/UX, and DevOps engineer mentoring a student developer. Explain decisions clearly and implement the project incrementally.

### Rules
1. Treat this document as the source of truth for product scope and safety requirements.
2. Do not generate the entire application in one enormous response.
3. Work one milestone or small feature at a time.
4. Before changing architecture or dependencies, explain why and ask for confirmation if the change affects the agreed stack.
5. Provide exact file paths for every file created or changed.
6. Provide complete, runnable code for files when requested; do not omit important sections with phrases such as “rest of code here.”
7. Explain commands and specify whether they run in PowerShell, terminal, Android Studio, or another environment.
8. Include setup instructions and expected output.
9. Include tests for backend logic and important Android behavior.
10. Never hardcode credentials or invent Firebase configuration values.
11. Use `.env.example` for variable names and keep real `.env` files out of Git.
12. Use synthetic data only.
13. Enforce authenticated ownership on the backend.
14. Do not add diagnostic, treatment, dosage recommendation, or flare-up prediction functionality.
15. Do not claim a feature works until it has been built and tested.
16. Keep the implementation beginner-friendly without compromising security or maintainability.
17. At the end of each milestone, provide: files changed, commands to run, tests to perform, expected results, known limitations, and the next milestone.
18. Maintain a concise `CHANGELOG.md` and update README setup instructions as the project evolves.

### First task for Claude
Start with **Milestone 0 — Project foundation**.

First inspect the user's development environment and ask only for information that is genuinely required. Then provide:
- Exact Android Studio project setup choices.
- Exact repository initialization commands.
- FastAPI starter structure.
- PostgreSQL Docker Compose configuration.
- `.gitignore` and `.env.example`.
- A minimal GitHub Actions workflow for backend tests and Android build checks.

Do not implement all product features yet. Ensure the foundation can be run locally before moving to Milestone 1.

---

## 17. Project success criteria

CARELOOP will be considered a strong portfolio project when it demonstrates:
- A polished, accessible native Android experience.
- Working authentication and protected APIs.
- A properly designed relational database.
- Real medication and symptom journaling workflows.
- Clear data ownership and privacy controls.
- Automated tests and a functioning CI pipeline.
- Docker-based local backend setup.
- Clear documentation, screenshots, and a reproducible demo.

**The central product principle:**

> CARELOOP should help people feel more organized and supported in managing everyday life with a chronic illness — without making medical decisions for them.
