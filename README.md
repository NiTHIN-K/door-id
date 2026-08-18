# Door ID

Door ID is a Spring Boot service that verifies United States addresses and turns verified location details into compact parcel-profile values. It is a backend-focused portfolio project that demonstrates configuration hygiene, structured error handling, and a clear HTTP interface around a third-party verification provider.

## What it does

- Accepts an address as plain text.
- Verifies the address through a configurable provider.
- Builds a deterministic profile from county, postal, location, street-number, suite, and property-type details.
- Returns meaningful HTTP status codes for invalid input, missing configuration, missing matches, and provider failures.
- Includes a fictional CSV fixture that shows the supported batch-file shape without publishing personal records.

## Run locally

Requires Java 17 or newer.

```bash
export ADDRESS_VERIFICATION_AUTH_ID="your-id"
export ADDRESS_VERIFICATION_AUTH_TOKEN="your-token"
./mvnw spring-boot:run
```

Send an address for verification:

```bash
curl -X POST http://localhost:8080/api/addresses/parse \
  -H "Content-Type: text/plain" \
  --data "100 Example Avenue, Sampletown, ST 00000"
```

The service intentionally remains unavailable until both environment values are supplied. Never commit provider credentials or real delivery data.

## Verify

```bash
./mvnw test
```

## Project structure

- `AddressParserController` exposes the HTTP endpoint and maps failures to appropriate responses.
- `AddressParserService` performs verification and profile formatting.
- `CsvProcessor` supports reading pickup and delivery addresses from CSV input.

## License

Released under the [MIT License](LICENSE).
