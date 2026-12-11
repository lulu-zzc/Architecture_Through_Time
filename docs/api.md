# API Reference

This document describes the HTTP endpoints currently implemented by the Architecture Through Time backend.

## Conventions

### Base URL

Call the paths in this document relative to the backend server.

During frontend development, Vite proxies requests beginning with `/api` to the backend. The `/api` prefix belongs to the frontend development proxy; it is not part of the backend controller paths documented below.

### Authentication

Endpoints marked **Authenticated** require a JWT in the `token` request header:

```http
token: <your-jwt>
```

Send the token itself, without a `Bearer` prefix. The backend obtains the current user's ID from the token. Do not send a user ID to identify the current user unless an endpoint explicitly requests one.

### Request and response formats

Unless specified otherwise:

- Request bodies use `Content-Type: application/json`.
- Responses use JSON.
- A successful response usually has this envelope:

```json
{
  "code": 1,
  "msg": "success",
  "data": null
}
```

`data` may be an object, an array, a string, or `null`, depending on the endpoint.

Some business failures return `"code": 0`. Validation and authorization failures may also return an HTTP error status with the same response envelope. A request rejected by the token interceptor may return HTTP 401 without a JSON body. Clients should check both the HTTP status and the response `code`.

### Pagination

The `page` query parameter starts at **1**. Paginated responses place the page count, total item count, and current page items inside `data`. The item field and page size vary by endpoint.

### Verification codes

Email verification codes are **eight-digit strings**. Keep them as strings so a leading zero is preserved.

A code-request endpoint returns:

```json
{
  "challengeId": "a-generated-challenge-id",
  "expiresInSeconds": 600,
  "resendAfterSeconds": 60
}
```

The exact remaining times may vary for a repeated request. Pass `challengeId` and the emailed `code` to the corresponding verification endpoint. The challenge ID is not a JWT.

---

## Architecture

### `GET /architecture`

**Public.** Returns buildings for the map.

| Query parameter | Type | Description |
| --- | --- | --- |
| `startYear` | Integer | Start of the year range |
| `endYear` | Integer | End of the year range |
| `style` | Integer list | Style IDs, for example `style=1,2` |

Example:

```http
GET /architecture?startYear=1300&endYear=1885&style=1,2
```

`data` is an array of buildings containing fields such as `id`, `name`, `year`, `style`, `longitude`, and `latitude`.

### `GET /architecture/search`

**Public.** Searches building names. No use yet.

| Query parameter | Type | Description |
| --- | --- | --- |
| `name` | String | Full or partial building name |

`data` is an array of building summaries. Summary fields include `id`, `name`, `mainImage`, `constructionPeriod`, `style`, and `location`.

### `GET /architecture/informationCard`

**Public.** Retrieves building summaries by ID.

| Query parameter | Type | Description |
| --- | --- | --- |
| `ids` | Integer list | Building IDs, for example `ids=1,2` |

`data` is an array of building summaries.

### `GET /architecture/suggestions`

**Public.** Returns up to four randomly selected building summaries for the search panel. No parameters are required.

Each request makes a new random selection. Buildings are not repeated within the same response. If fewer than four buildings exist, the response contains the available buildings; if none exist, `data` is an empty array.

Summary fields include `id`, `name`, `style`, `location`, `constructionPeriod`, and `mainImage`.

Example response:

```json
{
  "code": 1,
  "msg": "success",
  "data": [
    {
      "id": 7,
      "name": "Example Building",
      "style": 2,
      "location": "Paris, France",
      "constructionPeriod": "1900",
      "mainImage": "https://example.com/building.jpg"
    }
  ]
}
```

### `GET /architecture/detail/{id}`

**Public.** Retrieves the detailed information card for one building.

| Path parameter | Type | Description |
| --- | --- | --- |
| `id` | Integer | Building ID |

`data` contains the building's basic information and available detail fields, including `location`, `summary`, `height`, `constructionPeriod`, `visitorStatus`, `preservationStatus`, `preservationCondition`, `famousFor`, and `mainImage`.

It may also contain `influenceList`, `historicalContextList`, `galleryList`, `achievementList`, `commentList`, `uploader`, and related buildings grouped under `relatedByStyle`, `relatedByYear`, `relatedByLocation`, and `relatedByFeature`. Optional fields may be `null` or empty.

