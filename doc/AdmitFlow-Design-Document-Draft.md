# AdmitFlow Release 1.0: Design Document

**Client:** Ahilya College of Pharmacy, Indore  
**Client contact:** Dr. Nidhi Agrawal, Admissions In-charge  
**Date:** 28 December 2026  
**Status:** Revised after client feedback of 28 December 2026. Awaiting client approval. We will not build past the first slice until it is approved.

## 1. Architecture

React 18 with TypeScript → Spring Boot 3 (Java 21) REST API → PostgreSQL with Flyway migrations. Tests use JUnit 5 and Testcontainers. We use Docker and GitHub Actions, and host on Render. The fixed API addresses in BRD Annexure A.3 are followed as written.

## 2. Data model

| Table | Main columns | Rules |
|---|---|---|
| institutions | id, name, code | code unique |
| courses | id, institution_id, code, name, total_seats | B.Pharm 100, D.Pharm 60 |
| seat_pools | course_id, pool, seats | pool is ALL_INDIA or MP_DOMICILE; one row per course and pool |
| seat_categories | course_id, category, seats | one row per course and category |
| staff_users | institution_id, username, password_hash, role | Administrator, Verifier, Accounts, Principal |
| applications | institution_id, course_id, app_no, name, dob, phone, category, domicile_state, stream, class12_percent, english_marks, entrance_percentile, status | app_no unique per institution; one application per applicant per course |
| documents | application_id, type, status, reason | rejection needs a reason |
| eligibility_results | application_id, stage, rule, passed, reason, checked_at | one row per rule at each check |
| rounds | course_id, number, status, approved_by | unique per course and number |
| allotments | round_id, application_id, pool, category, rank, status, accept_by | one allotment per application per round |
| admissions | application_id, allotment_id, eligibility_passed_at, admission_date | one per application; created only after the final eligibility check passes |
| receipts | allotment_id, receipt_no, amount, date | fee is recorded, not paid online |
| import_jobs, import_rows | file checksum, row number, result, reason | row report |
| audit_log | user, action, record, time | no personal data |

Institution → courses → applications → documents. Course → rounds → allotments → receipts and admissions. Records are never deleted; their status changes. A request for another institution's record returns 404 not found.

### ER diagram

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

## 3. Eligibility and allotment

### Order of steps

Eligibility is always checked first. The admission is recorded only after that check passes.

1. The applicant submits the application.
2. The system checks every eligibility rule and stores each result.
3. Staff verify the documents.
4. Only eligible applicants enter the merit list and allotment.
5. The Principal approves the allotment, and the applicant accepts the seat.
6. The system runs the final eligibility check on the verified data.
7. **If every rule passes,** the admission is recorded with its date. **If any rule fails,** no admission is recorded and the failed rule is shown to staff.

Steps 6 and 7 run as one operation on the server. There is no screen, API or staff role that can record an admission without passing step 6. An automated test will try to admit an ineligible applicant and must be refused.

### Eligibility rules

- Physics, Chemistry and Biology or Mathematics in Class 12; Commerce is never eligible.
- PCMB applicants count as both Biology and Mathematics eligible.
- English passed.
- At least 45% in PCB/PCM (40% for SC and ST).
- Age at least 17 on 31 December of the admission year.

Every failed rule is stored and shown to the applicant.

### Seat split

15% of seats in each course are open to all-India applicants. The remaining 85% are reserved for MP domicile applicants.

| Course | Total seats | All-India (15%) | MP domicile (85%) |
|---|---|---|---|
| B.Pharm | 100 | 15 | 85 |
| D.Pharm | 60 | 9 | 51 |

An applicant without MP domicile can never be given an MP domicile seat.

### Merit and allotment

**Merit:** B.Pharm applicants with an entrance percentile rank first, by percentile and then PCB/PCM marks. The others follow, by Class 12 marks. D.Pharm ranks by Class 12 marks. Proposed tie-break: Class 12 marks, then older applicant, then application number.

**Allotment:** eligible applicants are taken in merit order. The seat split is applied first. Within it, an applicant is considered for an OPEN seat and then a seat in their own category. A round locks its database record, so two staff running it together produce one result. Results are visible only after the Principal approves. Acceptance is due within 4 working days.

### Admission return for the council

The return contains these seven fields: name, date of birth, category, stream, Class 12 percentage, English marks and date of admission.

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
| "Admitted" records that fail eligibility | Load unchanged as history and flag in the report; never counted as a new admission |

Loading the same file again creates no duplicates, because rows are matched on institution and application number.

## 5. Measurable targets (BRD section 10)

Every target has an exact number. Numbers marked * are proposed by us and need your agreement.

| Expectation | Target |
|---|---|
| Eligibility before admission | 100% of recorded admissions have a passed final check; 0 ineligible admissions |
| Seat limits | 0 allotments above 100 B.Pharm and 60 D.Pharm seats; 0 above the 15% and 85% limits |
| Duplicate applications | 0 duplicates accepted for the same applicant and course |
| Last year's file | 992 of 992 rows have a result; loading it again adds 0 records |
| Results in the first hour | 400 applicants served; 95% of status requests under 2 seconds*, 0 errors |
| Phones | Status and application pages usable at 360 px width* |
| Uploads | Files up to 2 MB accepted; 100% of larger files rejected with a message |
| Passwords | 100% stored as BCrypt hashes; 0 in plain text |
| Access rules | Enforced on the server; 100% of cross-institution tests return 404 |
| Backup | 1 restore demonstrated, within 30 minutes* |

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
3. In last year's file, do "Bio" and "Maths" include Physics and Chemistry?
4. How many seats does each category have, and what minimum applies to OBC and EWS?
5. Can an MP domicile applicant also take one of the 15% all-India seats?
6. If all-India or MP domicile seats stay empty, may they move to the other group?
7. Which document proves MP domicile?
8. Which days are working days?
9. Please share the admission letter and merit list formats.

## 8. Decision log

### Confirmed by the client on 28 December 2026

| No. | Decision |
|---|---|
| D1 | Eligibility is checked first. An admission is recorded only after the check passes. |
| D2 | PCMB applicants count as both Biology and Mathematics eligible. |
| D3 | The return fields are name, date of birth, category, stream, Class 12 percentage, English marks and date of admission. |
| D4 | 15% of seats are open to all-India applicants. The rest are reserved for MP domicile applicants. |

### Assumptions we have made

We will use these until you correct them.

| No. | Assumption | Related question |
|---|---|---|
| A1 | The 15% and 85% split applies separately to B.Pharm and D.Pharm. | |
| A2 | MP domicile applicants can also compete for all-India seats on merit. | 5 |
| A3 | Empty seats stay empty until the college decides. They do not move automatically. | 6 |
| A4 | Category seats are counted inside the 15% and 85% groups. | 4 |
| A5 | For PCMB applicants, the higher of the PCB and PCM percentages is used. | |
| A6 | OBC and EWS applicants need 45%, the same as the general minimum. | 4 |
| A7 | Merit ties are decided by Class 12 marks, then older applicant, then application number. | |
| A8 | In last year's file, dates are read as day before month. | |
| A9 | Blank marks or English results are "not verified", and the applicant cannot be admitted until they are checked. | 2 |
| A10 | Last year's "Admitted" records are kept only as history. | |
| A11 | The targets marked * in Section 5 are acceptable. | |
