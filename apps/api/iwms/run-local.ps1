# run-local.ps1
$env:POSTGRES_PORT="5432"
$env:POSTGRES_DB="iwms"
$env:POSTGRES_USER="iwms_user"
$env:POSTGRES_PASSWORD="iwms_password"
$env:MAIL_HOST="sandbox.smtp.mailtrap.io"
$env:MAIL_PORT="2525"
$env:MAIL_USERNAME="48b0414a3c22b9"
$env:MAIL_PASSWORD="26cbafc7542d15"
$env:JWT_SECRET="9Bph1y2oGy539O2Za6sxbyk0aJlsv+yCLSke7IdeoGE="

./mvnw spring-boot:run