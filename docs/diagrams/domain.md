# Domain model
```mermaid
classDiagram
 class User {
   <<entity>>
   long id
   String name
   Password password
 }
 class Board {
   <<entity>>
   long id
   long ownerId
   String name
   +named(long id, long ownerId, String name) Board
 }
 class Task {
   <<entity>>
   long id
   long boardId
   Details details
   boolean done
   +edit(Details next) Task
   +change(boolean target) Task
   +overdue(LocalDate today) boolean
 }
 class Details {
   <<value object>>
   String title
   Priority priority
   LocalDate due
   +parse(String title, String priority, String due, LocalDate today) Details
 }
 class Password {
   <<value object>>
   String salt
   String digest
   +hash(String raw) Password
   +matches(String raw) boolean
 }
 class Priority {
   <<enumeration>>
   LOW
   MEDIUM
   HIGH
 }
 User "1" *-- "1" Password
 User "1" -- "0..*" Board : owns
 Board "1" *-- "0..*" Task : contains
 Task "1" *-- "1" Details
 Details --> "1" Priority
```

هر کار از طریق فهرستش دقیقاً یک مالک دارد. مهلت می‌تواند تهی باشد. شمار کارهای باز از وضعیت کارها محاسبه می‌شود.
