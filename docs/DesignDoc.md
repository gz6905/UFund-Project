---
geometry: margin=1in
---
# PROJECT Design Documentation

> _The following template provides the headings for your Design
> Documentation.  As you edit each section make sure you remove these
> commentary 'blockquotes'; the lines that start with a > character
> and appear in the generated PDF in italics but do so only **after** all team members agree that the requirements for that section and current Sprint have been met. **Do not** delete future Sprint expectations._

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
>  _**[Sprint 2 & 4]** Provide a very brief statement about the project and the most
> important user group and user goals._

[Sprint 2] This project is a single page application meant to simulate
a crowdfunding website for a charity cause of our choice. The website 
will allow "helpers" to log in and purchase needs, and allow managers 
to manage the needs in the system (add new ones, delete old ones, change 
attributes)

### Glossary and Acronyms
> _**[Sprint 2 & 4]** Provide a table of terms and acronyms._

| Term | Definition |
|------|------------|
| SPA | Single Page |
| API | Application Programming Interface |
| HTML | HyperText Markup Language |
| HTTP | HyperText Transfer Protocol |


## Requirements

This section describes the features of the application.

> _In this section you do not need to be exhaustive and list every
> story.  Focus on top-level features from the Vision document and
> maybe Epics and critical Stories._

### Definition of MVP
> _**[Sprint 2 & 4]** Provide a simple description of the Minimum Viable Product._

[Sprint 2] Our MVP contains a single page application that presents the user with
a login screen. If they log in as a helper, they can see and search a list
of needs, along with adding/removing needs from their basket (which will 
save if the user logs out and then back in). Furthermore, they can checkout
needs. If the user chooses to log in as a manager, they can edit the attributes
of any needs, along with adding new needs or deleting old ones. 

### MVP Features
>  _**[Sprint 4]** Provide a list of top-level Epics and/or Stories of the MVP._

### Enhancements
> _**[Sprint 4]** Describe what enhancements you have implemented for the project._


## Application Domain

This section describes the application domain.

![Domain Model](5E%20Domain%20Model.png)

> _**[Sprint 2 & 4]** Provide a high-level overview of the domain for this application. You
> can discuss the more important domain entities and their relationship
> to each other._

[Sprint 2] The most important aspects of this project are the needs, as they are
the object which will be "purchased". Along with them is the cupboard, which will
store a list of all the needs on the system. This is the basis of the system. From
there, users can store needs in their funding basket as well, which will be saved
to a file, so it will persist if they log out. The user types are also quite important.
If a manager logs in, they can manage and edit the cupboard. The helper can only
see and search a list of needs, but cannot actually edit them.

## Architecture and Design

This section describes the application architecture.

### Summary

The following Tiers/Layers model shows a high-level view of the webapp's architecture. 
**NOTE**: detailed diagrams are required in later sections of this document.
> _**[Sprint 1]** (Augment this diagram with your **own** rendition and representations of sample system classes, placing them into the appropriate M/V/VM (orange rectangle) tier section. Focus on what is currently required to support **Sprint 1 - Demo requirements**. Make sure to describe your design choices in the corresponding _**Tier Section**_ and also in the _**OO Design Principles**_ section below.)_

![The Tiers & Layers of the Architecture](architecture-tiers-and-layers.png)

The web application, is built using the Model–View–ViewModel (MVVM) architecture pattern. 

The Model stores the application data objects including any functionality to provide persistance. 

The View is the client-side SPA built with Angular utilizing HTML, CSS and TypeScript. The ViewModel provides RESTful APIs to the client (View) as well as any logic required to manipulate the data objects from the Model.

Both the ViewModel and Model are built using Java and Spring Framework. Details of the components within these tiers are supplied below.


### Overview of User Interface

This section describes the web interface flow; this is how the user views and interacts with the web application.

> _Provide a summary of the application's user interface.  Describe, from the user's perspective, the flow of the pages/navigation in the web application.
>  (Add low-fidelity mockups prior to initiating your **[Sprint 2]**  work so you have a good idea of the user interactions.) Eventually replace with representative screen shots of your high-fidelity results as these become available and finally include future recommendations improvement recommendations for your **[Sprint 4]** )_


