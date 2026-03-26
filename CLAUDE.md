# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## Project Overview

MJ-Blog (NeatAdmin) is a Spring Boot multi-module Maven project that serves as a comprehensive blog and content management system with administrative capabilities. The project integrates with EMS (Enterprise Management System) through IoT modules using MQTT and SFTP protocols.

## Build Commands

### Package and Build
```bash
# Build entire project and create fat JAR
mvn clean package

# Skip tests during build (project is configured to skip tests by default)
mvn clean install
```

### Run Application
```bash
# After building, run the application
java -jar target/mojian-blog.jar

# Default port: 8801
```

### Development Mode
```bash
# Run with development profile active
spring.profile.active=dev
```

## Architecture Overview

### Multi-Module Structure
The project follows a multi-module Maven architecture with 12 modules:

**Core Modules:**
- `knot-server` - Main application entry point (NeatAdminApplication)
- `knot-commom` - Shared entities, utilities, and common code
- `knot-admin` - Administrative backend functionality
- `knot-api` - Public API endpoints

**Feature Modules:**
- `knot-auth` - Sa-Token based authentication/authorization
- `knot-file` - File management and OSS integration
- `knot-quartz` - Job scheduling
- `knot-redis` - Redis caching integration
- `knot-sms` - SMS service integration
- `knot-pay` - Payment processing
- `knot-chart` - Data visualization

**EMS Integration Modules:**
- `knot-define` - Custom EMS configurations

### Technology Stack
- **Framework**: Spring Boot 2.7.0
- **Java**: 1.8
- **Database**: MySQL with MyBatis-Plus 3.5.2 ORM
- **Authentication**: Sa-Token 1.39.0
- **API Documentation**: Knife4j
- **Build Tool**: Maven

### Data Architecture
The system uses a multi-database configuration:
- **Master**: Primary MySQL database (gcc)
- **Slave**: Secondary MySQL database (iscadadb)

### Key Configuration Files
- `knot-server/src/main/resources/application.yml` - Main configuration
- `knot-server/src/main/resources/application-dev.yml` - Development environment
- `pom.xml` - Root Maven configuration (builds fat JAR as `mojian-blog.jar`)

### Domain Model
The system manages:
- **Content**: Articles, Categories, Tags, Moments, Comments
- **User Management**: Users, Roles, Menus, Permissions
- **Media**: Photos, Albums, Resources
- **Communication**: Messages, Chat, Friend connections
- **System**: Configurations, Dictionaries, Logs, Jobs
- **EMS**: MQTT devices, SFTP connections, Gateways, Stations

### API Structure
- **Admin APIs**: `/admin/**` - Administrative operations
- **Public APIs**: `/api/**` - Public access endpoints
- **Authentication**: `/auth/**` - Login/logout operations
- **Documentation**: `/swagger-ui.html` - API documentation (Knife4j)

### Security Configuration
- Token-based authentication using Sa-Token
- 7-day token expiration (604800 seconds)
- UUID token style
- Concurrent login support
- Authorization header: `Authorization`

## Development Guidelines

### Database Operations
- Use MyBatis-Plus for ORM operations
- XML mappers located in `knot-server/src/main/resources/mapper/`
- Entities in `knot-commom/src/main/java/com/mojian/entity/`
- Auto-increment primary keys configured

### Code Organization
- Controllers handle HTTP requests and responses
- Services contain business logic
- Mappers handle database operations
- Entities represent domain models
- Common utilities in `knot-commom` module