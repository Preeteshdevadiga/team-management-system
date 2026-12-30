# AdmitFlow Release 1.0: Design Document

**Client:** Ahilya College of Pharmacy, Indore  
**Client Contact:** Dr. Nidhi Agrawal, Admissions In-charge  
**Date:** 28 December 2026  
**Status:** Revised after client feedback. Awaiting client approval. Development will continue only up to the first slice until further approval.

## 1. Architecture

React 18 with TypeScript → Spring Boot 3 (Java 21) REST API → PostgreSQL with Flyway migrations.

- Testing: JUnit 5 and Testcontainers.
- Containerization: Docker.
- CI/CD: GitHub Actions.
- Hosting: Render.
- The fixed API addresses in BRD Annexure A.3 will be followed.

## 2. Data Model

| Table | Main columns | Rules |
|---|---|---|
| institutions | id, name, code | Code unique |
| courses | id, institution_id, code, name, total_seats | B.Pharm 100, D.Pharm 60 |
| seat_pools | course_id, pool, seats | ALL_INDIA or MP_DOMICILE |
| seat_categories | course_id, category, seats | One row per course and category |
| staff_users | institution_id, username, password_hash, role | Administrator, Verifier, Accounts, Principal |
| applications | institution_id, course_id, app_no, name, dob, phone, category, domicile_state, stream, class12_percent, english_marks, entrance_percentile, status | Unique application number per institution |
| documents | application_id, type, status, reason | Rejection requires a reason |
| eligibility_results | application_id, stage, rule, passed, reason, checked_at | One row per rule at each check |
| rounds | course_id, number, status, approved_by | Unique per course and round |
| allotments | round_id, application_id, pool, category, rank, status, accept_by | One allotment per application per round |
| admissions | application_id, allotment_id, eligibility_passed_at, admission_date | Created only after final eligibility passes |
| receipts | allotment_id, receipt_no, amount, date | Fee recorded, not paid online |
| import_jobs, import_rows | file checksum, row number, result, reason | Import result report |
| audit_log | user, action, record, time | No personal data |

Institution → Courses → Applications → Documents.

Course → Rounds → Allotments → Receipts and Admissions.

Records are never deleted; their status changes. A request for another institution's record returns 404 Not Found.

### ER Diagram

```mermaid
erDiagram
    institutions ||--o{ courses : has
    institutions ||--o{ staff_users : employs
    institutions ||--o{ applications : receives
    institutions ||--o{ import_jobs : runs
    institutions ||--o{ audit_log : records
    courses ||--o{ seat_pools : splits
    courses ||--o{ seat_categories : divides
    courses ||--o{ applications : gets
    courses ||--o{ rounds : runs
    applications ||--o{ documents : includes
    applications ||--o{ eligibility_results : checked_by
    applications ||--o{ allotments : receives
    rounds ||--o{ allotments : produces
    allotments ||--o| receipts : paid_by
    allotments ||--o| admissions : leads_to
    applications ||--o| admissions : becomes
    import_jobs ||--o{ import_rows : reports
```

## 3. Eligibility and Allotment

### 3.1 Order of Steps

Eligibility must always be checked before admission is recorded.

1. The applicant submits the application.
2. The system checks every eligibility rule and stores each result.
3. Staff verify the submitted documents.
4. Only eligible applicants enter the merit list and allotment process.
5. The Principal approves the allotment, and the applicant accepts the seat.
6. The system performs a final eligibility check using verified data.
7. If every eligibility rule passes, admission is recorded with its admission date.
8. If any eligibility rule fails, admission is not recorded, and the failed rule is displayed to staff.

Steps 6 and 7 run as one operation on the server. No screen, API or staff role can record an admission without passing the final eligibility check.

An automated test will attempt to admit an ineligible applicant and must be refused.

### 3.2 Eligibility Rules

- Physics, Chemistry and Biology or Mathematics in Class 12; Commerce is not eligible.
- PCMB applicants count as both Biology and Mathematics eligible.
- English must be passed.
- At least 45% in PCB/PCM (40% for SC and ST).
- Minimum age of 17 years on 31 December of the admission year.

Every failed eligibility rule is stored and shown to the applicant.

### 3.3 Seat Split

**The seat allocation rule is as follows:**

- **15% of the total seats in each course are open to all-India applicants.**
- **The remaining 85% of seats in each course are reserved exclusively for applicants with MP domicile.**
- Applicants without MP domicile cannot be allotted seats from the 85% MP domicile pool.

| Course | Total Seats | All-India (15%) | MP Domicile (85%) |
|---|---:|---:|---:|
| B.Pharm | 100 | 15 | 85 |
| D.Pharm | 60 | 9 | 51 |

