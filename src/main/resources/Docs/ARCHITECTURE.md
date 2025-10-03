# Architecture

## Overview
AegisQ is built as a modular Spring Boot application. Each module handles a core aspect of the publishing workflow, with clear separation of concerns and RESTful APIs for communication.

## Modules
- **Authentication**: User login, registration, roles, JWT security
- **Content**: CRUD for articles, media, versioning
- **AI**: Integrates with external AI APIs for suggestions, grammar, plagiarism
- **Workflow**: Manages draft, review, publish states
- **Publishing**: Handles export and distribution
- **Analytics**: Collects and reports usage data
- **Collaboration**: Comments, notifications
- **Admin**: User/content management, settings

## Data Flow
1. User logs in (Authentication)
2. Creates/edits content (Content, AI)
3. Submits for review (Workflow)
4. Reviewer approves (Workflow)
5. Content published (Publishing)
6. Analytics tracked (Analytics)

## Technology
- **Spring Boot**: REST APIs, service layer
- **Database**: PostgreSQL (entities: User, Article, Comment, etc.)
- **AI Integration**: REST clients to external APIs
- **Security**: JWT, OAuth2

## Example Entity Relationships
- User <-> Article (author)
- Article <-> Comment
- Article <-> WorkflowState

## Extensibility
- New modules can be added (e.g., notifications, payments)
- API-first design for frontend integration
# AI-Powered Publishing Software

## Overview
AegisQ is an AI-powered publishing platform designed to streamline content creation, editing, and publishing workflows. It leverages artificial intelligence to assist users in generating, improving, and distributing high-quality content across multiple channels.

## Key Features
- User authentication and role management
- Rich content creation and editing
- AI-powered content suggestions and editing
- Workflow management (draft, review, publish)
- Multi-platform publishing (web, PDF, social media)
- Analytics and reporting
- Collaboration tools (comments, versioning)
- Integration with external APIs (plagiarism, grammar)
- Admin dashboard

## Technology Stack
- Backend: Java, Spring Boot
- Database: PostgreSQL
- AI Integration: External APIs / Embedded models
- Security: JWT, OAuth2
- Frontend: (Planned) React/Angular

## Quick Start
See [SETUP.md](SETUP.md) for instructions.

## Documentation
- [FEATURES.md](FEATURES.md)
- [ARCHITECTURE.md](ARCHITECTURE.md)
- [API.md](API.md)
- [SETUP.md](SETUP.md)
- [CONTRIBUTING.md](CONTRIBUTING.md)
- [ROADMAP.md](ROADMAP.md)
- [USERGUIDE.md](USERGUIDE.md)

