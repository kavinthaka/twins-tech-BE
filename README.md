# twins-tech-BE

## Save a stock item, then its images

1. POST the details to `/api/stock-items`. The response returns the item `id` under `data`.
2. POST an array such as `[{"contentType":"image/png","bytes":12345}]` to
   `/api/stock-items/{id}/images/presign/batch`. Send one to five JPEG, PNG or WebP files
   of up to 5 MiB each. The response lists tickets in request order under `data`.
   The images are stored under `stock-items/{id}/` in the bucket.
3. PUT each raw file to its ticket's `uploadUrl` within five minutes. Set the matching
   `Content-Type` and `If-None-Match: *`. The browser supplies the content length.
4. Once every PUT succeeds, PUT `{"imageKeys":["..."]}` to `/api/stock-items/{id}/images`
   with the returned `imageKey` values, cover image first.
   The keys are stored without checking S3. If an upload fails, repeat steps 2 to 4 with the same `id`.

## Product images

Use the existing private bucket in ap-southeast-2 with public access blocked.
The stack manages the entire bucket policy and the CORS command replaces existing rules.
Merge any existing statements and rules before deployment. Replace the origin in
`infra/cors.json` with the storefront origin for production. Supply the existing
Spring Boot runtime IAM role name in place of APP_ROLE.

```powershell
aws cloudformation deploy --region ap-southeast-2 --stack-name twins-images --template-file infra/images.yaml --capabilities CAPABILITY_NAMED_IAM --parameter-overrides AppRoleName=APP_ROLE
aws s3api put-bucket-cors --region ap-southeast-2 --bucket twins-tech-product-images --cors-configuration file://infra/cors.json
$env:CLOUDFRONT_DOMAIN = aws cloudformation describe-stacks --region ap-southeast-2 --stack-name twins-images --query 'Stacks[0].Outputs[0].OutputValue' --output text
$env:SPRING_SECURITY_OAUTH2_RESOURCESERVER_JWT_ISSUER_URI = 'https://your-issuer.example.com'
$env:SPRING_SECURITY_OAUTH2_RESOURCESERVER_JWT_AUDIENCES = 'your-api-audience'
```

Set these variables on the backend before startup. The SDK uses its default
credential chain. For local development use an AWS profile with the same permissions.
Grant the products.write JWT scope only to trusted catalog editors. Without a
JWT decoder writes are denied. The CloudFront domain must be a bare hostname.

Copy [ProductImageUpload.tsx](examples/nextjs/ProductImageUpload.tsx) into the
Next.js app and render `<ProductImageUpload productId={42} accessToken={token} />`.
Forward the API paths to Spring Boot on the same origin, preserving Authorization.
For local development add this entry to the Next.js rewrites array.

```js
{ source: '/api/products/:id/images/:path*', destination: 'http://localhost:8080/api/products/:id/images/:path*' }
```

1. POST `/api/products/42/images/presign` with `{"contentType":"image/jpeg","bytes":12345}` and a bearer token. JPEG, PNG and WebP up to 5 MiB are supported.
2. PUT the raw file to `data.uploadUrl` within five minutes, using the matching Content-Type and If-None-Match set to *. The browser supplies Content-Length. Use `data.id` for confirmation.
3. POST `/api/products/42/images/{id}/confirm` with the bearer token. Spring checks S3 metadata and returns the image ID and CDN URL.
4. GET `/api/products/42/images` publicly lists confirmed images.

Successful image responses contain `status_code`, `message_status`, `message` and `data`. Confirmation returns the CDN URL in `data.url`. Listing images and posting an array of uploads to `/api/products/42/images/presign/batch` both return arrays in `data`.

Product IDs are positive integers without a foreign key until the catalog exists.
Confirmation checks metadata only. Anyone with the CDN path can fetch an uploaded
object even before confirmation. Abandoned uploads and pending rows require cleanup.

The Twins Tech e-commerce backend is a Java 21 application built with Spring Boot and Maven. The repository currently contains the application bootstrap, database configuration, and a Spring Boot startup test.

## Technology stack

- Spring MVC and Bean Validation for HTTP endpoints and request validation
- Spring Data JPA and PostgreSQL for persistence, with Flyway for schema migrations
- Spring Security OAuth 2.0 resource server starter for token-based authentication
- springdoc-openapi for API documentation and Swagger UI

## Local setup

Install JDK 21 and start a PostgreSQL instance. The default configuration expects a database named `twins_tech` on `localhost:5433`. Create the database and set `SPRING_DATASOURCE_USERNAME` and `SPRING_DATASOURCE_PASSWORD` for your PostgreSQL account. Set `SPRING_DATASOURCE_URL` if you use a different host, port, or database. The defaults are in [application.yaml](src/main/resources/application.yaml).

Run the application with the included Maven Wrapper.

```powershell
.\mvnw.cmd spring-boot:run
```

On macOS or Linux, run `./mvnw spring-boot:run`.

## Build and test

From the repository root, run `.\mvnw.cmd test` to run the tests or `.\mvnw.cmd package` to build the JAR. On macOS or Linux, use `./mvnw` in place of `.\mvnw.cmd`.

The startup test loads the Spring application context using the configured datasource, so PostgreSQL must be reachable when running the test or packaging the application.
