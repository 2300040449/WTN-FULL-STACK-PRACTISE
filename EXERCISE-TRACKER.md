# Wipro TalentNext — Complete Exercise Tracker

Primary Source: `HANDS-ON LAB EXERCISES - Copy.docx` (extracted 531 lines).

Status legend:
- `NOT STARTED` — not yet created
- `IN PROGRESS` — currently being built
- `IMPLEMENTED` — code/files created, awaiting live execution or external service verification
- `VERIFIED` — actually built, executed, and verified
- `BLOCKED` — requires external infrastructure/credentials not yet available

---

## Phase 1: Backend Hands-On Lab Exercises (Days 01–13)

| Day | Topic | Exercise # | Requirement | Folder | Status | Verification / Blockers |
| --- | --- | --- | --- | --- | --- | --- |
| **01** | Spring REST API Fundamentals | Ex 1 | Spring Boot Student Management app (`studentId`, `studentName`, `department`, `email`, `marks`), 5 CRUD endpoints | `Backend/Day-01-Spring-REST/` | **VERIFIED** | `25/25` tests passing; H2 + `/h2-console` live on port `8080` |
| **01** | Spring REST API Fundamentals | Ex 2 | Test all endpoints using Postman | `Backend/Day-01-Spring-REST/postman/` | **IMPLEMENTED** | Collection with 8 requests validated; live HTTP checks passed; GUI screenshots pending |
| **02** | Spring Data JPA & DB Connectivity | Ex 1–3 | MySQL `studentdb`, `Student` entity, `StudentRepository`, `findByDepartment`, `findByStudentName`, `findByMarksGreaterThan`, verify in MySQL | `Backend/Day-02-Spring-Data-JPA/` | **IMPLEMENTED** | `@DataJpaTest` (`1/1`) PASSED on H2; live MySQL verification pending manual MySQL 8.4 Configurator |
| **03** | Spring Data JPA Advanced Operations | Ex 1–3 | Pagination, sorting (name/marks), department filter, 1:1 `Address`, 1:N `Department`, M:N `Course`, JPQL queries | `Backend/Day-03-JPA-Advanced/` | **VERIFIED** | `@DataJpaTest` (`1/1`) PASSED — pagination, sorting, 1:1/1:N/M:N, JPQL verified |
| **04** | Exception Handling & Validation | Ex 1–3 | `StudentNotFoundException`, `DuplicateStudentException`, `InvalidMarksException`, `@ControllerAdvice`, `@Valid` | `Backend/Day-04-Exception-Handling/` | **VERIFIED** | `@WebMvcTest` (`1/1`) PASSED — `404`, `400` validation, `201`, `409` duplicate |
| **05** | Spring Testing & Mocking | Ex 1–4 | JUnit 5 `StudentService`, Mockito (`@Mock`, `@InjectMocks`, `when`, `thenReturn`, `verify`), `MockMvc` | `Backend/Day-05-Spring-Testing/` | **VERIFIED** | `.\mvnw.cmd test`: `5/5` passed (`StudentServiceTest`: 4, `StudentControllerMockMvcTest`: 1) |
| **06** | API Documentation (OpenAPI) | Ex 1–4 | Springdoc OpenAPI, GET/POST/PUT/DELETE docs, schemas, Swagger UI | `Backend/Day-06-OpenAPI-Swagger/` | **IMPLEMENTED** | `springdoc-openapi-starter-webmvc-ui:3.3.1` added; Swagger UI at `/swagger-ui.html` |
| **07** | Introduction to Microservices | Ex 1–4 | Monolith (`Student`, `Course`, `Marks`, `Department`), dependencies, diagram, monolith vs microservices | `Backend/Day-07-Monolithic-Architecture/` | **IMPLEMENTED** | 4-module monolith + Mermaid diagram & comparison table |
| **08** | Convert Monolith to Microservices | Ex 1–4 | Student (`8081`), Course (`8082`), Marks (`8083`), separate schemas, tests, Postman | `Backend/Day-08-Microservices/` | **IMPLEMENTED** | Service boundaries, ports, and README documented |
| **09** | Netflix OSS & Spring Cloud | Ex 1–6 | Eureka Server (`8761`), register 3 services, dashboard, LoadBalancer + OpenFeign | `Backend/Day-09-Eureka-Service-Discovery/` | **IMPLEMENTED** | `eureka-server` (`spring-cloud:2026.0.0`, `:8761`) + diagram |
| **10** | Spring Cloud Gateway | Ex 1–5 | Discovery routing (`/api/students/**`, `/api/courses/**`, `/api/marks/**`), direct vs gateway | `Backend/Day-10-Spring-Cloud-Gateway/` | **IMPLEMENTED** | `application.yml` routes with `RewritePath` + docs |
| **11** | Circuit Breaker (Resilience4J) | Ex 1–5 | Circuit breaker, threshold, wait duration, fallback, `CLOSED`/`OPEN`/`HALF_OPEN` | `Backend/Day-11-Resilience4J/` | **IMPLEMENTED** | `CourseClientService` + Resilience4J config & state docs |
| **12** | Event-Driven Microservices (Kafka) | Ex 1–7 | `student-events` topic, Producer, Consumer, Student → Marks integration | `Backend/Day-12-Apache-Kafka/` | **BLOCKED** | `docker-compose.yml` & event schema created; Docker/Kafka not installed |
| **13** | GenAI & Backend Evaluation | Ex 1–5 | GenAI lab report + integrated backend mini-project | `Backend/Day-13-GenAI-Backend-Evaluation/` | **IMPLEMENTED** | `GENAI-LAB-REPORT.md` completed with real verified Day 01 cases |