Only gallery photos with the permitted state are returned for the building.

### `GET /architecture/random`

**Public.** Returns a randomly selected building with the detailed information-card structure described above.

### `GET /architecture/user`

**Authenticated.** Returns the current user's published buildings.

| Query parameter | Type | Description |
| --- | --- | --- |
| `page` | Integer | Page number, starting at 1 |

Each page contains up to **6** buildings.

```json
{
  "totPage": 2,
  "totArch": 8,
  "architectures": []
}
```

The object above is the value of the response envelope's `data` field.

---

## Styles and countries

### `GET /style`

**Public.** Returns all architectural styles. Each item may contain `id`, `name`, `color`, `borderImage`, and `styleOrder`.

### `GET /country`

**Public.** Returns all countries stored in the backend country table. Each item contains `id` and `name`.

The frontend also has its own country list. This endpoint returns database records; it does not return the frontend's static list.

---

## Users and accounts

### `POST /user/signup`

**Public.** Starts registration and sends a verification code to the supplied email address. This step does not create the permanent user account.

```json
{
  "username": "example-user",
  "password": "<your-password>",
  "email": "user@example.com",
  "bio": "Optional profile text",
  "country": 187,
  "city": "Seattle"
}
```

Required fields: `username`, `password`, and `email`.

Optional fields: `bio`, `country`, and `city`.

The backend password policy requires at least **12 characters**, allows at most **72 UTF-8 bytes**, and rejects certain common or repeated passwords. The response `data` is a verification challenge containing `challengeId`, `expiresInSeconds`, and `resendAfterSeconds`.

### `POST /user/signup/verify`

**Public.** Verifies the signup code, creates the account, and signs in the new user.

```json
{
  "challengeId": "a-generated-challenge-id",
  "code": "01234567"
}
```

On success, `data` contains `id`, `username`, `avatar`, `token`, and `valid`.

### `GET /user/me`

**Authenticated.** Returns the current user's profile. Its fields include `id`, `username`, `email`, `avatar`, `bio`, `country`, `city`, `createTime`, and `updateTime`. The password value is not selected for this response.

### `PUT /user`

**Authenticated.** Updates the current user's profile.

```json
{
  "username": "updated-name",
  "bio": "Updated profile text",
  "country": 187,
  "city": "Seattle"
}
```

The backend updates these four fields and `updateTime`. Email, avatar, and password have separate endpoints. Successful `data` is `null`.

### `PUT /user/avatar`

**Authenticated.** Updates the current user's avatar URL.

```json
{
  "avatar": "https://example.com/avatar.png"
}
```

Upload the file separately if needed, then pass its URL here. Successful `data` is `null`.

### `PUT /user/password`

**Authenticated.** Changes the password using the current password.

```json
{
  "currentPassword": "<current-password>",
  "newPassword": "<new-password>"
}
```

The new password follows the backend password policy described under signup. Successful `data` is `null`.

### `POST /user/password/code/request`

**Authenticated.** Sends a password-change code to the current user's verified email address. No JSON body is required.

`data` is a verification challenge.

### `PUT /user/password/code`

**Authenticated.** Changes the password using the emailed code.

```json
{
  "challengeId": "a-generated-challenge-id",
  "code": "01234567",
  "newPassword": "<new-password>"
}
```

Successful `data` is `null`.

### `POST /user/email/change-request`

**Authenticated.** Checks the current password and sends a verification code to the new email address. The account's email is not changed yet.

```json
{
  "currentPassword": "<current-password>",
  "newEmail": "new-address@example.com"
}
```

`data` is a verification challenge. A new request can invalidate an earlier code; resend timing and attempt limits apply.

### `PUT /user/email`

**Authenticated.** Verifies the code and completes the email change.

```json
{
  "challengeId": "a-generated-challenge-id",
  "code": "01234567"
}
```

Successful `data` is `null`.

### `GET /user/search`

**Public.** Returns one user's public profile.

| Query parameter | Type | Description |
| --- | --- | --- |
| `id` | Integer | User ID |

The public profile contains `id`, `username`, `avatar`, `bio`, `country`, and `city`. It does not provide the user's password or email.

