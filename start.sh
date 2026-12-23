#!/bin/sh
set -eu

ca=/etc/secrets/aiven-ca.pem
truststore=/tmp/bookmyshow-cacerts

if [ ! -s "$ca" ]; then
    echo "Missing Render secret file: $ca" >&2
    exit 1
fi

cp "$JAVA_HOME/lib/security/cacerts" "$truststore"
keytool -importcert -trustcacerts -noprompt -alias aiven-class-ca \
    -file "$ca" -keystore "$truststore" -storepass changeit

exec java -Djavax.net.ssl.trustStore="$truststore" \
    -Djavax.net.ssl.trustStorePassword=changeit \
    -jar /app/app.jar --server.address=0.0.0.0 --server.port="${PORT:-10000}"