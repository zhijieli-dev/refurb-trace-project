# RefurbTrace - Schema del database

Questo documento descrive la struttura del database MySQL di RefurbTrace, le tabelle principali e le relative relazioni.

## Convenzioni

- Nomi delle tabelle e delle colonne in snake_case.
- Tabelle al plurale e in inglese.
- Chiavi primarie BIGINT AUTO_INCREMENT, salvo diversa indicazione.
- Colonne NOT NULL salvo indicazione NULL.
- Enum memorizzati come stringhe.
- Importi monetari memorizzati con DECIMAL(12,2).
- Campi created_at e updated_at gestiti tramite Spring Data JPA Auditing.

| Java | MySQL |
|---|---|
| Long | BIGINT |
| String | VARCHAR(n) / TEXT |
| Integer | INT |
| Boolean | BOOLEAN |
| BigDecimal | DECIMAL(12,2) |
| LocalDate | DATE |
| LocalDateTime | DATETIME(6) |
| Enum | VARCHAR(32) |

## 1. User Management

### 1.1 User — `users`

| Colonna | Tipo | Vincoli |
|---|---|---|
| id | BIGINT | PK, AUTO_INCREMENT |
| first_name | VARCHAR(80) | |
| last_name | VARCHAR(80) | |
| email | VARCHAR(255) | UNIQUE |
| password_hash | VARCHAR(255) | |
| role | VARCHAR(32) | |
| active | BOOLEAN | DEFAULT TRUE |
| created_at | DATETIME(6) | |
| updated_at | DATETIME(6) | |

## 2. Supplier Management

### 2.1 Supplier — `suppliers`

| Colonna | Tipo | Vincoli |
|---|---|---|
| id | BIGINT | PK, AUTO_INCREMENT |
| company_name | VARCHAR(160) | |
| vat_number | VARCHAR(11) | UNIQUE |
| email | VARCHAR(255) | |
| phone | VARCHAR(32) | NULL |
| address | VARCHAR(200) | NULL |
| city | VARCHAR(100) | NULL |
| postal_code | VARCHAR(10) | NULL |
| active | BOOLEAN | DEFAULT TRUE |
| created_at | DATETIME(6) | |
| updated_at | DATETIME(6) | |

## 3. Product Management

```mermaid
erDiagram
    brands ||--o{ products : identifica
    categories ||--o{ products : classifica
    categories ||--o{ category_attributes : definisce
    products ||--o{ product_attribute_values : possiede
    category_attributes ||--o{ product_attribute_values : descrive
```

### 3.1 Brand — `brands`

| Colonna | Tipo | Vincoli |
|---|---|---|
| id | BIGINT | PK, AUTO_INCREMENT |
| name | VARCHAR(100) | UNIQUE |

### 3.2 Category — `categories`

| Colonna | Tipo | Vincoli |
|---|---|---|
| id | BIGINT | PK, AUTO_INCREMENT |
| name | VARCHAR(100) | UNIQUE |

### 3.3 Product — `products`

| Colonna | Tipo | Vincoli |
|---|---|---|
| id | BIGINT | PK, AUTO_INCREMENT |
| sku | VARCHAR(64) | UNIQUE |
| name | VARCHAR(160) | |
| brand_id | BIGINT | FK → brands |
| model | VARCHAR(120) | |
| category_id | BIGINT | FK → categories |
| description | TEXT | NULL |
| minimum_stock | INT | DEFAULT 0 |
| active | BOOLEAN | DEFAULT TRUE |
| created_at | DATETIME(6) | |
| updated_at | DATETIME(6) | |

### 3.4 CategoryAttribute — `category_attributes`

| Colonna | Tipo | Vincoli |
|---|---|---|
| id | BIGINT | PK, AUTO_INCREMENT |
| category_id | BIGINT | FK → categories |
| name | VARCHAR(80) | |
| data_type | VARCHAR(32) | |
| unit | VARCHAR(24) | NULL |

Vincolo: `UNIQUE(category_id, name)`

### 3.5 ProductAttributeValue — `product_attribute_values`

| Colonna | Tipo | Vincoli |
|---|---|---|
| id | BIGINT | PK, AUTO_INCREMENT |
| product_id | BIGINT | FK → products |
| attribute_id | BIGINT | FK → category_attributes |
| attribute_value | VARCHAR(255) | |

Vincolo: `UNIQUE(product_id, attribute_id)`

## 4. Purchase Management

```mermaid
erDiagram
    suppliers ||--o{ purchase_orders : fornisce
    users ||--o{ purchase_orders : registra
    purchase_orders ||--o{ purchase_order_items : contiene
    products ||--o{ purchase_order_items : identifica
    purchase_order_items ||--o{ devices : genera
```

### 4.1 PurchaseOrder — `purchase_orders`

