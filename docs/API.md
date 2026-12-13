# API overview

Base URL: `/api/v1`

Authentication responses use:

```json
{"success":true,"message":"Authentication successful","data":{"id":1,"fullName":"Example","email":"example@email.com","avatarUrl":null}}
```

`POST /auth/register` and `POST /auth/login` set the `HttpOnly` `SYNCSPACE_TOKEN` cookie; the JWT is not returned in the response body. Call `GET /auth/csrf` to obtain the CSRF token before sending state-changing requests, and include it in the `X-XSRF-TOKEN` header. The frontend client handles this automatically. Use `POST /auth/logout` to expire the authentication cookie.

Core endpoints:

- `GET /auth/csrf`
- `POST /auth/register`
- `POST /auth/login`
- `POST /auth/logout`
- `GET /auth/me`
- `GET|POST /workspaces`
- `GET|PUT|DELETE /workspaces/{id}`
- `GET|DELETE /workspaces/{id}/members/{userId}`
- `POST /workspaces/{id}/invitations`
- `POST /invitations/accept`
- `GET|POST /workspaces/{id}/cards`
- `PUT|PATCH|DELETE /workspaces/{id}/cards/{cardId}`
- `GET|POST /cards/{cardId}/comments`
- `GET|POST /workspaces/{id}/messages`
- `GET /workspaces/{id}/activity`
- `GET /notifications`
- `PATCH /notifications/{id}/read`
- `PATCH /notifications/read-all`
- `POST /workspaces/{id}/ai/summary`
- `POST /workspaces/{id}/ai/action-items`
- `POST /workspaces/{id}/ai/questions`
- `POST /workspaces/{id}/ai/task-suggestions`