### View Tier
> _**[Sprint 4]** Provide a summary of the View Tier UI of your architecture.
> Describe the types of components in the tier and describe their
> responsibilities.  This should be a narrative description, i.e. it has
> a flow or "story line" that the reader can follow._

> _**[Sprint 4]** You must  provide at least **2 sequence diagrams** as is relevant to a particular aspects 
> of the design that you are describing.  (**For example**, in a shopping experience application you might create a 
> sequence diagram of a customer searching for an item and adding to their cart.)
> As these can span multiple tiers, be sure to include an relevant HTTP requests from the client-side to the server-side 
> to help illustrate the end-to-end flow._

> _**[Sprint 4]** To adequately show your system, you will need to present the **class diagrams** where relevant in your design. Some additional tips:_
 >* _Class diagrams only apply to the **ViewModel** and **Model** Tier_
>* _A single class diagram of the entire system will not be effective. You may start with one, but will be need to break it down into smaller sections to account for requirements of each of the Tier static models below._
 >* _Correct labeling of relationships with proper notation for the relationship type, multiplicities, and navigation information will be important._
 >* _Include other details such as attributes and method signatures that you think are needed to support the level of detail in your discussion._

### ViewModel Tier
For Sprint 1, the ViewModel tier is supported by the CupboardController.java class. The CupboardController serves as the entry point for the client to interact with the application's data. Its primary purpose is to expose RESTful APIs that allow the front-end to retrieve, manipulate, and update data related to cupboards. The controller handles incoming HTTP requests, performs any necessary logic or transformations on the data, and then sends the appropriate responses back to the client

> _**[Sprint 4]** Provide a summary of this tier of your architecture. This
> section will follow the same instructions that are given for the View
> Tier above._

> _At appropriate places as part of this narrative provide **one** or more updated and **properly labeled**
> static models (UML class diagrams) with some details such as associations (connections) between classes, and critical attributes and methods. (**Be sure** to revisit the Static **UML Review Sheet** to ensure your class diagrams are using correct format and syntax.)_
> 
![Replace with your ViewModel Tier class diagram 1, etc.](model-placeholder.png)

### Model Tier
The Model layer includes Need.java, Cupboard.java, and User.java, which define the core data structures for the system. Need.java represents an individual need, containing attributes such as an ID, name, type, quantity, and cost. It serves as the foundation for tracking and managing specific needs within the system. Cupboard.java models a collection of needs, acting as a storage unit or inventory system that organizes multiple Need objects. It includes methods for adding, removing, and retrieving needs, ensuring efficient management of stored items. User.java represents a user in the system, with attributes like username, password, role (e.g., admin or helper), and a basket of needs. It provides functionality for managing user-specific data, such as adding or removing needs from their basket. Together, these classes form the backbone of the system’s data management, enabling clear organization and interaction between needs, cupboards, and users.

> _**[Sprint 2, 3 & 4]** Provide a summary of this tier of your architecture. This
> section will follow the same instructions that are given for the View
> Tier above._

> _At appropriate places as part of this narrative provide **one** or more updated and **properly labeled**
> static models (UML class diagrams) with some details such as associations (connections) between classes, and critical attributes and methods. (**Be sure** to revisit the Static **UML Review Sheet** to ensure your class diagrams are using correct format and syntax.)_
> 
![Replace with your Model Tier class diagram 1, etc.](model-placeholder.png)

## OO Design Principles

The Single Responsibility Principle ensures that each class has a distinct and focused purpose. In our design, Need and Cupboard define the core data structures, NeedDAO and NeedFileDAO handle persistence, and CupboardController manages application logic. This separation allows for easier maintenance and modification, as changes to one aspect of the system do not affect unrelated functionality. This is also clearly demonstrated in the UI tier through classes like Basket and Cupboard, which focus exclusively on user interaction and display. The Basket class handles only the presentation of the user's basket contents and capturing input commands, while the Cupboard class manages solely the rendering of the cupboard's current state.

