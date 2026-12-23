# Implementation Plan: Add `lookBack` Query Parameter to Tech-Pubs GET API

## 1. Objective
Add an optional `lookBack` query parameter to `GET /api/v1/tech-manuals/updated` so callers can specify how many days back (up to **14 days**) to fetch updated technical manuals, while preserving the existing default behavior (`techmanuals.dam.lookback-days=3`, today excluded) when `lookBack` is omitted.

---

## 2. Current Behavior
- **Controller:** `TechManualsController.getUpdatedTechManuals(...)` (`GET /api/v1/tech-manuals/updated`) accepts `X-Customer-Type` and `X-Customer-Number` headers and calls `techManualsService.getUpdatedTechManuals(type, customerNumber.trim())`.
- **Service:** `TechManualsService.getUpdatedTechManuals(CustomerType, String)` computes the date window using `properties.getDam().getLookbackDays()` (default `3` from `application.properties`):
  - `fromDate = today.minusDays(dam.getLookbackDays())`
  - `toDate = today.minusDays(1)` (today excluded)
- **Flags:** `TechManualsService.evaluateFlags(dto, uploadDate, assetId, fromDate, toDate)` already uses `fromDate` and `toDate` dynamically, so `isNew`, `isUpdated`, and `isMetaUpdated` will automatically align with the requested window.

---

## 3. Minimal Proposed Changes

### 3.1 `TechManualsController.java`
- Add an optional query parameter to `getUpdatedTechManuals`:
  ```java
  @RequestParam(value = "lookBack", required = false) Integer lookBack
  ```
- Validate `lookBack` when provided (non-null):
  - Reject values outside the allowed range (`< 1` or `> 14`) using the existing `badRequest(String message, List<ErrorCode> errors)` helper (returns HTTP `400 Bad Request` with `WholeGoodsConstants.TECH_MANUALS_SERVICE` and an `ErrorCode("lookBack", ...)` entry, matching `validateCustomerHeaders` and `bulkLoad`/`search` validation).
  - *(Note: Non-integer values like `?lookBack=abc` are already handled by `GlobalExceptionHandler.typeMismatchException(...)` with HTTP `400 Bad Request`.)*
- Log `lookBack` in the entry `LOG.info(...)` statement.
- Pass `lookBack` to `techManualsService.getUpdatedTechManuals(type, customerNumber.trim(), lookBack)`.

### 3.2 `TechManualsService.java`
- Overload or update `getUpdatedTechManuals`:
  - Keep `getUpdatedTechManuals(CustomerType customerType, String customerNumber)` delegating to `getUpdatedTechManuals(customerType, customerNumber, null)` for backwards compatibility.
  - In `getUpdatedTechManuals(CustomerType customerType, String customerNumber, Integer lookBack)`:
    - Determine effective days:
      ```java
      int lookbackDays = (lookBack != null) ? lookBack : dam.getLookbackDays();
      ```
    - Compute `fromDate = today.minusDays(lookbackDays)` and `toDate = today.minusDays(1)` (unchanged logic).
    - Update the comment `// 1. Date window last 3 days, today excluded` to reflect dynamic lookback days.

### 3.3 `TechManualsProperties.java` & `application.properties`
- Add `private int maxLookbackDays = 14;` to `TechManualsProperties.Dam`.
- Add `techmanuals.dam.max-lookback-days=14` to `src/main/resources/application.properties`.
- `TechManualsController` reads `techManualsProperties.getDam().getMaxLookbackDays()` for upper-bound validation (`1 <= lookBack <= maxLookbackDays`).

---

## 4. Impact Analysis (Other Code & Features)

| Component / Feature | Impacted? | Details |
|---|---|---|
| `GET /api/v1/tech-manuals/updated` (`TechManualsController`, `TechManualsService`) | **Yes (Direct)** | Adds optional `lookBack` query param, validation (`1..14`), and dynamic `fromDate` calculation. Existing callers that omit `lookBack` see **no behavior change**. |
| `POST /api/v1/tech-manuals/bulk-load` | **No** | Does not use `lookbackDays` or `getUpdatedTechManuals`. |
| `POST /api/v1/tech-manuals/search` | **No** | Does not use `lookbackDays` or `getUpdatedTechManuals`. |
| `DamController`, `MachineController`, `ProsController`, other services | **No** | No references to `getUpdatedTechManuals` or `lookbackDays` anywhere else in `src/`. |
| DAM response mapping & flag evaluation (`DamTechPubMapper`, `evaluateFlags`) | **No code change** | `evaluateFlags` already receives `fromDate` and `toDate` as parameters; `isNew` / `isUpdated` / `isMetaUpdated` will naturally reflect the requested `lookBack` window. |
| Performance / DAM API payload size | **Operational note** | Larger `lookBack` values (up to 14 days vs. 3 days) will return more DAM assets and may trigger more paginated DAM calls via `fetchAllPages(...)`. |

---

## 5. Confirmed Decisions
1. **Allowed range & today exclusion:** `1` to `maxLookbackDays` (`14`), keeping `toDate = today.minusDays(1)` (today excluded).
2. **Max limit configuration:** Configurable via `techmanuals.dam.max-lookback-days=14` in `application.properties` and `TechManualsProperties.Dam`.
3. **Non-numeric values:** Handled by `@RequestParam(value = "lookBack", required = false) Integer lookBack` + `GlobalExceptionHandler.typeMismatchException`.
