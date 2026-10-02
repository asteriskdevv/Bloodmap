# Design Revisions

This document contains revised design throughout the legacy project rebuild.

## Drop anonymous authentication - 24 Aug 2026
Commit #`4dd0dc1`..`59d08c8`

### Initial design
- Implementation intent was to allow the users to donate blood with ease, without any authentication.
- Users were allowed to authenticate themselves using Firebase Auth anonymous authentication.
- Users with anonymous accounts could apply the blood donation.
- Users with anonymous accounts could promote to users with authentication while preserving their donation records.

### Reasoning
While ensuring endpoints to be accessible by `user.role`, and to require parameters such as `user.name`, we decided to run simple E2E test for authentication via Firebase Auth, and identify what response it returns.

After testing, we identified that users with Email and Passwords authentication also had their `name` absent, and require update to put name to their Firebase Auth profiles. Moreover, updating name did not issue new token. Since the token is the snapshot taken at the time of issue, we had to acquire new token to store user information to the server's database provisioning.

Therefore, we designed the registration flow as:
| Email/Password | Anonymous | Description |
| --- | --- | --- |
| Register(Email, Password) | Signin anonymous | |
| Update(Name) | - | | 
| Login(Email, Password) | - | An internal login operation to issue new token |
| GET /me | GET /me | Database provisioning |

Upon this flow, we met a technical difficulty that the server cannot distinguish whether the `GET /me` request was sent from the user, or the anonymous account, therefore the absence of `name` no longer implied an anonymous account.

In addition to the technical difficulty, anonymous blood donation is not viable in practice. since the donation centers verify identity in person.

### Revised design
- removed anonymous authentication from the design.
- ALL users must authenticate through Google or Email/Password.


## Revise staff application approve/reject approach - 25 Aug 2026
Commit #`6c61695`..`35f14c2`

### Initial design
- While application has 3 different user models: { `User`, `Staff`, `Admin` }, server has 1 user entity containing all columns of user models.
- Implementation intent was to ensure the `Staff` having `staffApplication` as null. 

### Reasoning
Due to the difference between models between the application and server, our initial approach for promoting `User` to `Staff` was to set `User(server)` 's staffApplication `REJECTED` or `PENDING`, and to set staffApplication field null on `Admin`'s approval. 

```mermaid
flowchart TD
    user_admin[Admin]
    setStaff["setRole(staff)"]
    set_app_approve["ApplicationStatus(null)"]
    set_app_reject["ApplicationStatus(REJECTED)"]

    user_admin -->|Approve| set_app_approve --> setStaff
    user_admin -->|Reject| set_app_reject
    
```

On this basis, we decided to intentionally exclude `APPROVED` only. as `User(server)`'s `role` will be set to `Staff` as soon as approval to prevent any case `Staff` having non-null `staffApplication`.

The problem was revealed while implementing `PATCH /users/{id}`.
When we began implementing the approval endpoint, the request had no way to express which decision the admin had made. `APPROVED` did not exist in `staffApplication`, so `UserUpdateRequest` could only carry `PENDING` or `REJECTED`, but `PENDING` is not a decision(as admins are assessing the pending application). 

Hence, we first considered treating a null value as approval, since approval would set the field to null. However we dropped this for two reasons:
- In JSON, `{"staffApplication": null}` is indistinguishable if the value is missing, or `APPROVED`.
- An empty, or invalid requestBody could be received as null as well, and therefore server would be unable to distinguish it.

Alternatively, we moved to expand the Enum variable to store `APPROVED`. This approach brought the issue back that `Staff` could have a non-null `staffApplication`. However, we found that this issue can be addressed in much easier way: that DTO can control what application receives, and application can reconstruct the Staff model ignoring the unnecessary fields.

### Revised design
- `staffApplication` now includes `APPROVED`.
- the `CHECK` constraint must include `APPROVED`.

## Revise `GET /markers/{id}/donations` to get donations of a day - 27 Aug 2026
Commit #`91b92a0`

### Initial design
- No boundaries were applied, and therefore all donation records of a marker were returned.

### Reasoning
Since blood dination is not a common event and requires terms to apply for another donation, accumulated records over time were not an issue for users. 

However, it became an issue for the markers. As donation sites normally stores donation records gathered from huge amount of people, our initial design to acquire entire list of donations did not fit with the user case - **When a staff is sorting the list of upcoming donation applications at a donation site, they will normally require the applications of a day. Not the past, nor the future.**

On this basis, we decided to set the boundary to return donations that is registered on one day.

However, this accompanied different problem to solve alongwith its benefits. Considering that the applications are desigend to be used across multiple regions and servers are normally deployed on a cloud, or a fixed on-premises, `scheduledAt` is bounded to applicant's timezone constraints.

This problem was addressed by taking their timezone and the date as parameters. 
With these parameters, the endpoint queries the database and returns the donation applications that are scheduled from the start of the day, and the start of the next day.

### Revised design
- `GET /markers/{id}/donations` now requires parameters date, and zone id.
- Now returns list of donations that are scheduled during the day.

## Change the property of `UserResposne` Dto - 03 Oct 2026
Commit #`d7eef66`..`2f9d533`

### Initial design
- Initial design was to display the markerID on my account section.

### Reasoning
Initial Idea was to display the marker ID on my account section so that the staffs can identify which marker they are assgiend to.

However, since My Account section does not show the map, the ID itself was indistinguishable from other markers unless the staffs move to map activity and search the marker with the ID. 

This problem was addressed by changing the UserResponse to include marker's name instead of marker's ID, allowing the staffs to identify which marker they are assigned by identifiable names. This approach worked as the marker.name was a UNIQUE Column of the marker entity.

### Revised design
- `UserResponse` now have Marker's name instead of Marker's ID.


## remove FirebaseUid from app-model

### Initial design
- Initial design was to store the firebaseUid in the client models.

### Reasoning
Initially, the clinet models were designed to hold firebaseUid so that the app could include it in API requests to identify the user.

However, after adopting Firebase ID Token authentication, the app instead sends the ID Token in the authorization header.
The server then validates the token and extracts the firebaseUid to identify the user.
Therefore, the client models no longer need to store firebaseUid for API requests.

This approach also aligns backend authentication with the signed-in user management through the Firebase SDK. as Token renewing and caching is handled through the FirebaseSDK, and thus the application do not have to implement any logic regarding the token management.

### Revised design
- `firebaseUid` prooperty was never included from the implementation.
- Retrieve `idToken` from firebase using the Firebase SDK that user is authenticated to.