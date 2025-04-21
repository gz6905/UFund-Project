---
geometry: margin=1in
---
# PROJECT Design Documentation

## Team Information
* Team name: TEAMNAME
* Team members
  * Jackson Fuller
  * Logan Costa
  * Nick Yang
  * George Zhang


## Executive Summary
The UFUND project is a website that allows people to donate items to specific causes. The platform is set up with a catalog of needs that users can browse through and choose from. Each need represents something that is required, and users can donate the items directly through the website. The goal is to create a streamlined way for people to donate by providing an easy-to-navigate site with clear, organized lists of what is needed.


### Purpose
**[Sprint 2]** This project is a single page application meant to simulate a crowdfunding website for a charity cause of our choice. The website  will allow "helpers" to log in and purchase needs, and allow managers  to manage the needs in the system (add new ones, delete old ones, change attributes)

**[Sprint 4]** This project is a simple webapp with multiple connected pages for a crowdfunding application that connects helpers with charitable needs. In addition to logging in and funding needs, helpers can now sign up for an account through the application. U-fund Managers continue to manage the cupboard of needs and can organize needs into bundles.


### Glossary and Acronyms
| Term | Definition |
|------|------------|
| SPA | Single Page |
| API | Application Programming Interface |
| HTML | HyperText Markup Language |
| HTTP | HyperText Transfer Protocol |


## Requirements

This section describes the features of the application.

### Definition of MVP
**[Sprint 2]** Our MVP contains a single page application that presents the user with a login screen. If they log in as a helper, they can see and search a list of needs, along with adding/removing needs from their basket (which will  save if the user logs out and then back in). Furthermore, they can checkout needs. If the user chooses to log in as a manager, they can edit the attributes, find any needs, along with adding new needs or deleting old ones. 

**[Sprint 4]** The Minimum Viable Product (MVP) is a web-based application that allows helpers to sign up, log in, view and search needs, organize them into bundles, and fund them through a funding basket. U-fund Managers can log in with a reserved admin account to manage the cupboard of needs by adding, editing, or removing them. All data persists through file storage, ensuring changes are saved between sessions.


### MVP Features
**Sprint 4**
- Update a need
- Delete a single need
- Get a single need
- Get entire cupboard
- Create a new need
- Search for needs

**Sprint 2**
- Login
- Logout
- Funding basket
- Data persistence
- Checkout funding basket
- See a list of needs

**Sprint 3**
- CSS/HTML on login page
- Live update frontend
- Enhancement: Bundles
- Enhancement: Sign up
- CSS/HTML on helper page
- CSS/HTML on admin page

### Enhancements
**User Signup** – We added a signup feature that allows new users to create Helper accounts directly from the front-end. This improvement streamlines onboarding and makes the application more accessible by eliminating the need to manually create accounts in the backend or data files.

**Bundles** – We introduced the ability for Admins to create and manage Bundles, which are collections of Needs they wish to fund. This enhancement simulates a shopping cart-like experience, enabling Helpers to add, review, and commit to funding multiple needs. Bundles are persisted to a file, allowing users to return to their selections even after logging out.


## Application Domain

This section describes the application domain.

![Domain Model](5E%20Domain%20Model.png)

**[Sprint 2]** The most important aspects of this project are the needs, as they are the object which will be "purchased". Along with them is the cupboard, which will store a list of all the needs on the system. This is the basis of the system. From there, users can store needs in their funding basket as well, which will be saved to a file, so it will persist if they log out. The user types are also quite important. If a manager logs in, they can manage and edit the cupboard. The helper can only see and search a list of needs, but cannot actually edit them.

**[Sprint 4]** High-Level Domain Overview
At this stage in the project, the system has evolved into a complete workflow between Helpers and Admins, centered around fulfilling Needs.
- Needs remain the core object of the system. They represent items or resources that nonprofits require, with properties such as name, cost, quantity, and category.
- The Cupboard stores all the active needs in the system. Admins can add, edit, or delete needs from the cupboard, while Helpers can view and browse through them.
- Bundles allow Helpers to group one or more needs they wish to fund. This feature simulates a “shopping cart” and persists between sessions via file storage. Once a Admins creates a bundle, it’s tracked and contributes toward fulfilling needs in the cupboard.
- Users are divided into two main roles: Admin, who manage the cupboard and oversee all needs, and Helpers, who can view and contribute toward needs via bundles. User authentication determines which role-specific actions are allowed.

## Architecture and Design

This section describes the application architecture.

### Summary

The following Tiers/Layers model shows a high-level view of the webapp's architecture. 

