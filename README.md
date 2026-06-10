# Hero Cycles Pricing Engine

## Overview

Hero Cycles manufactures and sells thousands of bicycle configurations, each a different combination of frames, gear systems, tyres, brakes, seats, and other components.

The pricing of these components changes over time due to fluctuations in manufacturing and procurement costs. Currently, pricing calculations are managed through spreadsheets, resulting in manual effort, pricing inconsistencies, and difficulties in maintaining historical cost data.

This project aims to build a centralized Pricing Engine that allows sales representatives to select bicycle components and instantly receive an accurate price breakdown along with the total cost of the configured bicycle.

---

# Problem Statement

Hero Cycles requires a system that can:

* Manage bicycle components and their associated pricing.
* Support thousands of possible bicycle configurations.
* Handle component price changes over time.
* Calculate the total price of a bicycle configuration instantly.
* Provide a detailed component-wise price breakdown.
* Eliminate dependency on manual Excel-based calculations.

### Example Scenario

A salesperson creates a bicycle configuration using:

| Component Type | Selected Component |
| -------------- | ------------------ |
| Frame          | Aluminium Frame    |
| Gear Set       | Shimano 21-Speed   |
| Tyre           | MTB Tyre           |
| Brake          | Disc Brake         |

The system should automatically:

1. Fetch the latest price of each selected component.
2. Display a component-wise cost breakdown.
3. Calculate the final bicycle price.
4. Present the results in real time through an interactive interface.

---

# Application Architecture

The system follows a layered architecture consisting of a frontend application, a Spring Boot backend, and a MySQL database.

```text
+---------------------+
|     Frontend UI     |
| (Salesperson Portal)|
+----------+----------+
           |
           | REST APIs
           v
+---------------------+
|   Spring Boot API   |
+---------------------+
| Controllers         |
| Services            |
| Pricing Engine      |
| Repositories        |
+----------+----------+
           |
           | JPA/Hibernate
           v
+---------------------+
|       MySQL         |
+---------------------+
| Components          |
| Price History       |
| Configurations      |
+---------------------+
```

---

# Core Components

## Frontend Layer

The frontend provides an interactive interface where users can:

* Select bicycle components.
* Create configurations.
* View pricing breakdowns.
* Calculate final prices instantly.

---

## Backend Layer

The Spring Boot application acts as the Pricing Engine and exposes REST APIs for:

* Component management
* Price management
* Configuration management
* Price calculation

The backend is responsible for validating requests, fetching pricing information, calculating totals, and returning structured responses.

---

## Database Layer

The MySQL database stores:

### Components

Stores all available bicycle parts.

Examples:

* Aluminium Frame
* Carbon Frame
* Shimano Gear Set
* MTB Tyre

### Component Prices

Stores pricing history for each component.

This design allows price changes over time while preserving historical records.

### Cycle Configurations

Stores bicycle configurations created by sales representatives.

### Configuration Components

Maps selects components for a specific bicycle configuration.

---

# Database Architecture

```text
┌─────────────────────┐
│      COMPONENT      │
├─────────────────────┤
│ id (PK)             │
│ name                │
│ type                │
│ description         │
└─────────┬───────────┘
          │
          │ 1 : N
          ▼
┌─────────────────────┐
│   COMPONENT_PRICE   │
├─────────────────────┤
│ id (PK)             │
│ component_id (FK)   │
│ price               │
│ effective_from      │
│ effective_to        │
└─────────────────────┘

┌─────────────────────┐
│ CYCLE_CONFIGURATION │
├─────────────────────┤
│ id (PK)             │
│ name                │
│ created_at          │
└─────────┬───────────┘
          │
          │ 1 : N
          ▼
┌─────────────────────┐
│ CONFIG_COMPONENT    │
├─────────────────────┤
│ id (PK)             │
│ configuration_id FK │
│ component_id FK     │
└─────────────────────┘
```

---

# Pricing Flow

1. User selects bicycle components.
2. Frontend sends selected component IDs to the backend.
3. Pricing Engine fetches the latest active price for each component.
4. Individual component prices are aggregated.
5. Backend returns:

   * Component-wise breakdown
   * Total bicycle price
6. The frontend displays the result instantly.

---

# Key Design Goals

* Real-time pricing calculation
* Component-based configuration management
* Support for changing prices over time
* Scalable architecture for thousands of configurations
* Clear price transparency for sales teams
* Easy maintenance and future extensibility

---

# Expected Outcome

The final system replaces spreadsheet-based pricing workflows with a centralized, maintainable, and scalable pricing engine that enables Hero Cycles' sales team to generate accurate bicycle prices efficiently.
