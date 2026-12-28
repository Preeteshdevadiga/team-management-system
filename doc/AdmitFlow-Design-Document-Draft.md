# AdmitFlow Release 1.0: Design Document

**Client:** Ahilya College of Pharmacy, Indore  
**Client contact:** Dr. Nidhi Agrawal, Admissions In-charge  
**Date:** 28 December 2026  
**Status:** Draft for client approval. We will not build past the first slice until it is approved.

## 1. Architecture

React 18 with TypeScript → Spring Boot 3 (Java 21) REST API → PostgreSQL with Flyway migrations. Tests use JUnit 5 and Testcontainers. We use Docker and GitHub Actions, and host on Render. The fixed API addresses in BRD Annexure A.3 are followed as written.

## 2. Data model

| Table | Main columns | Rules |
|---|---|---|
| institutions | id, name, code | code unique |
| courses | id, institution_id, code, name, total_seats | B.Pharm 100, D.Pharm 60 |
| seat_categories | course_id, category, seats | one row per course and category |
| staff_users | institution_id, username, password_hash, role | Administrator, Verifier, Accounts, Principal |
| applications | institution_id, course_id, app_no, name, dob, phone, category, stream, class12_percent, english_marks, entrance_percentile, status | app_no unique per institution; one application per applicant per course |
| documents | application_id, type, status, reason | rejection needs a reason |
| eligibility_results | application_id, stage, rule, passed, reason, checked_at | one row per rule at each check |
| rounds | course_id, number, status, approved_by | unique per course and number |
| allotments | round_id, application_id, category, rank, status, accept_by | one allotment per application per round |
| receipts | allotment_id, receipt_no, amount, date | fee is recorded, not paid online |
| import_jobs, import_rows | file checksum, row number, result, reason | row report |
| audit_log | user, action, record, time | no personal data |

Institution → courses → applications → documents. Course → rounds → allotments → receipts. Records are never deleted; their status changes. A request for another institution's record returns 404 not found.

### ER diagram

```mermaid
erDiagram
    institutions ||--o{ courses : has
    institutions ||--o{ staff_users : employs
    institutions ||--o{ applications : receives
    institutions ||--o{ import_jobs : runs
    institutions ||--o{ audit_log : records
    courses ||--o{ seat_categories : divides
    courses ||--o{ applications : gets
    courses ||--o{ rounds : runs
    applications ||--o{ documents : includes
    applications ||--o{ eligibility_results : checked_by
    applications ||--o{ allotments : receives
    rounds ||--o{ allotments : produces
    allotments ||--o| receipts : paid_by
    import_jobs ||--o{ import_rows : reports
```

## 3. Eligibility and allotment

**Eligibility** is checked at submission and again before admission:

- Physics, Chemistry and Biology or Mathematics in Class 12; Commerce is never eligible.
- English passed.
- At least 45% in PCB/PCM (40% for SC and ST).
- Age at least 17 on 31 December of the admission year.

Every failed rule is stored and shown to the applicant.

**Merit:** B.Pharm applicants with an entrance percentile rank first, by percentile and then PCB/PCM marks. The others follow, by Class 12 marks. D.Pharm ranks by Class 12 marks. Proposed tie-break: Class 12 marks, then older applicant, then application number.

**Allotment:** eligible applicants are taken in merit order, for an OPEN seat first and then a seat in their own category. A round locks its database record, so two staff running it together produce one result. Results are visible only after the Principal approves. Acceptance is due within 4 working days.

## 4. Loading last year's file

The file has 992 rows. It is loaded as a background job and every row gets a result: loaded, loaded with warning, skipped or rejected, with a reason. The totals add up to 992. The file is not stored in Git, and test data uses invented people.

| Found in the file | Proposed handling (needs your agreement) |
|---|---|
| 12 exact duplicate rows | Load once, report the repeats as skipped |
| Different course spellings | Map to B.Pharm or D.Pharm |
| Marks as number, %, out of 500 or blank | Convert to percentage; blank is loaded as "not verified" |
| English blank or NA | Load as "not verified"; cannot be admitted until checked |
| Several date formats | Convert to one format, reading day before month; reject unreadable dates |
| Entrance "not appeared" or blank | Store as no percentile |
| "Admitted" records that fail eligibility | Load unchanged as history and flag in the report |

Loading the same file again creates no duplicates, because rows are matched on institution and application number.

## 5. Measurable targets (BRD section 10)

The numbers marked * are our proposals.

| Expectation | Target |
|---|---|
| Results in the first hour | 400 applicants served; 95% of status requests under 2 seconds*, no errors |
| Phones | Status and application pages usable at 360 px width* |
| Uploads | Files up to 2 MB accepted; larger files rejected with a message |
| Passwords | Stored only as BCrypt hashes |
| Access rules | Enforced on the server; every cross-institution test returns 404 |
| Backup | One restore demonstrated, within 30 minutes* |

## 6. Risks

| Risk | Effect | Action |
|---|---|---|
| File has no PCB/PCM marks | Rule 3 cannot be checked from it | Ask for subject marks |
| English pass mark not given | Wrong eligibility | Confirm with client |
| Category seat numbers not given | Allotment cannot run | Confirm with client |
| "Admitted" exceeds seats (106 B.Pharm, 75 D.Pharm) and includes Commerce students | History cannot be trusted | Flag and confirm before loading |
| Letter and merit list formats not received | Printing delayed | Request them |
| Personal data exposure | Breach | No personal data in logs or Git; server access rules |

## 7. Open questions

1. Can you give PCB/PCM marks, or may we use the overall percentage?
2. What is the English pass mark?
3. Does PCMB count as both PCB and PCM? Do "Bio" and "Maths" include Physics and Chemistry?
4. How many seats does each category have, and what minimum applies to OBC and EWS?
5. Do other-state applicants compete for the same seats?
6. Which fields does the council require in the approval return?
7. Which days are working days?
8. Please share the admission letter and merit list formats.
