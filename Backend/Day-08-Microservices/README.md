# Day 08 — Convert Monolith into Microservices

## Services & Ports
| Service | Port | Schema | Base URL |
| --- | --- | --- | --- |
| `student-service` | `8081` | `student_db` | `http://localhost:8081/students` |
| `course-service` | `8082` | `course_db` | `http://localhost:8082/courses` |
| `marks-service` | `8083` | `marks_db` | `http://localhost:8083/marks` |

Each microservice is independently deployable with its own configuration, controller, service, repository, and schema.
