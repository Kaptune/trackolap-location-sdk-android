# Customer onboarding and authentication

[Install the SDK](integration.md#1-install-the-sandbox-sdk) · [Android session provider](integration.md#2-connect-the-signed-in-user) · [Framework setup](frameworks.md#connect-a-sandbox-build)

The Android app signs in to **your backend**. Your backend requests a session from **TrackOlap** and returns a short-lived access token to the app. Android, React Native, Angular with Capacitor and Flutter use the same flow.

## Where each value goes

| Value | Source | Where to pass it |
| --- | --- | --- |
| Customer ID (`customerId`) | TrackOlap onboarding | Your backend selects the customer for the signed-in account and sends the `tlp-cid` header. |
| Android app ID (`applicationId`) | The installed build's Gradle application ID, including any suffix | Register the exact package. The SDK reads it automatically as `installation.packageName`. There is no separate `appId` field in session creation or `init()`. |
| Employee or asset ID (`assetId`) | Your backend maps the authenticated user to an existing TrackOlap record | Use the **top-level** `id` in the create request. Use `type` of `EMPLOYEE` or `ASSET` to identify the record type. |
| Installation ID (`installationId`) | Android SDK, derived from the installation public key | Forward as **nested** `installation.id` with the other installation fields. A reinstall can generate a new ID. |
| `S2S_BASE_URL` | TrackOlap customer API origin for your environment | Configure it on your backend to build server-to-server (S2S) URLs. |
| Customer API key | Issued privately for your customer | Send the `api-key` header from your backend only. |

## Configure your backend

Obtain the sandbox customer API origin, customer ID and API key through your private onboarding channel. The names below are example settings for your own server. Replace the placeholders in your deployment configuration and load the key from your secret store.

```dotenv
S2S_BASE_URL=https://customer-api.example.invalid
TRACKOLAP_CUSTOMER_ID=<customer-id>
TRACKOLAP_API_KEY=<customer-api-key>
```

`S2S_BASE_URL` is the HTTPS origin only, with no trailing slash or path. The example domain is a placeholder. Confirm the customer API origin separately from the mobile SDK endpoint. Your app calls your own authenticated backend. Keep the customer credentials and refresh token out of the app, JavaScript, Dart, source control and logs.

## Register the Android app

1. Register the app name, exact package and signing certificate for the sandbox build. Confirm SDK access is enabled for the customer and employee or asset. See [sandbox registration](integration.md#sandbox-registration) for how to read the certificate and installation ID.
2. After login, implement [`SessionProvider.accessToken(installation, renew)`](integration.md#2-connect-the-signed-in-user). Send the five installation fields below to your authenticated backend. Serialize Android's `Environment.SANDBOX` as `"sandbox"`.
3. On the backend, verify the signed-in user's organization, employee or asset mapping and approved installation. Select the matching customer credentials on the server. Never let the phone select another customer's credentials or submit an arbitrary employee ID.

## Create a session

For a new authorized sign-in, your backend sends this request. Expand the settings on the server and replace the sample fields with the verified values.

```http
POST ${S2S_BASE_URL}/cust/1/api/partner/sdk/session/create
platform: API
tlp-cid: ${TRACKOLAP_CUSTOMER_ID}
api-key: ${TRACKOLAP_API_KEY}
Content-Type: application/json
```

```json
{
  "id": "<mapped-employee-id>",
  "type": "EMPLOYEE",
  "installation": {
    "environment": "sandbox",
    "packageName": "com.example.fieldapp",
    "certificateSha256": "<installation.certificateSha256>",
    "publicKey": "<installation.publicKey>",
    "id": "<installation.id>"
  }
}
```

For example, if the installed app ID is `com.example.fieldapp.sandbox`, register and send that full value. The Android namespace and the app's display name do not determine this field.

On `s=true` and `code=ISSUED`, save the session ID, token pair and expiries against the verified customer, user and installation on your backend. Return only `token` and any required expiry information to the signed-in app. The provider returns the token string to the SDK. The SDK validates the signed session and starts heartbeat polling. [Initialize and control tracking](integration.md#3-initialize-and-control-tracking) explains the next steps.

## Resume, renew and sign out

Use the same server headers and prefix `${S2S_BASE_URL}/cust/1/api/partner/sdk/session` for these operations.

| Event | Backend action |
| --- | --- |
| App restarts or resumes | Reuse a valid session for the same user and installation. A new `/create` can replace the existing session. |
| Inspect a session | `GET /get` with header `id: <sessionId>`. Check the returned status and expiry. |
| Provider receives `renew=true` | `POST /refresh` with `{"refreshToken":"<current-refresh-token>"}`. Serialize renewals per session. On `REFRESHED`, save both replacement tokens together before returning the new access token. Reusing an old refresh token can revoke the session. |
| User signs out or switches accounts | Call `logout()`. The provider asks your backend to `POST /revoke` with `{"sessionId":"<session-id>"}` for that installation. Retry failed revocation on your backend. |

Use `endTracking()` for a local stop while staying signed in. Logout clears pending data. An explicit access denial returns `null` from the Android provider. Throw `IOException` for a temporary network failure so the SDK can retry.
