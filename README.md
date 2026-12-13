# US–China Display Supply Network

INFO5100 Application Engineering and Development, Final Project (Fall 2026), Northeastern University.
Built by **Jiahao (Jack) Zeng** (NUID: 003155514) as an individual project. The original Group 02 changed to one member, and the TA approved the individual scope.

A Java Swing desktop application. A US robot brand owner and a Chinese LCD manufacturer work together on one platform. Price quotes, warehouse shipments and cross-border purchase orders, from order to production, shipping and receiving, are tracked in one shared ecosystem instead of emails and spreadsheets.

>※ All company names, people, product models and prices in this project are fictional.

---

## 1. Problem Statement

**Background: where the idea came from**

This project comes from my own work experience. My company trades electronic products between China and Japan. In this business, and especially in Japan, most communication happens by email. Price negotiations and shipment updates are exchanged as emails and Excel files. It often takes one to two months from the first quote to a confirmed order. When several versions of the same spreadsheet are sent back and forth, they easily get out of sync. Then the two sides work with different information, which causes delays and misunderstandings.

I believe a shared digital platform would make this much more efficient. Quotes, price checks and shipment status would live in one place that both sides can see. We plan to enter the US market in the near future, so I designed this ecosystem for that scenario: a US brand owner and a Chinese manufacturer working on one platform. This final project is my first step toward building it.

A US company sells AI patrol robots that need custom LCD displays. A factory in China can produce these displays, but it has no US customers or sales channels. The US company has the customers and handles import customs, but it has no factory.

Today they coordinate by email and Excel. Order status gets out of sync, and nobody sees the whole picture.

This platform puts both enterprises into one **network**. Every request has a clear owner and a status that both sides can see in real time.

**Why both enterprises are necessary**

| Enterprise | Brings | Missing without the other |
|---|---|---|
| Orion Robotics Imports Inc.<br> (US importer / brand owner) | Robot customers, US sales channel, import customs, local warehouse | No factory, so it cannot make custom displays |
| Craftman Display Manufacturing Co., Ltd. (China manufacturer) | LCD production line, custom engineering (size, brightness, touch) | No US customers or limited sales channel  |

---

## 2. Ecosystem Structure

```
EcoSystem
└── Network: US-China Display Supply Network
    ├── Enterprise: Orion Robotics Imports Inc. (Importer, United States)
    │   ├── Organization: Sales      → Sales Representative, Sales Manager
    │   └── Organization: Logistics  → Warehouse Staff
    └── Enterprise: Craftman Display Manufacturing Co., Ltd. (Manufacturer, China)
        └── Organization: Production → Production Planner
```

| Level | Count | Items |
|---|---|---|
| Network | 1 | US-China Display Supply Network |
| Enterprise | 2 | Importer (US), Manufacturer (China) |
| Organization | 3 | Sales, Logistics, Production |
| Business role | 4 | Sales Representative, Sales Manager, Warehouse Staff, Production Planner |
| Admin role | 2 | System Admin, Enterprise Admin |

## 3. Work Requests and Status Flow

| Request | From → To | Scope | Status flow |
|---|---|---|---|
| Price Approval | Sales Representative → Sales Manager | Inside one organization | Pending → Approved / Rejected |
| Shipment Request | Sales → Logistics (US warehouse ships to the US customer) | **Cross-organization** | Pending → Picking → Shipped |
| Purchase Order | US importer (Sales Manager) → China manufacturer (Production Planner); received by the US Warehouse Staff | **Cross-enterprise** | Pending → Accepted → In Production → Shipped → Received |

- Status changes are allowed only in this order, and only by the right role. The model checks this in `WorkRequest.changeStatus(...)` and in each request's own methods, such as `approve`, `ship` and `receive`.
- Every change is written to the request's history (date, user, from → to, comment). Each work area can show it with **View History**.
- Purchase orders belong to both enterprises, so they are kept in the **network's** work queue.

---

## 4. Features

- **Role-based login** with strong username and password rules, plus logout. Each role opens its own work area through `Role.createWorkArea(...)` (polymorphism).
- **System Admin CRUD**: enterprises and enterprise admins.
- **Enterprise Admin CRUD**: organizations and employees. An organization only allows the roles that fit it.
- **Work areas** for all 4 business roles:
  - Sales Representative: request price approvals and shipments, and see their own requests.
  - Sales Manager: approve or reject quotes (with a below-factory-price warning), and place purchase orders.
  - Warehouse Staff: pick and ship shipment requests (with a tracking number), and receive purchase orders.
  - Production Planner: accept purchase orders, start production, and ship them.
- **Reports module** (System Admin → Network Reports):
  - Key figures: approved quote value, estimated gross margin, approval rate, purchase order value by status, and shipment completion rate.
  - Requests by status.
  - Sales representative performance.
  - **Refresh** recalculates everything from the live data.
- **Form validation**: email, name, age (18–70), quantity, price and note length, all checked without regular expressions. Error messages are shown in dialogs.
- **Unique IDs** from static counters:

  | Object | Format |
  |---|---|
  | Network | `NET001` |
  | Enterprise | `ENT001` |
  | Organization | `ORG001` |
  | Person | `P0001` |
  | User account | `U0001` |
  | Product | `PRD001` |
  | Request | `REQ0001` |

- **Demo data with Java Faker**: generated people, accounts, customers, addresses and 26 work requests. The random seed is fixed, so every run gets the same data.
- **Configuration tests**: `business.ConfigurationTest` builds the whole system and checks it (56 checks).
- **Null checks and error handling** everywhere. A normal run prints no errors.

### Strong username and password rules