| Colonna | Tipo | Vincoli |
|---|---|---|
| id | BIGINT | PK, AUTO_INCREMENT |
| supplier_id | BIGINT | FK → suppliers |
| operator_id | BIGINT | FK → users |
| status | VARCHAR(32) | |
| order_date | DATE | |
| notes | TEXT | NULL |
| created_at | DATETIME(6) | |
| updated_at | DATETIME(6) | |

### 4.2 PurchaseOrderItem — `purchase_order_items`

| Colonna | Tipo | Vincoli |
|---|---|---|
| id | BIGINT | PK, AUTO_INCREMENT |
| purchase_order_id | BIGINT | FK → purchase_orders |
| product_id | BIGINT | FK → products |
| quantity | INT | CHECK > 0 |
| received_quantity | INT | DEFAULT 0 |
| unit_price | DECIMAL(12,2) | CHECK > 0 |

Vincolo: `CHECK(received_quantity BETWEEN 0 AND quantity)`

## 5. Device Management

### 5.1 Device — `devices`

| Colonna | Tipo | Vincoli |
|---|---|---|
| id | BIGINT | PK, AUTO_INCREMENT |
| serial_number | VARCHAR(100) | UNIQUE |
| purchase_order_item_id | BIGINT | FK → purchase_order_items |
| status | VARCHAR(32) | |
| device_condition | VARCHAR(16) | NULL |
| notes | TEXT | NULL |
| version | BIGINT | DEFAULT 0 |
| created_at | DATETIME(6) | |
| updated_at | DATETIME(6) | |

Il campo version viene utilizzato per l'Optimistic Locking.

## 6. Component Management

```mermaid
erDiagram
    products ||--o{ components : identifica
    purchase_order_items |o--o{ components : acquisto
    devices |o--o{ components : provenienza
    devices ||--o{ component_installations : ospita
    components ||--o{ component_installations : registra
```

### 6.1 Component — `components`

| Colonna | Tipo | Vincoli |
|---|---|---|
| id | BIGINT | PK, AUTO_INCREMENT |
| serial_number | VARCHAR(100) | UNIQUE |
| product_id | BIGINT | FK → products |
| purchase_order_item_id | BIGINT | FK → purchase_order_items, NULL |
| source_device_id | BIGINT | FK → devices, NULL |
| status | VARCHAR(32) | |
| notes | TEXT | NULL |
| created_at | DATETIME(6) | |
| updated_at | DATETIME(6) | |

Ogni componente deve avere una sola provenienza originale,
tramite purchase_order_item_id oppure source_device_id.

### 6.2 ComponentInstallation — `component_installations`

| Colonna | Tipo | Vincoli |
|---|---|---|
| id | BIGINT | PK, AUTO_INCREMENT |
| component_id | BIGINT | FK → components |
| device_id | BIGINT | FK → devices |
| installed_at | DATETIME(6) | |
| installed_by | BIGINT | FK → users |
| removed_at | DATETIME(6) | NULL |
| removed_by | BIGINT | FK → users, NULL |

Un'installazione è attiva quando removed_at è NULL.
Ogni componente può avere una sola installazione attiva.

## 7. Inventory Management

### 7.1 InventoryMovement — `inventory_movements`

| Colonna | Tipo | Vincoli |
|---|---|---|
| id | BIGINT | PK, AUTO_INCREMENT |
| device_id | BIGINT | FK → devices, NULL |
| component_id | BIGINT | FK → components, NULL |
| movement_type | VARCHAR(32) | |
| movement_date | DATETIME(6) | |
| performed_by | BIGINT | FK → users |
| notes | TEXT | NULL |

Ogni movimento deve riferirsi esclusivamente a un dispositivo
oppure a un componente.

## 8. Customer Management

La gestione dei clienti utilizza l'ereditarietà JPA
con strategia JOINED.

```mermaid
erDiagram
    customers ||--o| individual_customers : specializzazione
    customers ||--o| business_customers : specializzazione
    customers ||--o{ sales_orders : effettua
```

### 8.1 Customer — `customers`

| Colonna | Tipo | Vincoli |
|---|---|---|
| id | BIGINT | PK, AUTO_INCREMENT |
| email | VARCHAR(255) | |
| phone | VARCHAR(32) | NULL |
| address | VARCHAR(200) | NULL |
| city | VARCHAR(100) | NULL |
| postal_code | VARCHAR(10) | NULL |
| active | BOOLEAN | DEFAULT TRUE |
| created_at | DATETIME(6) | |
| updated_at | DATETIME(6) | |

### 8.2 IndividualCustomer — `individual_customers`

| Colonna | Tipo | Vincoli |
|---|---|---|
| id | BIGINT | PK, FK → customers |
| first_name | VARCHAR(80) | |
| last_name | VARCHAR(80) | |
| tax_code | VARCHAR(16) | UNIQUE |