### `GET /user/search/batch`

**Public.** Returns public information for multiple users.

| Query parameter | Type | Description |
| --- | --- | --- |
| `ids` | Integer list | From 1 to 100 positive user IDs |

Example:

```http
GET /user/search/batch?ids=1,2,3
```

`data` is an array of public user information.

### `DELETE /user`

**Authenticated.** Permanently deletes the current user account.

The current implementation also removes the user's saved-building records, comments, temporary-building submissions, and photo likes. Published architectures and gallery photos are retained. A former uploader may no longer have a resolvable user profile.

Successful `data` is `null`.

---

## Comments

### `POST /comment`

**Authenticated.** Adds a comment to a building. The author ID comes from the token.

```json
{
  "idArch": 1,
  "comment": "A comment about the building."
}
```

Successful `data` is `null`.

### `DELETE /comment`

**Authenticated.** Deletes one of the current user's comments.

| Query parameter | Type | Description |
| --- | --- | --- |
| `id` | Integer | Comment ID |

Example: `DELETE /comment?id=12`

Successful `data` is `null`.

### `GET /comment/user`

**Authenticated.** Returns the current user's comments.

| Query parameter | Type | Description |
| --- | --- | --- |
| `page` | Integer | Page number, starting at 1 |

Each page contains up to **15** comments. Response `data` has this structure:

```json
{
  "totPage": 1,
  "totComment": 3,
  "comments": []
}
```

---

## Saved buildings

### `POST /savedArchitecture`

**Authenticated.** Saves a building for the current user.

```json
{
  "idArch": 1
}
```

Successful `data` is `null`.

### `DELETE /savedArchitecture`

**Authenticated.** Deletes a saved-building record belonging to the current user.

| Query parameter | Type | Description |
| --- | --- | --- |
| `id` | Integer | Saved record ID, not the building ID |

Example: `DELETE /savedArchitecture?id=12`

Successful `data` is `null`.

### `GET /savedArchitecture`

**Authenticated.** Returns the current user's saved buildings.

| Query parameter | Type | Description |
| --- | --- | --- |
| `page` | Integer | Page number, starting at 1 |

Each page contains up to **12** records. Response `data` contains `totPage`, `totSavedArch`, and `savedArchitectures`.

### `GET /savedArchitecture/haveSavedArch`

**Authenticated.** Checks whether the current user has saved a building.

| Query parameter | Type | Description |
| --- | --- | --- |
| `idArch` | Integer | Building ID |

If saved, `data` is an object such as `{"id": 12}`, where `id` is the saved record ID. Otherwise, `data` is `null`.

### `DELETE /savedArchitecture/all`

**Authenticated.** Deletes all saved-building records belonging to the current user. Successful `data` is `null`.

---

## Building submissions

### `POST /temporaryArchitecture`

**Authenticated.** Submits a building for manual review. The submitting user ID comes from the token.

```json
{
  "name": "Example Building",
  "city": "Seattle",
  "country": 187,
  "time": 2008,
  "style": 1,
  "image": "https://example.com/building.jpg",
  "comment": "Optional information about the building."
}
```

Required fields: `name`, `city`, `country`, and a nonempty `image` URL.

Optional fields: `time`, `style`, and `comment`.

`country` and `style` are integer IDs. The request uses **`time`**, not `year`, and does not use `location`. `comment` is a **string**.

The backend sets the submission time and initial review state. Successful `data` is `null`. A duplicate published or pending building name may produce a response with `"code": 0`.

### `GET /temporaryArchitecture`

**Authenticated.** Returns the current user's building submissions, including pending, approved, and rejected records.

| Query parameter | Type | Description |
| --- | --- | --- |
| `page` | Integer | Page number, starting at 1 |

Each page contains up to **12** records. Response `data` contains `totPage`, `totTempArch`, and `temporaryArchitectures`.

A record may contain `id`, `idUser`, `name`, `city`, `country`, `time`, `style`, `image`, `comment`, `createTime`, `state`, and `idArch`. Review states are `0` for pending, `1` for approved, and `-1` for rejected. Approved records may include an `architecture` object for the corresponding published building.

---

## Gallery photos

