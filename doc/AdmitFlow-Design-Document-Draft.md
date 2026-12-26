# AdmitFlow Phase 1 – Design Document

**Project:** Applications, Eligibility and Allotment  
**Status:** Draft – Pending Client Approval  
**Submission Date:** 28 December 2026  
**Client Contact:** Dr. Nidhi Agrawal, Admissions In-charge  
**Prepared By:** AdmitFlow Development Team

## 1. Data Model

**Owner: Gitanjali**

Responsible for designing the database structure, identifying entities, attributes, primary keys, foreign keys, relationships, constraints, and preparing the Entity Relationship (ER) diagram.

### Proposed Entities
- Applicant
- Application
- Programme
- Eligibility Criteria
- Document
- Allotment
- User
- Role

### Proposed Relationships
- An applicant can submit applications according to client policy.
- Each application is associated with an applicant and programme.
- Applications are evaluated against the approved eligibility criteria.
- Eligible applications may proceed to the allotment process.
- Allotment records are linked to the corresponding applications and programmes.

The final attributes, relationships, cardinalities, and constraints will be confirmed against the official client requirements.

## 2. Business Rules

**Owner: Palash**

Responsible for defining application submission, validation, eligibility evaluation, and application status rules.

### Proposed Rules
- All mandatory application fields must be completed.
- Application data must be validated before eligibility evaluation.
- Eligibility decisions must follow client-approved criteria.
- Application status changes must follow the approved workflow.
- Duplicate applications and corrections must follow client policy.
- Important status changes should maintain timestamps and audit information.

## 3. Allotment Approach

**Owner: Preetesh**

Responsible for defining the allotment workflow, allocation conditions, capacity validation, and recording allotment outcomes.

### Proposed Workflow
1. Identify applications that have passed eligibility checks.
2. Apply approved allotment criteria and priorities.
3. Check available seats or programme capacity.
4. Prevent allocation beyond approved capacity.
5. Record allotment decisions and their status.
6. Make allotment results available to authorized users.

Ranking, tie-breaking, seat limits, and offer acceptance rules will be finalized after client confirmation.

## 4. Security Approach

**Owner: Kavya**

Responsible for authentication, authorization, role management, and protection of applicant information.

### Security Measures
- Require authentication for protected operations.
- Apply role-based access control.
- Restrict applicants to their own application information.
- Limit reviewer access according to assigned permissions.
- Validate inputs on the backend.
- Use secure password hashing if password-based authentication is implemented.
- Protect API endpoints and sensitive applicant documents.
- Avoid exposing confidential information in application logs or responses.

## 5. System Design and Integration

**Owner: Gitanjali**

Responsible for coordinating database design and supporting integration across the frontend, backend, and database modules.

### Proposed Technology Stack
- **Frontend:** React, TypeScript and Vite
- **Backend:** Java 21 and Spring Boot
- **Database:** PostgreSQL

### Proposed Architecture

React Frontend → Spring Boot REST APIs → PostgreSQL Database

### Integration Responsibilities
- Define API request and response structures.
- Coordinate frontend and backend communication.
- Maintain consistent data formats.
- Coordinate database and API integration.
- Support integration testing.

Final API contracts and database changes will be confirmed after requirements review.

## 6. Client File Loading Approach

**Owner: Preetesh**

Responsible for designing the process of receiving, validating, importing, and storing client-provided application data.

### Proposed Workflow
1. Receive the client-provided file through an approved channel.
2. Validate file format, structure, and required columns.
3. Check mandatory fields and data formats.
4. Identify missing, invalid, and duplicate records.
5. Generate a validation report containing accepted and rejected records.
6. Import valid records into the database after approval.
7. Maintain import logs and error details for review.

The accepted file format, field mapping, and import rules will be confirmed with the client.

## 7. Measurable Targets – Section 10

**Owner: Palash**

Responsible for identifying and documenting measurable success criteria from Section 10 of the official client requirements.

### Proposed Measurement Areas

| Area | Measurement |
|---|---|
| File loading | Successful and rejected record counts |
| Data validation | Invalid and incomplete record counts |
| Duplicate detection | Duplicate records identified |
| Eligibility | Applications evaluated successfully |
| Allotment | Allocations within approved capacity |
| Security | Unauthorized access attempts blocked |

Final target values and acceptance thresholds will be taken from the official Section 10 requirements and confirmed with the client.

## 8. Risk Assessment

**Owner: Kavya**

Responsible for identifying project risks and proposing mitigation measures.

| Risk | Impact | Mitigation |
|---|---|---|
| Incomplete applicant data | Incorrect application processing | Mandatory field validation |
| Unsupported file format | Import failure | File format verification |
| Duplicate applications | Incorrect records | Client-approved duplicate checks |
| Incorrect eligibility rules | Wrong eligibility decisions | Verify approved criteria |
| Seat over-allocation | Invalid allotment | Capacity validation |
| Unauthorized access | Data exposure | Authentication and role-based access |
| File import errors | Missing or incorrect records | Validation reports and error logs |

## 9. Requirements Review and Client Clarifications

**Owner: All Team Members**

Each team member will review the relevant client requirements and previous application forms.

The team will:
- Identify unclear or incomplete requirements.
- Review previous application forms.
- Identify required fields and validation conditions.
- Prepare one consolidated list of questions.
- Submit the questions to the client for clarification.

## 10. Approval and Next Steps

**Prepared By:** AdmitFlow Development Team  
**Client:** Dr. Nidhi Agrawal  
**Status:** Pending Client Approval  
**Submission Deadline:** 28 December 2026

### Next Steps
1. Review the document against the official client Brief.
2. Confirm the client file-loading requirements.
3. Finalize measurable targets from Section 10.
4. Review the risk assessment.
5. Submit the design document with a short summary and repository link.
6. Wait for client approval before proceeding beyond the first development slice.

