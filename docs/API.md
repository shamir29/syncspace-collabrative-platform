# API overview

Base URL: `/api/v1`

Authentication responses use:

```json
{"success":true,"message":"Authentication successful","data":{"accessToken":"...","tokenType":"Bearer","user":{"id":1,"fullName":"Example","email":"example@email.com"}}}
```

Core endpoints:

- `POST /auth/register`
- `POST /auth/login`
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