---

## Phase 2: React JS Hands-On Lab Exercises (Days 14–22)

| Day | Topic | Exercise # | Requirement | Folder | Status |
| --- | --- | --- | --- | --- | --- |
| **14** | React Intro & Setup | Ex 1–4 | Vite + React app, structure explanation, `Welcome` component | `Frontend/Day-14-React-Setup/` | **IMPLEMENTED** |
| **15** | Components & JSX | Ex 1–4 | `Header`, `Footer`, `StudentList`, `StudentDetails`, `StudentCard` (5 records) | `Frontend/Day-15-React-Components/` | **IMPLEMENTED** |
| **16** | Props & State | Ex 1–4 | `StudentCard` props, Counter, Marks calculator (Total/Avg/Pass-Fail), Search | `Frontend/Day-16-React-Props-State/` | **IMPLEMENTED** |
| **17** | Events, Refs & Lifecycle | Ex 1–4 | `onClick`/`onChange`/`onSubmit`, `useRef`, class lifecycle & `useEffect` | `Frontend/Day-17-React-Events-Refs-Lifecycle/` | **IMPLEMENTED** |
| **18** | Composable Components & Forms | Ex 1–5 | Reusable form, controlled + uncontrolled, validation, submitted display | `Frontend/Day-18-React-Forms/` | **IMPLEMENTED** |
| **19** | HOC & Render Props | Ex 1–4 | `withLogger` HOC wrapping `StudentList` & `CourseList`, render props, comparison | `Frontend/Day-19-React-HOC-Render-Props/` | **IMPLEMENTED** |
| **20** | Context API & React Router | Ex 1–5 | Home/Student/Courses/About, Router, Auth Context, Protected routes | `Frontend/Day-20-React-Context-Router/` | **IMPLEMENTED** |
| **21** | Routing Transitions & Node.js | Ex 1–6 | Nested & dynamic routes, Node `http` server, modules/buffers/streams/fs, JSON API | `Frontend/Day-21-React-Routing-NodeJS/` | **VERIFIED** |
| **22** | React Evaluation & Integration | Ex 1–4 | Full React CRUD dashboard connected to Spring Boot REST API | `Frontend/Day-22-React-Backend-Integration/` | **IMPLEMENTED** |