- **Username**:
  - 6–20 characters.
  - Starts with an English letter.
  - Only letters, digits, `.` or `_`.
  - Unique in the whole system and not case-sensitive.
- **Password**:
  - 8–30 characters.
  - At least one uppercase letter, one lowercase letter, one digit and one special character.
  - No spaces.
  - Must not contain the username.
- Passwords are never returned by a getter. `UserAccount` only offers `matchesPassword(...)`.

---

## 5. How to Run

**Requirements**:
- JDK 17 or newer. The project is compiled for Java 17.
- Apache NetBeans (Java with Ant project).

1. Clone this repository.
2. In NetBeans: **File → Open Project →** `DisplaySupplyNetwork`.
3. **Clean and Build**, then **Run**. The main class is `userinterface.MainJFrame`.

Command line, after Clean and Build (keep the `dist/lib` folder next to the jar):

```bash
java -jar DisplaySupplyNetwork/dist/DisplaySupplyNetwork.jar
```

**Configuration tests**: in NetBeans, right-click `business/ConfigurationTest.java` → **Run File**. The last line should be `56 passed, 0 failed`.

### Libraries

Java Faker is used for the demo data (https://github.com/DiUS/java-faker). Ant does not download dependencies, so the jar and its dependencies are in `DisplaySupplyNetwork/lib/`. The project's classpath refers to them with relative paths.

| Jar | Version |
|---|---|
| javafaker | 1.0.2 |
| commons-lang3 | 3.5 |
| snakeyaml (android) | 1.23 |
| generex | 1.0.2 |
| automaton | 1.11-8 |

---

## 6. Demo Accounts

Every demo account uses the password **`Demo@2026`**.

| Username | Role | Enterprise / Organization |
|---|---|---|
| `sysadmin` | System Admin | (whole system) |
| `kathy.carter` | Enterprise Admin | Orion Robotics Imports Inc. |
| `ming.li` | Enterprise Admin | Craftman Display Manufacturing Co., Ltd. |
| `jack.smith` | Sales Representative | Orion / Sales |
| `david.jones` | Sales Manager | Orion / Sales |
| `minh.nguyen` | Warehouse Staff | Orion / Logistics |
| `wei.wang` | Production Planner | Craftman / Production |

These accounts are generated by Faker (the same every run):

| Username | Role |
|---|---|
| `lauren.renner` | Sales Representative |
| `gale.mckenzie` | Sales Representative |
| `ken.morissette` | Sales Representative |
| `una.bauch` | Warehouse Staff |
| `karrie.morissette` | Production Planner |

**Suggested demo path**:
1. `jack.smith` requests a price approval.
2. `david.jones` approves it and places a purchase order.
3. `wei.wang` accepts the order, starts production and ships it.
4. `minh.nguyen` receives the order and ships a customer shipment.
5. `sysadmin` opens **Network Reports** and clicks **Refresh**.

---

## 7. Project Structure

```
DisplaySupplyNetwork/src
├── business
│   ├── EcoSystem, ConfigureASystem, FakerDataGenerator, ConfigurationTest
│   ├── network        Network
│   ├── enterprise     Enterprise (abstract), ImporterEnterprise, ManufacturerEnterprise, EnterpriseDirectory
│   ├── organization   Organization (abstract), Sales/Logistics/ProductionOrganization, OrganizationDirectory
│   ├── role           Role (abstract) + 6 roles
│   ├── person         Person, PersonDirectory
│   ├── useraccount    UserAccount, UserAccountDirectory
│   ├── product        Product
│   ├── workqueue      WorkRequest (abstract), PriceApprovalRequest, ShipmentRequest, PurchaseOrderRequest, WorkQueue
│   ├── report         NetworkReport
│   └── util           Validator
└── userinterface
    ├── MainJFrame (login, logout, CardLayout container)
    └── systemadmin, enterpriseadmin, salesrep, salesmanager, warehouse, production (one package per role)
```

The design follows the Ecosystem model from the course (Module 10). The business logic stays in `business`, and the Swing panels only display data and call the model.

---

## 8. Documents

| File | Content |
|---|---|
| `INFO5100_Final_Proposal_JiahaoZeng.pdf` | Problem, stakeholders, structure, use cases, work requests |
| `INFO5100_Final_Slides_JiahaoZeng.pptx` | Presentation slides |
| `INFO5100_Final_ComponentDiagram_JiahaoZeng.pdf` | High-level component diagram |
| `INFO5100_Final_UMLClassDiagram_JiahaoZeng.pdf` | UML class diagram (attributes, methods, relationships) |

---

## 9. Individual Work, Reuse and AI Use
- **Individual Project:** the group changed to one member, and the TA approved the individual scope. The GitHub commit history shows how the project was built.
- **Reused code**: The login and logout flow, the role-based routing to work areas, the admin CRUD panels, and the structure of `UserAccount` and `WorkRequest` are **adapted from our INFO5100 Midterm Project(https://github.com/JackZeng-coding/Midterm_Project_Group02)**. I reused parts that I wrote together with my teammate Gavin Wen. For this project I extended them with:
  - strong username and password validation
  - two admin levels (System Admin and Enterprise Admin)
  - the Network → Enterprise → Organization hierarchy
- **AI assistance**: I used Claude Code (Anthropic) as a tutor during development:
  - It helped brainstorming and planning the project structure in the initial stage, also explain some Java concepts in Chinese to have a better understanding.
  - At my request it assisted me to tidy up UI layouts(Commit cabecc2). I tested before I committed it.
- **Library**: Java Faker (Apache License 2.0) and its dependencies.