### 8.3 BusinessCustomer — `business_customers`

| Colonna | Tipo | Vincoli |
|---|---|---|
| id | BIGINT | PK, FK → customers |
| company_name | VARCHAR(160) | |
| vat_number | VARCHAR(11) | UNIQUE |
| contact_person | VARCHAR(160) | NULL |

## 9. Sales Management

```mermaid
erDiagram
    customers ||--o{ sales_orders : effettua
    users ||--o{ sales_orders : gestisce
    sales_orders ||--o{ sales_order_items : contiene
    devices ||--o{ sales_order_items : identifica
    sales_order_items ||--o{ sales_returns : riceve
    sales_order_items ||--o| warranties : genera
```

### 9.1 SalesOrder — `sales_orders`

| Colonna | Tipo | Vincoli |
|---|---|---|
| id | BIGINT | PK, AUTO_INCREMENT |
| customer_id | BIGINT | FK → customers |
| operator_id | BIGINT | FK → users |
| status | VARCHAR(32) | |
| order_date | DATE | |
| completed_at | DATETIME(6) | NULL |
| notes | TEXT | NULL |
| created_at | DATETIME(6) | |
| updated_at | DATETIME(6) | |

### 9.2 SalesOrderItem — `sales_order_items`

| Colonna | Tipo | Vincoli |
|---|---|---|
| id | BIGINT | PK, AUTO_INCREMENT |
| sales_order_id | BIGINT | FK → sales_orders |
| device_id | BIGINT | FK → devices |
| unit_price | DECIMAL(12,2) | CHECK > 0 |

Vincolo: `UNIQUE(sales_order_id, device_id)`

### 9.3 SalesReturn — `sales_returns`

| Colonna | Tipo | Vincoli |
|---|---|---|
| id | BIGINT | PK, AUTO_INCREMENT |
| sales_order_item_id | BIGINT | FK → sales_order_items |
| reason | TEXT | |
| status | VARCHAR(32) | |
| refund_amount | DECIMAL(12,2) | NULL |
| requested_at | DATETIME(6) | |
| received_at | DATETIME(6) | NULL |
| refunded_at | DATETIME(6) | NULL |
| processed_by | BIGINT | FK → users, NULL |
| notes | TEXT | NULL |
| created_at | DATETIME(6) | |
| updated_at | DATETIME(6) | |

## 10. Warranty Management

### 10.1 Warranty — `warranties`

| Colonna | Tipo | Vincoli |
|---|---|---|
| id | BIGINT | PK, AUTO_INCREMENT |
| sales_order_item_id | BIGINT | FK → sales_order_items, UNIQUE |
| start_date | DATE | |
| end_date | DATE | |
| cancelled_at | DATETIME(6) | NULL |
| notes | TEXT | NULL |
| created_at | DATETIME(6) | |
| updated_at | DATETIME(6) | |

Vincolo: `CHECK(end_date > start_date)`

Lo stato della garanzia viene calcolato dinamicamente
attraverso le date di validità e l'eventuale annullamento.

## 11. Repair Management

```mermaid
erDiagram
    users ||--o{ repairs : coordina
    devices ||--o{ repairs : riceve
    warranties |o--o{ repairs : copre
    repairs ||--o{ repair_operations : comprende
    component_installations |o--o{ repair_operations : documenta
```

### 11.1 Repair — `repairs`

| Colonna | Tipo | Vincoli |
|---|---|---|
| id | BIGINT | PK, AUTO_INCREMENT |
| device_id | BIGINT | FK → devices |
| technician_id | BIGINT | FK → users |
| warranty_id | BIGINT | FK → warranties, NULL |
| diagnosis | TEXT | NULL |
| description | TEXT | NULL |
| status | VARCHAR(32) | |
| started_at | DATETIME(6) | NULL |
| completed_at | DATETIME(6) | NULL |
| notes | TEXT | NULL |
| created_at | DATETIME(6) | |
| updated_at | DATETIME(6) | |

Ogni dispositivo può avere una sola riparazione attiva.

### 11.2 RepairOperation — `repair_operations`

| Colonna | Tipo | Vincoli |
|---|---|---|
| id | BIGINT | PK, AUTO_INCREMENT |
| repair_id | BIGINT | FK → repairs |
| operation_type | VARCHAR(32) | |
| description | TEXT | NULL |
| duration_minutes | INT | CHECK >= 0 |
| labor_cost | DECIMAL(12,2) | CHECK >= 0 |
| component_installation_id | BIGINT | FK → component_installations, NULL |
| created_at | DATETIME(6) | |

## 12. Reporting

I report vengono generati dinamicamente attraverso query SQL
eseguite con MyBatis e JDBC sulle tabelle esistenti.

Non sono previste tabelle dedicate alla persistenza dei report.