![The Tiers & Layers of the Architecture](architecture-tiers-and-layers.png)

The web application, is built using the Model–View–ViewModel (MVVM) architecture pattern. 

The Model stores the application data objects including any functionality to provide persistance. 

The View is the client-side SPA built with Angular utilizing HTML, CSS and TypeScript. The ViewModel provides RESTful APIs to the client (View) as well as any logic required to manipulate the data objects from the Model.

Both the ViewModel and Model are built using Java and Spring Framework. Details of the components within these tiers are supplied below.


### Overview of User Interface
This section describes the web interface flow; this is how the user views and interacts with the web application.

Our UFUND web application has a clean, role-based interface that guides users through a straightforward navigation flow. Upon visiting the site, users are presented with a login page where they enter their username. Depending on the account type, they are redirected to either the Helper Home Page or the Admin Dashboard. Helpers can browse and filter available needs, view details, and contribute by adding needs/bundles, deleting needs, and checking out their needs. Admins have access to tools for managing needs, managing bundles, and overseeing the system. The design emphasizes ease of use, with consistent styling, simple forms, and clear buttons that instantly respond any user click and provides a smooth experience.

![UML Class Diagram](UML_Class_Diagram.png)

### View Tier
The View Tier in the Ufund application represents the user interface (UI) and is the primary point of interaction for users. It is designed to support two primary roles: Ufund Managers (Admins) and Helpers, each with distinct functionalities that are reflected in the UI.

The LoginPage handles user authentication, where users (helpers or Ufund Managers) can log in using their credentials. The system ensures that Ufund Managers always log in using the reserved username "admin," while other usernames are designated for helpers. Once logged in, users are redirected to their respective homepages: customer page for helpers and admin page for Ufund Managers.

On the helper side, the page allows them to view a list of available needs in the cupboard, with the ability to search and filter the needs. The Needs List displays individual needs, which helpers can add or remove from their Funding Basket. Once the helper is ready, they can proceed to the Checkout process, committing all selected needs from their basket to the cupboard, updating the system’s data. The checkout process triggers a backend request to update the cupboard and mark needs as fulfilled.

For Ufund Managers, the Admin page provides a comprehensive interface to add, edit, or remove needs from the cupboard, but they cannot interact with the funding basket or perform checkout actions.

Enhancements to the system include a Signup which is implemented in the same page as the login (allowing helpers to register, with username uniqueness checks) and a Bundle that is in the admin page that the admin can edit/add/delete (which enables helpers to add predefined groups of needs to their basket in a single action). 

The interaction flow within the View Tier spans multiple pages and requires backend communication to persist state. HTTP requests are made by the client-side to interact with the server, ensuring data such as cupboard needs and basket contents are updated accordingly.

### **Sequence Diagram for Adding Need to Basket**
![Sequence Diagram 1 (add to basket)](SequenceDiagram1.png)

### **Sequence Diagram for Adding Need to Bundle**
![Sequence Diagram 2 (add to bundle)](SequenceDiagram2.png)


### ViewModel Tier
For Sprint 1, the ViewModel tier is supported by the CupboardController.java class. The CupboardController serves as the entry point for the client to interact with the application's data. Its primary purpose is to expose RESTful APIs that allow the front-end to retrieve, manipulate, and update data related to cupboards. The controller handles incoming HTTP requests, performs any necessary logic or transformations on the data, and then sends the appropriate responses back to the 

The UserController manages RESTful APIs that handle user-related actions, such as authentication, registration, and retrieving user information. It acts as the main interface for front-end clients to interact with user data, ensuring requests are processed and responses are correctly returned.

The BundleController.java class provides RESTful APIs for interacting with bundles, which represent grouped or packaged items (basically just several needs). It facilitates the creation, retrieval, and management of bundles, ensuring that relevant logic is executed and consistent data is returned to the front-end.


### Model Tier
The Model layer includes Need.java, Cupboard.java, and User.java, which define the core data structures for the system. Need.java represents an individual need, containing attributes such as an ID, name, type, quantity, and cost. It serves as the foundation for tracking and managing specific needs within the system. Cupboard.java models a collection of needs, acting as a storage unit or inventory system that organizes multiple Need objects. It includes methods for adding, removing, and retrieving needs, ensuring efficient management of stored items. User.java represents a user in the system, with attributes like username, password, role (e.g., admin or helper), and a basket of needs. It provides functionality for managing user-specific data, such as adding or removing needs from their basket. Bundle.java represents a bundle of needs in the system, which allows users to add multiple needs to their basket in a click of a button. Together, these classes form the backbone of the system’s data management, enabling clear organization and interaction between needs, cupboards, users, and bundles.