### 3.4 Merit and Allotment

**Merit:**

- B.Pharm applicants with an entrance percentile rank first, by percentile and then PCB/PCM marks.
- Other applicants follow according to Class 12 marks.
- D.Pharm applicants are ranked by Class 12 marks.
- Proposed tie-break: Class 12 marks, then older applicant, then application number.

**Allotment:**

1. Eligible applicants are considered in merit order.
2. The 15% All-India and 85% MP domicile seat split is applied.
3. Within the applicable pool, an applicant is considered for an OPEN seat and then a seat in their own category.
4. A round locks its database record to prevent duplicate results from simultaneous processing.
5. Results become visible only after Principal approval.
6. Applicants must accept their allotted seats within 4 working days.

### 3.5 Admission Return for the Council

The admission return contains exactly these seven fields:

1. Name
2. Date of Birth (DOB)
3. Category
4. Stream
5. Class 12 Percentage
6. English Marks
7. Date of Admission

## 4. Loading Last Year's File

The file contains 992 rows. It will be loaded as a background job, and every row will receive one result: loaded, loaded with warning, skipped or rejected, with a reason.

The total results must add up to 992.

The file will not be stored in Git, and test data will use invented people.

| Found in the File | Proposed Handling |
|---|---|
| 12 exact duplicate rows | Load once and report repeated rows as skipped |
| Different course spellings | Map to B.Pharm or D.Pharm |
| Marks as number, percentage, out of 500 or blank | Convert to percentage; blank is marked as not verified |
| English blank or NA | Load as not verified; cannot be admitted until checked |
| Several date formats | Convert to one format, reading day before month; reject unreadable dates |
| Entrance not appeared or blank | Store as no percentile |
| Admitted records that fail eligibility | Load unchanged as historical records and flag in the report; never count as a new admission |

Loading the same file again will not create duplicates because rows are matched using institution and application number.

## 5. Measurable Targets (BRD Section 10)

Every target has an exact numerical value. Targets marked with * are proposed by the team and require client agreement.

| Expectation | Measurable Target |
|---|---|
| Eligibility before admission | 100% of recorded admissions must have passed the final eligibility check; 0 ineligible admissions |
| Seat limits | 0 allotments above 100 B.Pharm and 60 D.Pharm seats; 0 allotments above the 15% and 85% limits |
| Duplicate applications | 0 duplicate applications accepted for the same applicant and course |
| Last year's file | 992 out of 992 rows must have a result; reloading the file must add 0 records |
| Results in the first hour | 400 applicants served; 95% of status requests completed in under 2 seconds*; 0 errors |
| Mobile compatibility | Status and application pages usable at 360 px width* |
| Uploads | Files up to 2 MB accepted; 100% of files larger than 2 MB rejected with a message |
| Password security | 100% of passwords stored as BCrypt hashes; 0 passwords stored in plain text |
| Access rules | Server-side enforcement; 100% of cross-institution tests return 404 |
| Backup | 1 successful backup restoration demonstrated within 30 minutes* |

## 6. Risks

| Risk | Effect | Action |
|---|---|---|
| File has no PCB/PCM marks | Eligibility cannot be checked | Ask for subject marks |
| English pass mark not given | Incorrect eligibility decision | Confirm with client |
| Category seat numbers not given | Allotment cannot run correctly | Confirm with client |
| Historical admitted records exceed seats (106 B.Pharm, 75 D.Pharm) and include Commerce students | Historical data cannot be trusted | Flag and confirm before loading |
| Admission letter and merit list formats not received | Printing delayed | Request formats |
| Personal data exposure | Data breach | No personal data in logs or Git; enforce server access rules |

## 7. Open Questions

1. Can you provide PCB/PCM marks, or may we use the overall percentage?
2. What is the English pass mark?
3. In last year's file, do Bio and Maths include Physics and Chemistry?
4. How many seats does each category have, and what minimum applies to OBC and EWS?
5. Can an MP domicile applicant also compete for one of the 15% All-India seats?
6. If All-India or MP domicile seats remain vacant, may they move to the other group?
7. Which document proves MP domicile?
8. Which days are considered working days?
9. Please share the admission letter and merit list formats.

# 8. Decision Log

## 8.1 Confirmed by the Client on 28 December 2026

| No. | Decision |
|---|---|
| D1 | Eligibility must be checked before admission. Admission can be recorded only after the final eligibility check passes. |
| D2 | PCMB applicants count as both Biology and Mathematics eligible. |
| D3 | The admission return must contain seven fields: Name, DOB, Category, Stream, Class 12 Percentage, English Marks and Date of Admission. |
| D4 | 15% of seats are open to All-India applicants, and the remaining 85% are reserved for MP domicile applicants. |

