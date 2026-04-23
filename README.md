# java-tcp-json-server-client

## Overview

This is a small Java 17 Maven project that implements a TCP socket server and client using line-delimited JSON messages.

I built it as a focused backend exercise around a few things that come up often in interviews and real services:

- socket programming
- concurrency with a fixed thread pool
- JSON request/response handling
- validation and error responses
- keeping core logic easy to test without depending on live network calls

The protocol is intentionally simple. Each request is sent as a single JSON line, the server processes it, and returns one JSON response line.

## Why this project exists

The goal here was not to build a big framework or a feature-heavy service. It was to build a small TCP application with code that is easy to follow, easy to test, and cleanly separated by responsibility.

I also wanted the networking layer to stay thin so most of the behavior could be tested as plain Java code.

## Tech stack

- Java 17
- Maven
- Jackson
- JUnit 5
- TCP sockets
- `ExecutorService`
- `java.util.logging`

## Project structure

```text
src/
  main/java/com/example/javatcpjsonserverclient/
    client/
    model/
    parser/
    server/
    service/
    util/
  test/java/com/example/javatcpjsonserverclient/
```

High-level breakdown:

- `server`: TCP server, client handler, server entry point
- `client`: TCP client and client entry point
- `model`: request and response models
- `parser`: JSON parsing and serialization
- `service`: validation, request handling, response creation, and business logic
- `util`: shared helper classes

## Build

```bash
mvn clean compile
```

## Run tests

```bash
mvn test
```

## Run the server

Default settings:

- port: `9090`
- thread pool size: `10`

Start with defaults:

```bash
mvn exec:java@run-server
```

Start with a custom port and pool size:

```bash
mvn exec:java@run-server -Dexec.args="9090 12"
```

## Run the client

Client arguments:

```text
<host> <port> <type> <requestId> [message]
```

Examples:

Ping:

```bash
mvn exec:java@run-client -Dexec.args="localhost 9090 ping req-1"
```

Echo:

```bash
mvn exec:java@run-client -Dexec.args="localhost 9090 echo req-2 hello"
```

Uppercase:

```bash
mvn exec:java@run-client -Dexec.args="localhost 9090 uppercase req-3 'hello world'"
```

## Protocol

### Request shape

```json
{
  "type": "echo",
  "requestId": "req-2",
  "payload": {
    "message": "hello"
  }
}
```

### Response shape

```json
{
  "status": "success",
  "requestId": "req-2",
  "data": {
    "message": "hello"
  },
  "errorCode": null,
  "message": "Request processed successfully."
}
```

Top-level response fields:

- `status`: `success` or `error`
- `requestId`: echoed back when available
- `data`: populated on success
- `errorCode`: populated on errors
- `message`: human-readable result description

## Supported requests

### `ping`

Request:

```json
{"type":"ping","requestId":"req-1","payload":{}}
```

Response:

```json
{"status":"success","requestId":"req-1","data":{"message":"pong"},"errorCode":null,"message":"Request processed successfully."}
```

### `echo`

Request:

```json
{"type":"echo","requestId":"req-2","payload":{"message":"hello"}}
```

Response:

```json
{"status":"success","requestId":"req-2","data":{"message":"hello"},"errorCode":null,"message":"Request processed successfully."}
```

### `uppercase`

Request:

```json
{"type":"uppercase","requestId":"req-3","payload":{"message":"hello world"}}
```

Response:

```json
{"status":"success","requestId":"req-3","data":{"message":"HELLO WORLD"},"errorCode":null,"message":"Request processed successfully."}
```

## Error examples

Malformed JSON:

```json
{"status":"error","requestId":null,"data":null,"errorCode":"MALFORMED_JSON","message":"Malformed JSON request"}
```

Unsupported type:

```json
{"status":"error","requestId":"req-9","data":null,"errorCode":"UNSUPPORTED_TYPE","message":"Unsupported request type: reverse"}
```

Missing field:

```json
{"status":"error","requestId":"","data":null,"errorCode":"VALIDATION_ERROR","message":"Field 'requestId' is required."}
```

Invalid payload type:

```json
{"status":"error","requestId":"req-6","data":null,"errorCode":"VALIDATION_ERROR","message":"Field 'payload' must be a JSON object."}
```

## Notes on the implementation

Some implementation choices were deliberate:

- The protocol uses line-delimited JSON because it keeps the TCP framing simple.
- The server uses a fixed-size thread pool so multiple clients can connect at once without spawning unbounded threads.
- Parsing, validation, and request processing live outside the socket layer so the main behavior is easy to test in isolation.
- Error responses are centralized so the API shape stays consistent.

## Test coverage overview

The test suite covers:

- valid and malformed JSON parsing
- null and blank input handling
- missing required fields
- invalid payload structures
- unsupported request types
- request processing for `ping`, `echo`, and `uppercase`
- success and error response generation
- `requestId` propagation in error cases
- light concurrent request handling at the service layer
- one lightweight integration test that starts the server and sends a real client request
