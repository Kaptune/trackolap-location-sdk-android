# Connect your backend

[Integration flow](../README.md#integration-flow) · [Android setup](integration.md) · [Framework setup](frameworks.md#connect-a-sandbox-build)

## Why you need an API key and a session

The API key lets TrackOlap verify that your backend can create sessions for your organization. After sign-in, your backend creates a session that limits tracking access to the selected employee or asset on that app installation.

Give the app only a short-lived access token. Keep the API key and refresh token on your server.

## Where each value goes

| Value | Where to use it |
| --- | --- |
| Customer ID | Your backend sends it in the `tlp-cid` header. |
| Android app ID | Register the full `applicationId` in the [Partner SDK portal](https://local.trackwick.com/manager/admin/organization/partner-sdk/list). Android supplies `packageName` automatically. |
| Employee or asset ID | Your backend maps the signed-in account to a TrackOlap record and sends the top-level `id`. |
| Installation ID | Forward `installation.id` from the SDK. It identifies the app installation. |

## Configure your backend

Use the customer API origin supplied for your environment as `S2S_BASE_URL`, without a path or trailing slash. Get your key from [API settings](https://local.trackwick.com/manager/admin/account/setting/account/setting?tab=api_config). The [customer API guide](https://apidocument.trackwick.com/6630e9eb9d6dbf38bc52e451/6590e00e5ac7372164b1d8bd#663e0c951d3d2e5ca78490f7) covers employee creation, lookup and listing.

```dotenv
S2S_BASE_URL=https://customer-api.example.invalid
TRACKOLAP_CUSTOMER_ID=<customer-id>
TRACKOLAP_API_KEY=<customer-api-key>
```

Replace these placeholders in your server configuration. Never commit credentials or include them in mobile code.

## Create a session

After login, the [session provider](integration.md#2-connect-the-signed-in-user) sends `installation.toJson()` and `renew` to your authenticated backend. Verify the user, organization and registered app. Reuse a valid session for the same user and installation. For a new sign-in, send this request from your server.

```http
POST ${S2S_BASE_URL}/cust/1/api/partner/sdk/session/create
platform: API
tlp-cid: ${TRACKOLAP_CUSTOMER_ID}
api-key: ${TRACKOLAP_API_KEY}
Content-Type: application/json
```

```json
{
  "id": "<employee-id>",
  "type": "EMPLOYEE",
  "installation": {
    "environment": "sandbox",
    "packageName": "com.example.fieldapp",
    "certificateSha256": "<installation.certificateSha256>",
    "sdkVersion": "<installation.sdkVersion>",
    "publicKey": "<installation.publicKey>",
    "id": "<installation.id>"
  }
}
```

For an asset, use `ASSET` and its ID. Copy installation values from the SDK.

On `ISSUED`, save the session ID, tokens and expiries securely for that user and installation. Return only the access token and any required expiry information to the app.

## Automatic token renewal

The following steps apply to the default provider.

Access tokens last up to **24 hours** and each refresh token lasts up to **30 days**. Neither can outlast the session, which ends at most **90 days** after creation.

As the access token nears expiry, the SDK automatically calls `accessToken(installation, true)`. Your backend refreshes the tokens and returns the new access token without asking the user to sign in again.

When enabled, **offline tracking** can continue for up to **15 days**. This does not extend token validity. Saved locations sync once the device reconnects and has permission to upload.

Use the same headers and `${S2S_BASE_URL}/cust/1/api/partner/sdk/session` prefix for these calls.

| Action | Backend request |
| --- | --- |
| Check a session | `GET /get` with header `id: <session-id>` |
| Renew access | `POST /refresh` with `{"refreshToken":"<current-refresh-token>"}` |
| Sign out | `POST /revoke` with `{"sessionId":"<session-id>"}` |

Run one refresh at a time per session. On `REFRESHED`, save both replacement tokens together before returning the new access token. Reusing an old refresh token can revoke the session. If access was revoked, require sign-in again.

## Optional device renewal

For enabled native Android integrations, create a new session with `"renewalMode": "DEVICE"` at the top level. Return the initial access token and the session’s `customerId`, `assetType`, `assetId` and `sessionId` to the authenticated app. Keep the API key on your server.

Implement `TrackOlapLocation.DeviceSessionProvider`. In `matchesSession(customerId, assetType, assetId, sessionId)`, check all four values against the locally signed-in account after every restart. Return false when signed out. Supply the initial token through `accessToken(installation, false)`. The SDK renews directly. Keep backend revocation on logout.

[Sign out](integration.md#4-stop-and-change-accounts) before switching users. Retry failed revocation on your backend.
