## Publishing
- `POST /api/publish/web` – Publish to web
- `POST /api/publish/pdf` – Export as PDF
- `POST /api/publish/social` – Publish to social media

## Analytics
- `GET /api/analytics/article/{id}` – Article analytics

## Collaboration
- `POST /api/comments` – Add comment
- `GET /api/comments/{articleId}` – Get comments for article

## Admin
- `GET /api/admin/users` – List users
- `PUT /api/admin/user/{id}` – Update user
- `DELETE /api/admin/user/{id}` – Delete user
# API Reference

## Authentication
- `POST /api/auth/register` – Register new user
- `POST /api/auth/login` – Login
- `POST /api/auth/reset` – Password reset

## Content
- `GET /api/articles` – List articles
- `POST /api/articles` – Create article
- `PUT /api/articles/{id}` – Update article
- `DELETE /api/articles/{id}` – Delete article

## AI
- `POST /api/ai/suggest` – Get content suggestions
- `POST /api/ai/grammar` – Grammar check
- `POST /api/ai/plagiarism` – Plagiarism check

## Workflow
- `POST /api/workflow/submit` – Submit for review
- `POST /api/workflow/approve` – Approve article


