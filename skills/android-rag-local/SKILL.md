---
name: android-rag-local
description: "Use when implementing local Retrieval-Augmented Generation using Room and vector embeddings."
category: ai-native
risk: high
source: community
date_added: "2026-04-07"
metadata:
  triggers:
    - "@rag"
    - "vector database"
    - "local search"
---

# Android Local RAG & Vector Databases 🔎

Retrieval-Augmented Generation (RAG) on Edge devices provides privacy-first, low-latency contextual intelligence. Instead of using cloud Pinecone/Weaviate, this skill enforces local vector embeddings via Room or SQLite.

## ⚡ When to Use
- When tasked with "RAG", "semantic search", or "vector embeddings".
- Building highly private AI features.

## 🏗️ Core Rules / Pillars

### 1. Vector Search in Room
- **Pattern**: Standard Room does not have native vector similarity out of the box in stable. Use the `sqlite-vec` loadable extension (`vec0` virtual table) for KNN search, or a plain table scored with distance functions when the corpus is small.
- **Implementation**: Avoid unmaintained third-party vector DBs. `sqlite-vss` is no longer in active development; its author points to `sqlite-vec` (asg017/sqlite-vec) as the successor. `sqlite-vec` is pre-v1, so pin an exact version and expect breaking changes. On Android, the sqlite-vec project publishes prebuilt loadable libraries on its GitHub Releases (`sqlite-vec-<version>-loadable-android-{aarch64,armv7a,i686,x86_64}.tar.gz`, documented since v0.1.2). Each archive contains a single `vec0.so`, which you copy into the app's `src/main/jniLibs/<abi>/` directory. There is no AAR, Maven artifact, or Kotlin/Java binding; the official bindings are Go, Python, and Rust. The Android docs do not show the Kotlin call that loads `vec0` into the Room/SQLite connection, so verify that call on device. Store embeddings in a `vec0` virtual table and query with `MATCH` plus `ORDER BY distance LIMIT k`. Distance functions are `vec_distance_cosine`, `vec_distance_L2`, and `vec_distance_hamming`. For very small embedding sets, a plain table scored in code is enough.

```sql
create virtual table embeddings using vec0(
  embedding float[384]  -- 384 is an example; match your embedding model's output size
);

select rowid, distance
from embeddings
where embedding match :queryEmbedding  -- JSON array string, e.g. '[0.1, 0.2, ...]'
order by distance
limit 5;
```

## 🚧 Critical Anti-Hallucination Guards
- **Trap**: Do NOT hallucinate that Room natively supports `SELECT * FROM tbl ORDER BY VECTOR_DISTANCE()` out of the box. There is no `VECTOR_DISTANCE()` function in sqlite-vec; use the `vec_distance_*` functions above and only after the extension is loaded.

## 🧪 Verification

- [ ] **Function check**: Run `select vec_version();` and the retrieval query on a device or emulator. Confirm the `vec0` module and `vec_distance_*` functions resolve (no "no such module" or "no such function" error) before relying on them. The Android library is documented, but the load call from Room is not, so confirm the load on device.
- [ ] **Stored data**: Open the database with the Database Inspector (Android Studio: View > Tool Windows > App Inspection) and confirm the embedding rows are present and sized as the embedding model outputs.
- [ ] **Privacy**: Use the Network Inspector (View > Tool Windows > App Inspection) to confirm indexing and retrieval make no network requests.
- [ ] **Latency**: Profile the retrieval path with the Android Studio Profiler (View > Tool Windows > Profiler). See the [Performance Audit Skill](../android-performance-audit/SKILL.md) for a full workflow.

## 🔗 Related Resources

- [Offline-First Skill](../android-offline-first/SKILL.md)
- [Gemini Nano (On-Device ML) Skill](../android-gemini-nano/SKILL.md)
- [Performance Audit Skill](../android-performance-audit/SKILL.md)