## 8.2 Design and Business Assumptions

These assumptions remain provisional until the client confirms or changes them.

| No. | Assumption | Related Question |
|---|---|---|
| A1 | The 15% and 85% seat split applies separately to B.Pharm and D.Pharm. | |
| A2 | MP domicile applicants can also compete for All-India seats on merit. | Q5 |
| A3 | Empty seats remain vacant until the college decides; they do not automatically move between pools. | Q6 |
| A4 | Category seats are counted within the 15% and 85% seat pools. | Q4 |
| A5 | For PCMB applicants, the higher of the PCB and PCM percentages is used. | |
| A6 | OBC and EWS applicants require 45%, the same as the general minimum. | Q4 |
| A7 | Merit ties are decided by Class 12 marks, then older applicant, then application number. | |
| A8 | Dates in last year's file are interpreted as day before month. | |
| A9 | Blank marks or English results are treated as not verified. Applicants cannot be admitted until they are checked. | Q2 |
| A10 | Last year's admitted records are retained only as historical records. | |
| A11 | The proposed merit and tie-breaking rules are acceptable until the client provides changes. | |
| A12 | The system should support 400 applicants accessing results during the first hour. | Section 5 |
| A13 | At least 95% of status requests should complete in under 2 seconds under the proposed load. | Section 5 |
| A14 | Zero errors are expected during the first-hour load test. | Section 5 |
| A15 | A minimum viewport width of 360 px is sufficient for the mobile usability target. | Section 5 |
| A16 | The maximum permitted upload size is 2 MB. Files above this limit must be rejected. | Section 5 |
| A17 | All stored passwords will use BCrypt hashing, with zero plain-text passwords. | Section 5 |
| A18 | Cross-institution access tests must return 404 in 100% of test cases. | Section 5 |
| A19 | One successful backup restoration within 30 minutes is an acceptable backup target. | Section 5 |
| A20 | The numerical performance and backup targets marked with * are proposed by the team and require client agreement. | Section 5 |

## 8.3 Council Excel Approval Return – Effort and Scope

The following entries record the development team's approved baseline estimate and the related scope adjustment. Client approval of the change request remains pending.

| No. | Item | Decision / Record |
|---|---|---|
| D5 | Approved baseline effort | The development team has approved a baseline estimate of **5 developer-days** for the council Excel approval return covering the seven agreed admission fields. |
| D6 | Estimate condition | The 5 developer-day estimate is conditional on receiving the official council Excel template by **31 December 2026**. The template has not yet been received or reviewed. |
| D7 | Scope adjustment | Non-essential reporting and dashboard enhancements will be deferred to make room for the council Excel approval return feature. |
| D8 | Work included | Review of the received template and mapping of the seven agreed fields; Excel export development; validation of missing or incorrect data; and testing of field mapping, export and validation. |
| D9 | Additional template requirements | If the template contains requirements beyond the seven agreed fields, the 5-day estimate will not automatically apply. The team will assess the additional effort and schedule and seek client approval before undertaking extra work. |
| D10 | Template receipt date | The official council Excel template is requested by 31 December 2026. |

**Estimate basis and limitation:** The 5 developer-days are the development team's approved baseline estimate for the seven agreed admission fields, conditional on receiving the official council Excel template by 31 December 2026. Any additional requirements identified during template review will require a separate impact assessment and client approval.

The deferral of non-essential reporting and dashboard enhancements is recorded as the related scope adjustment. These internal decisions do not constitute client approval or authorize development.

## 8.4 Approval Status

The design document has been updated to address the client's latest feedback.

- Eligibility must be verified before admission is recorded.
- PCMB applicants count as both Biology and Mathematics eligible.
- All seven admission return fields are documented.
- The 15% All-India and 85% MP domicile seat split is documented.
- Measurable performance, security and backup targets are documented.
- The development team's approved baseline estimate of 5 developer-days is recorded with the 31 December 2026 template receipt condition.
- Deferral of non-essential reporting and dashboard enhancements is recorded.
- Additional template requirements will require an impact assessment and client approval.
- Outstanding questions remain listed for client clarification.

**Excel Approval Return Change:** Awaiting client approval

**Client Approval:** Pending

**Client Comments:** ______________________________

**Approved By:** ______________________________

**Approval Date:** ______________________________

**Development Restriction:** Do not begin development of the Excel approval return feature until the client approves the change request. Continue only with the first agreed development slice until the client confirms approval for further development.
