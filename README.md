# MiniRedis-Java

A lightweight Redis-inspired in-memory key-value database built from scratch using **Java 17, TCP sockets, and the Redis Serialization Protocol (RESP)**.

## Features

- **PING** – Test server connectivity.
- **SET** – Store key-value pairs.
- **GET** – Retrieve stored values.
- **DEL** – Delete one or more keys.
- **EXISTS** – Check whether keys exist.
- **FLUSHDB** – Remove all stored keys.
- **EXPIRE** – Set automatic key expiration in seconds.
- **TTL** – Check the remaining lifetime of a key.
- Concurrent key-value storage using `ConcurrentHashMap`.
- Lazy expiration of keys.
- RESP-compatible command responses.
- Automated unit testing using JUnit 5.

## Tech Stack

- Java 17
- Maven
- TCP Sockets
- Redis Serialization Protocol (RESP)
- ConcurrentHashMap
- JUnit 5

## Project Structure

```text
MiniRedis-Java/
├── src/
│   ├── main/java/com/miniredis/
│   │   ├── Main.java
│   │   ├── RedisServer.java
│   │   ├── RespHandler.java
│   │   ├── CommandHandler.java
│   │   └── InMemoryStore.java
│   └── test/java/com/miniredis/
│       └── InMemoryStoreTest.java
├── pom.xml
├── README.md
└── .gitignore
```

## Getting Started

### Prerequisites

- Java 17 or higher
- Apache Maven

### 1. Clone the repository

```bash
git clone https://github.com/YOUR_USERNAME/MiniRedis-Java.git
cd MiniRedis-Java
```

### 2. Build the project

```bash
mvn clean compile
```

### 3. Run tests

```bash
mvn clean test
```

### 4. Start the server

```bash
mvn exec:java "-Dexec.mainClass=com.miniredis.Main"
```

The server listens on port `6379` (assuming the default server configuration).

## Supported Commands

| Command | Description | Example |
|---|---|---|
| PING | Check connectivity | `PING` |
| SET | Store a value | `SET name Swati` |
| GET | Retrieve a value | `GET name` |
| DEL | Delete keys | `DEL name` |
| EXISTS | Check key existence | `EXISTS name` |
| FLUSHDB | Clear database | `FLUSHDB` |
| EXPIRE | Set expiration | `EXPIRE name 10` |
| TTL | Check remaining lifetime | `TTL name` |

## Expiration Behavior

MiniRedis uses lazy expiration.

- `TTL key` returns `-1` if the key has no expiration.
- `TTL key` returns `-2` if the key does not exist or has expired.
- `EXPIRE key seconds` sets the expiration time.
- Overwriting a key using `SET` removes its previous expiration.

## Testing

JUnit 5 is used for automated testing.

Current test results:

- Tests: 9
- Failures: 0
- Errors: 0
- Skipped: 0

Run tests using:

```bash
mvn clean test
```

## Limitations

- Data is stored in memory and is lost when the server stops.
- This is an educational Redis-inspired implementation, not a full Redis replacement.
- Advanced Redis features and full protocol compatibility are not implemented.

## Future Improvements

- Persistence and snapshot support.
- Additional Redis commands.
- Improved concurrent client handling.
- Integration testing.
- Performance benchmarking.

## Author

**Swati Keshri**

GitHub: https://github.com/swatikeshri-2005

---

Built as a hands-on project to understand database internals, networking, Java concurrency, and Redis protocol fundamentals.