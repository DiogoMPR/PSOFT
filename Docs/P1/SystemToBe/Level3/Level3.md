# 🏗️ Level 3 – Detailed Design

This level focuses on the **technical details** and the **deeper design** of the components defined in Level 2.  
It provides insights into internal structures, dependencies, and how the logical design is realized in code.

---

## 🔹 Logical View
Shows the **internal organization** of the classes and components at a deeper level.

![LogicalView.jpg](LogicalView%2FLogicalView.jpg)
---

## 🔹 Implementation View
Details the **code-level structure**, including libraries, frameworks, and internal modules.
![ImplementationView.jpg](ImplementationView%2FImplementationView.jpg)
---

## 🔹 Logical × Implementation Mapping
Displays the **mapping between the logical breakdown and the actual implementation**.

![ImplementationXLogicalView.jpg](ImplementationXLogicalView%2FImplementationXLogicalView.jpg)
--

## 🔹 Component Relationship

The following table describes the **dependencies and interactions** between the backend modules, based on the diagrams above.

| Module                                                 | Depends On                                                  | Purpose of Dependency                                                                |
|--------------------------------------------------------|-------------------------------------------------------------|--------------------------------------------------------------------------------------|
| **UserManagement**                                     | Shared                                                      | Authentication and authorization required to manage system users.                    |
| **LendingManagement**                                  | UserManagement, ReaderManagement,                           | Executes loan processes that rely on users, readers, and books.                      |
| **ReaderManagement**                                   | UserManagement, LendingManagement, Shared                   | Uses shared entities and utilities for consistency across modules.                   |
| **BookManagement**                                     | UserManagement, ReaderManagement, LendingManagement, Shared | Manages book relations with genres and authors while using shared domain structures. |
| **AuthorManagement**                                   | BookManagement, Shared                                      | Provides author data consumed by book domain logic.                                  |
| **GenreManagement**                                    |                                                             | Reuses shared components for genre definitions.                                      |
| **Auth**                                               | UserManagement                                              | Uses shared security models and helpers.                                             |
