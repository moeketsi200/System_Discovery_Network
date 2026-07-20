# Compatibility Discovery Algorithm (CDA) Specifications

The Compatibility Discovery Algorithm (CDA) is a multi-factor matching engine designed to evaluate integration feasibility between registered systems.

## Weighted Sub-Matcher Matrix

The algorithm splits alignment analysis into four separate modules, each returning a score from `0.0` (wholly incompatible) to `100.0` (fully aligned).

```mermaid
graph TD
    SystemA[System Profile A] -->|Capabilities| Matcher[Compatibility Engine]
    SystemB[System Profile B] -->|Capabilities| Matcher
    
    Matcher --> M1[CapabilityMatcher - 25%]
    Matcher --> M2[ApiAnalyzer - 25%]
    Matcher --> M3[SecurityMatcher - 25%]
    Matcher --> M4[SchemaMatcher - 25%]
    
    M1 -->|Protocol/Type/Format| Combined[Weighted Average Score]
    M2 -->|HTTP Method/Path| Combined
    M3 -->|Auth Scheme| Combined
    M4 -->|Payload Schema| Combined
```

---

### 1. Capability Matcher
Evaluates fundamental transport compatibility.
- **Protocol Match (40% weight)**:
  - Exact match (e.g. HTTPS vs HTTPS): `1.0`
  - Secure variations (e.g. HTTPS vs HTTP, WSS vs WS): `0.8`
  - Bridging variations (e.g. WS vs HTTP): `0.3`
  - Others: `0.0`
- **Service Type Match (30% weight)**:
  - Exact match (REST vs REST): `1.0`
  - Translation match (REST vs SOAP): `0.5`
  - Incompatible (REST vs GRPC): `0.1`
- **Data Format Match (30% weight)**:
  - Exact match (JSON vs JSON): `1.0`
  - Mappable (JSON vs XML): `0.6`
  - Others (JSON vs Protobuf): `0.2`

---

### 2. API Route Analyzer
Evaluates path patterns and operations.
- **HTTP Method Match (40% weight)**:
  - Exact (POST vs POST): `1.0`
  - Read actions (GET vs HEAD): `0.7`
  - Mutation actions (POST vs PUT): `0.5`
  - Mismatch: `0.0`
- **Path Pattern Match (60% weight)**:
  - Exact path match: `1.0`
  - Parameterized match (e.g. `/api/users/1` matches `/api/users/{id}`): `0.9`
  - Prefix overlap: Calculated as standard folder token match ratio: `matchingParts / totalParts`.

---

### 3. Security Scheme Matcher
Evaluates compatibility of authentication rules.
- **Direct Match**: Identical types (e.g. JWT vs JWT, API_KEY vs API_KEY) = `100.0`
- **Token Exchange**: JWT vs OAuth2 = `75.0`
- **Header Translation**: API_KEY vs JWT / OAuth2 = `50.0`
- **Authentication Gap**: NONE vs any secure scheme = `20.0`
- **Unknown Mismatch**: `0.0`

---

### 4. Payload Schema Matcher
Recursively evaluates JSON input and output schemas.
- If both are missing = `100.0`
- If one is missing = `30.0`
- **Recursive Map Evaluation**:
  - Key Overlap (70% weight): Ratio of shared keys: `(2.0 * sharedKeys) / (sourceKeys + targetKeys)`.
  - Type Overlap (30% weight): Percentage of shared keys with matching data types (e.g. both are string or number).

---

## Profile-to-Profile Matching Model

For two system profiles containing lists of capabilities:
1. For each capability in the source system, we compare it against all capabilities in the target system and compute the overall matching percentage:
   $$\text{CapMatchScore} = \frac{\text{CapabilityMatcher} + \text{ApiAnalyzer} + \text{SecurityMatcher} + \text{SchemaMatcher}}{4}$$
2. The target capability yielding the maximum score is chosen as the match.
3. The overall system score is the mathematical average of the maximum matching capability scores of all source capabilities.
4. The system updates the `compatibility_scores` database record with the breakdown scores and a details JSON report.