### `POST /gallery`

**Authenticated.** Adds a gallery photo record to an existing building.

```json
{
  "idArch": 1,
  "image": "https://example.com/photo.jpg",
  "caption": "Optional caption",
  "uploaderId": 5,
  "source": "Optional source"
}
```

Required fields in the supplied API contract: `idArch`, `image`, and `uploaderId`. Optional fields: `caption` and `source`.

This endpoint records an image URL. To send image bytes to OSS, use `POST /upload` first.

### `GET /gallery`

**Authenticated.** Returns photos uploaded by the current user.

| Query parameter | Type | Description |
| --- | --- | --- |
| `page` | Integer | Page number, starting at 1 |

Each page contains up to **15** photos. Response `data` contains `totPage`, `totImage`, and `galleries`. A gallery item may include `id`, `idArch`, `image`, `caption`, `likes`, `uploaderId`, `uploadTime`, `source`, and `state`.

Banned photos may appear with a placeholder image URL.

### `DELETE /gallery/{idGallery}`

**Authenticated.** Deletes one gallery photo belonging to the current user.

Successful `data` contains:

```json
{
  "ossDeletionPending": false
}
```

`ossDeletionPending` indicates whether removal of the corresponding OSS object is still pending.

### `DELETE /gallery/all`

**Authenticated.** Deletes the current user's deletable gallery photos.

Successful `data` contains `deletedCount` and `ossDeletionPending`.

### Scheduled main-image update

The backend also runs an internal scheduled task at **02:00 server time** to update building main images from gallery photos. This task is **not an HTTP endpoint**.

---

## Liked photos

### `POST /likedImage/{idGallery}`

**Authenticated.** Likes a gallery photo. The user ID comes from the token. Successful `data` is `null`.

### `DELETE /likedImage/{idGallery}`

**Authenticated.** Removes the current user's like from a gallery photo. Successful `data` is `null`.

### `GET /likedImage`

**Authenticated.** Returns gallery photos liked by the current user.

| Query parameter | Type | Description |
| --- | --- | --- |
| `page` | Integer | Page number, starting at 1 |

Each page contains up to **12** photos. Response `data` contains `totPage`, `totImage`, and `galleries`.

### `DELETE /likedImage/all`

**Authenticated.** Removes all of the current user's photo likes and updates the affected like counts. Successful `data` is `null`.

---

## Photo reports

### `POST /report`

**Public.** Reports a gallery photo.

```json
{
  "idGallery": 1,
  "reason": 4,
  "note": "Please review this photo."
}
```

`idGallery` and `reason` identify the report. `note` is an optional **string**.

The reason values defined in the backend model are:

| Value | Reason |
| --- | --- |
| `1` | Incorrect information |
| `2` | Not related to this building |
| `3` | Inappropriate content |
| `4` | Copyright violation |
| `5` | Low quality or duplicate |

Successful `data` is `null`.

---

## Login

### `POST /login`

**Public.** Signs in with an email address and password.

```json
{
  "email": "user@example.com",
  "password": "<your-password>"
}
```

On success, `data` contains `id`, `username`, `avatar`, `token`, and `valid`. Incorrect credentials produce a response with `"code": 0`.

### `POST /login/code/request`

**Public.** Requests an email login code.

```json
{
  "email": "user@example.com"
}
```

`data` is a verification challenge. For an unknown or unverified email address, the endpoint can return the same type of success response without sending an email.

### `POST /login/code/verify`

**Public.** Verifies an email login code and signs in the user.

```json
{
  "challengeId": "a-generated-challenge-id",
  "code": "01234567"
}
```

On success, `data` contains `id`, `username`, `avatar`, `token`, and `valid`.

---

## Image upload

### `POST /upload`

**Public in the current backend configuration.** Uploads a file to Alibaba Cloud OSS.

Send `multipart/form-data` with a file field named **`file`**. The backend configuration limits the file size to **8 MB**.

On success, `data` is the uploaded image's URL:

```json
{
  "code": 1,
  "msg": "success",
  "data": "https://example.com/uploaded-image.jpg"
}
```

Passing that URL to an endpoint such as `PUT /user/avatar` or `POST /temporaryArchitecture` is a separate operation.