The design follows Low Coupling by minimizing direct dependencies between classes. The use of NeedDAO as an interface ensures that changes to the underlying data storage mechanism have minimal impact on the rest of the system. This improves modularity and allows components to be developed and tested independently.

Our implementation adheres to Dependency Inversion by having higher-level modules depend on abstractions rather than concrete implementations. NeedDAO defines the contract for data persistence, allowing NeedFileDAO to be injected as a dependency. This makes the system more flexible and enables easy substitution of different persistence mechanisms in the future.

The Open/Closed Principle is reflected in my code through the NeedDAO interface. By defining a contract for persistence operations like createNeed, getNeed, and deleteNeed, I can extend the system by adding new implementations (e.g., NeedDatabaseDAO) without modifying existing classes like CupboardController or NeedFileDAO. For example, if I want to switch from file-based storage to a database, I can create a new NeedDatabaseDAO that implements NeedDAO.



> _**[Sprint 2, 3 & 4]** Will eventually address upto **4 key OO Principles** in your final design. Follow guidance in augmenting those completed in previous Sprints as indicated to you by instructor. Be sure to include any diagrams (or clearly refer to ones elsewhere in your Tier sections above) to support your claims._

> _**[Sprint 3 & 4]** OO Design Principles should span across **all tiers.**_

## Static Code Analysis/Future Design Improvements
src/.../ufundapi/CupboardModelTests.java
“Add at least one assertion to this test case.”

In line 86 of CupboardModelTests.java, the testPrintNeeds() function doesn’t properly test the printNeeds() because it doesn’t have an assertion to compare the output to what it should be. The function being tested is being called but not checked if it matches an expected output.

![First Static Code Analysis](Static%20Code%201.png)

This isn’t too much of an issue as stated by the comment, but it was labeled as our only issue of “Blocker” severity, but we can easily implement this in the future to take care of the issue. We could also redirect the System.out (to a PrintStream or something) so the assertion can compare the output strings properly.



src/main/java/com/ufund/api/ufundapi/controller/UserController.java
“Change this condition so that it does not always evaluate to "true””

In line 86 of UserController.java, there is a fatal typo. Rather than checking if the basket is equivalent to true, we unintentionally set the basket to true (due to using “=” instead of “==”)
![Second Static Code Analysis](Static%20Code%202.png)
This issue is quite drastic, as if an element does not exist, rather than returning HttpStatus.NOT_FOUND, it searches the system for a basket that does not exist, which will cause errors. To fix this, we would simply correct the typo. 


“Unexpected empty source”
src/test/java/com/ufund/api/ufundapi/CupboardModelTests.java

![Third Static Code Analysis](Static%20Code%203.png)
Caused by an empty file. One of many. This is happening because we haven’t done any styling yet, so it will naturally be fixed as we continue to develop the project.


## Testing
> _This section will provide information about the testing performed
> and the results of the testing._

### Acceptance Testing
> _**[Sprint 2 & 4]** Report on the number of user stories that have passed all their
> acceptance criteria tests, the number that have some acceptance
> criteria tests failing, and the number of user stories that
> have not had any testing yet. Highlight the issues found during
> acceptance testing and if there are any concerns._

[Sprint 2] To date, we have had 12 user stories pass all acceptance criteria test.

### Unit Testing and Code Coverage
> _**[Sprint 4]** Discuss your unit testing strategy. Report on the code coverage
> achieved from unit testing of the code base. Discuss the team's
> coverage targets, why you selected those values, and how well your
> code coverage met your targets._

>_**[Sprint 2, 3 & 4]** **Include images of your code coverage report.** If there are any anomalies, discuss
> those._

![Code Coverage for Sprint 2](CodeCoverage-S2.png)
![Code Coverage for Sprint 3](CodeCoverage-S3.png)

## Ongoing Rationale
>_**[Sprint 1, 2, 3 & 4]** Throughout the project, provide a time stamp **(yyyy/mm/dd): Sprint # and description** of any _**mayor**_ team decisions or design milestones/changes and corresponding justification._
