# 🏛️ Level 1 – High-Level Architecture

This section of the documenta
tion provides the **Level 1 (Context View)** of the Library Management System.  
The goal is to describe the system at a **black-box level**, focusing on external actors, their interactions, and the main functional components.

---

## 📌 Purpose
- Show how the system interacts with its external users (actors).
- Define the main **responsibilities** of the system without exposing internal structure.
- Provide a **shared understanding** for stakeholders, developers, and decision-makers.

---

## 👤 Actors
At this level, we identify three main actors:

- **📚 Librarian** – Responsible for managing the library’s resources (books, authors, genres, readers, lendings).
- **👤 Reader** – A registered user who can search, borrow, and return books, as well as manage their personal profile.
- **🌍 Anonymous User** – A non-registered visitor who can search books and register as a reader.

---

## 🔑 Use Case Diagrams

### Librarian

![UseCaseDiagram.png](ScenariousView%2FLibrarian%2FUseCaseDiagram.png)
---

### Reader

![UseCaseDiagram.png](ScenariousView%2FReader%2FUseCaseDiagram.png)
---

### Anonymous User

![UseCaseDiagram.png](ScenariousView%2FAnonymous%2FUseCaseDiagram.png)
---

## 🧩 Logical View (High-Level Components)
This view shows the **main system blocks** as black-boxes.

![LogicalView.jpg](LogicalView%2FLogicalView.jpg)