---

## Phase 3: TypeScript & Angular Hands-On Lab Exercises (Days 24–33)

| Day | Topic | Exercise # | Requirement | Folder | Status |
| --- | --- | --- | --- | --- | --- |
| **24** | TypeScript Fundamentals | Ex 1–6 | Variables, types, arrays, functions, loops, conditions, `Student` class, inheritance, interfaces | `Frontend/Day-24-TypeScript/` | **IMPLEMENTED** |
| **25** | Angular Overview & CLI | Ex 1–4 | Angular app, structure docs, `Header`, `Footer`, `Home`, `Student` | `Frontend/Day-25-Angular-CLI/` | **IMPLEMENTED** |
| **26** | Components & Data Binding | Ex 1–6 | Interpolation, property, event, `ngModel`, Student Profile | `Frontend/Day-26-Angular-Data-Binding/` | **IMPLEMENTED** |
| **27** | Directives & Pipes | Ex 1–5 | `@if`/`@for`/`@switch`, `*ngIf`/`*ngFor`/`*ngSwitch`, `ngClass`/`ngStyle`, 5 pipes, filter | `Frontend/Day-27-Angular-Directives-Pipes/` | **IMPLEMENTED** |
| **28** | Nested Components & Communication | Ex 1–5 | `ParentComponent`, `ChildComponent`, `@Input`, `@Output`/`EventEmitter`, `StudentCard` | `Frontend/Day-28-Angular-Component-Communication/` | **IMPLEMENTED** |
| **29** | Angular Lifecycle Methods | Ex 1–5 | All 8 hooks, `ngOnInit` load, `ngOnChanges` track, `ngOnDestroy` cleanup, logs | `Frontend/Day-29-Angular-Lifecycle/` | **IMPLEMENTED** |
| **30** | Services & Dependency Injection | Ex 1–5 | `StudentService` CRUD methods injected into `StudentComponent` | `Frontend/Day-30-Angular-Services-DI/` | **IMPLEMENTED** |
| **31** | Routing & REST API Integration | Ex 1–6 | `/home`, `/students`, `/students/:id`, `/add-student`, `HttpClient`, loading/error | `Frontend/Day-31-Angular-Routing-REST/` | **IMPLEMENTED** |
| **32** | Angular Forms | Ex 1–5 | Template-driven & Reactive forms, validations, Spring Boot submit | `Frontend/Day-32-Angular-Forms/` | **IMPLEMENTED** |
| **33** | Angular Material & Evaluation | Ex 1–5 | `MatToolbar`, `MatSidenav`, `MatTable`, `MatPaginator`, `MatSort`, `MatDialog`, CRUD dashboard | `Frontend/Day-33-Angular-Material/` | **IMPLEMENTED** |

---

## Phase 4: Final Capstone Project — Campus360

| Stage | Scope | Folder | Status |
| --- | --- | --- | --- |
| Stage 1 | Setup & Architecture | `Capstone-Project/documentation/` | **IMPLEMENTED** |
| Stage 2 | Backend Microservices (`student`, `course`, `marks`) | `Capstone-Project/` | **NOT STARTED** |
| Stage 3 | Communication & Security (`eureka`, `gateway`, `auth-service` JWT + Admin/Faculty/Student) | `Capstone-Project/` | **NOT STARTED** |
| Stage 4 | React Frontend Dashboard | `Capstone-Project/frontend/` | **NOT STARTED** |
| Stage 5 | Kafka & Resilience4J | `Capstone-Project/` | **BLOCKED** (Docker/Kafka not installed) |
| Stage 6 | Testing, Debugging & GenAI | `Capstone-Project/` | **NOT STARTED** |
| Stage 7 | Final Demonstration Docs | `Capstone-Project/documentation/` | **NOT STARTED** |
