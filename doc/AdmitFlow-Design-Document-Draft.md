# AdmitFlow Phase 1 – Design Document Draft

**Project:** AdmitFlow Phase 1: Applications, Eligibility and Allotment

> This is an initial design proposal based on the Week 1 task instructions and the project title visible in LogicVeda. Confirm the detailed requirements in the project Brief before treating the proposed entities, rules, or workflows as final.

# AdmitFlow Phase 1 – Design Document Draft

**Project:** Applications, Eligibility and Allotment  
**Status:** Draft – Pending Client Approval

## 1. Data Model

**Owner: Gitanjali**

Responsible for identifying data entities, attributes, primary keys, foreign keys, relationships, constraints, and preparing the Entity Relationship (ER) diagram.

**Initial entities to review against the Brief:**

- Applicant
- Application
- Programme
- Eligibility Criteria
- Document
- Allotment
- User
- Role

**Initial relationship ideas:**

- An applicant may submit one or more applications, subject to client policy.
- An application may be evaluated against one or more eligibility criteria.
- An eligible application may be considered for allotment.
- An allotment record should be linked to the relevant application and programme, as confirmed by the Brief.

The exact attributes, cardinalities, keys, and constraints must be confirmed from the client requirements.

## 2. Business Rules

**Owner: Palash**

Responsible for documenting and implementing the rules governing application submission, validation, eligibility checking, and application status changes.

**Initial rules to confirm:**

- All required application fields must be provided.
- Applications must be validated before eligibility is evaluated.
- Eligibility decisions must follow the criteria approved by the client.
- Application status changes must follow an agreed workflow.
- Duplicate submissions and corrections must be handled according to client policy.
- Application status changes should be recorded with timestamps and responsible users, where audit tracking is required.

## 3. Allotment Approach

**Owner: Palash**

Responsible for documenting the allotment workflow, allocation inputs, validation, and recording of allotment outcomes.

**Proposed high-level workflow:**

1. Identify applications that have passed the required eligibility checks.
2. Apply the client-approved allotment criteria and priorities.
3. Validate available seats or capacity, where applicable.
4. Prevent allocation beyond the approved available capacity.
5. Record the allotment decision and its status.
6. Make the outcome available to authorized users.

The ranking, tie-breaking, seat limits, and offer/acceptance process must be confirmed from the Brief. No allocation criteria are assumed at this stage.

## 4. Security Approach

**Owner: Kavya**

Responsible for documenting authentication, authorization, role permissions, and protection of applicant information.

**Initial security considerations:**

- Require authenticated access for protected operations.
- Apply role-based permissions for applicants, reviewers, and administrators, if these roles are confirmed.
- Restrict applicants to accessing their own application information.
- Restrict reviewers to applications permitted by their assigned responsibilities.
- Validate inputs on the backend.
- Store passwords using a secure password-hashing mechanism if password-based authentication is used.
- Protect API endpoints and avoid exposing sensitive information in logs or responses.
- Ensure applicant documents are accessible only to authorized users.

## 5. System Design & Integration

**Owner: Preetesh**

Responsible for coordinating the overall architecture, API contracts, and integration of the frontend, backend, and database modules.

**Integration responsibilities:**

- Define API request and response structures.
- Coordinate communication between frontend and backend.
- Ensure consistent data exchange between modules.
- Coordinate integration testing.
- Maintain agreement on API contracts and database changes.

API endpoints and integration details will be finalized after reviewing the client requirements and data model.

---

## Document Approval

**Prepared by:** AdmitFlow Development Team

**Review status:** Pending Client Approval

**Next action:** Review the proposed design against the official project Brief, incorporate client feedback, and finalize the design before implementation.