## OO Design Principles
The Single Responsibility Principle ensures that each class has a distinct and focused purpose. In our design, Need and Cupboard define the core data structures, NeedDAO and NeedFileDAO handle persistence, and CupboardController manages application logic. This separation allows for easier maintenance and modification, as changes to one aspect of the system do not affect unrelated functionality. This is also clearly demonstrated in the UI tier through classes like Basket and Cupboard, which focus exclusively on user interaction and display. The Basket class handles only the presentation of the user's basket contents and capturing input commands, while the Cupboard class manages solely the rendering of the cupboard's current state.

The design follows Low Coupling by minimizing direct dependencies between classes. The use of NeedDAO as an interface ensures that changes to the underlying data storage mechanism have minimal impact on the rest of the system. This improves modularity and allows components to be developed and tested independently.

Our implementation adheres to Dependency Inversion by having higher-level modules depend on abstractions rather than concrete implementations. NeedDAO defines the contract for data persistence, allowing NeedFileDAO to be injected as a dependency. This makes the system more flexible and enables easy substitution of different persistence mechanisms in the future.

The Open/Closed Principle is reflected in my code through the NeedDAO interface. By defining a contract for persistence operations like createNeed, getNeed, and deleteNeed, I can extend the system by adding new implementations (e.g., NeedDatabaseDAO) without modifying existing classes like CupboardController or NeedFileDAO. For example, if I want to switch from file-based storage to a database, I can create a new NeedDatabaseDAO that implements NeedDAO.

## Static Code Analysis/Future Design Improvements
**src/.../ufundapi/CupboardModelTests.java**
**Add at least one assertion to this test case.**

In line 86 of CupboardModelTests.java, the testPrintNeeds() function doesn’t properly test the printNeeds() because it doesn’t have an assertion to compare the output to what it should be. The function being tested is being called but not checked if it matches an expected output.

![First Static Code Analysis](Static%20Code%201.png)

This isn’t too much of an issue as stated by the comment, but it was labeled as our only issue of “Blocker” severity, but we can easily implement this in the future to take care of the issue. We could also redirect the System.out (to a PrintStream or something) so the assertion can compare the output strings properly.


**src/main/java/com/ufund/api/ufundapi/controller/UserController.java**
**“Change this condition so that it does not always evaluate to "true”**

In line 86 of UserController.java, there is a fatal typo. Rather than checking if the basket is equivalent to true, we unintentionally set the basket to true (due to using “=” instead of “==”)
![Second Static Code Analysis](Static%20Code%202.png)
This issue is quite drastic, as if an element does not exist, rather than returning HttpStatus.NOT_FOUND, it searches the system for a basket that does not exist, which will cause errors. To fix this, we would simply correct the typo. 


**Unexpected empty source**
**src/test/java/com/ufund/api/ufundapi/CupboardModelTests.java**

![Third Static Code Analysis](Static%20Code%203.png)
Caused by an empty file. One of many. This is happening because we haven’t done any styling yet, so it will naturally be fixed as we continue to develop the project.

## Testing

### Acceptance Testing
**[Sprint 2]** To date, we have had 14 user stories pass all acceptance criteria test.
**[Sprint 4]** From Sprint 1 to Sprint 4, 21 user stories have passed all acceptance criteria. The presentation user story for Sprint 4 is in progress.


### Unit Testing and Code Coverage
Our unit testing strategy focused on testing core backend functionality, particularly around need management, user authentication, and bundle operations. We prioritized testing the controller and model logic to ensure that critical features like adding/removing needs, logging in, and managing funding baskets work reliably.

Our target was to achieve at least 90% code coverage, with extra attention given to classes that performed more important tasks beyond simple data holding such as controllers and data processing methods. We chose this target because it provided a good balance between ensuring confidence in our codebase and allowing flexibility with our time and resources. We met our target in most critical classes, but some utility or straightforward data classes were excluded from deep testing due to their simplicity. Overall, our tests caught several edge cases during development and helped reduce regressions when features were updated.

![Code Coverage for Sprint 2](CodeCoverage-S2.png)
![Code Coverage for Sprint 3](CodeCoverage-S3.png)

## Ongoing Rationale
**[2/6/25]** - decided on project theme of African Humanitarian Development
**[2/10/25]** - CURL commands implemented
**[3/17/25]** - frontend implemented for Sprint 2 demo requirements
**[4/2/25]** - landing page fully implemented (login/signup authentication)
**[4/8/25]** - complete project complete without bugs