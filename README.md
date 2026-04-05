<div align="center">
  <img src="https://github.com/kenandarabeh/sofizpay-sdk-java/blob/main/assets/sofizpay-logo.png?raw=true" alt="SofizPay Logo" width="200" />

  <h2>SofizPay Java / Kotlin SDK</h2>
  <p><strong>The official Java and Kotlin SDK for secure digital payments on the SofizPay platform.</strong></p>

  [![Maven Central](https://img.shields.io/maven-central/v/io.github.kenandarabeh/sofizpay-sdk-java.svg)](https://search.maven.org/artifact/io.github.kenandarabeh/sofizpay-sdk-java)
  [![License: MIT](https://img.shields.io/badge/License-MIT-yellow.svg)](https://opensource.org/licenses/MIT)
  [![Java 8+](https://img.shields.io/badge/Java-8%2B-orange.svg)](https://www.oracle.com/java/)
  [![Kotlin](https://img.shields.io/badge/Kotlin-1.9%2B-blue.svg)](https://kotlinlang.org/)
</div>

---

## 📋 Table of Contents

- [Overview](#overview)
- [Installation](#installation)
- [Quick Start](#quick-start)
- [Core Methods](#core-methods)
- [API Reference](#api-reference)
- [Digital Services (Missions)](#digital-services-missions)
- [Bank Integration (CIB)](#bank-integration-cib)
- [Real-time Transaction Monitoring](#real-time-transaction-monitoring)
- [Webhook Signature Verification](#webhook-signature-verification)
- [Response Format](#response-format)
- [Error Handling](#error-handling)
- [Security Best Practices](#security-best-practices)
- [Java vs Kotlin](#java-vs-kotlin)
- [Use Cases](#use-cases)
- [Support](#support)

---

## 🌟 Overview

The SofizPay Java/Kotlin SDK is an enterprise-ready library for integrating **DZT digital payments** into JVM applications — Android apps, Spring Boot backends, Gradle projects, and Kotlin Multiplatform. It offers full feature parity with the JS, Python, PHP, and Dart SDKs including exhaustive transaction history, real-time polling streams, CIB bank payments, Mission digital services, and RSA webhook verification.

**Key Benefits:**
- ☕ Works with Java 8+ and Kotlin 1.9+
- 📊 Exhaustive 24-transaction history (Path Payments, Trustlines, Account Creation)
- 🏦 CIB/Dahabia bank deposit links
- 📱 Phone, Internet & Game recharges (Mission APIs)
- 🔴 Real-time transaction polling with callbacks
- 🔍 RSA-SHA256 webhook signature verification
- 🔒 `AutoCloseable` — safe resource management with try-with-resources

---

## 📦 Installation

### Gradle (Groovy DSL)

```gradle
dependencies {
    implementation 'io.github.kenandarabeh:sofizpay-sdk-java:1.0.5-SNAPSHOT'
}
```

### Gradle (Kotlin DSL)

```kotlin
dependencies {
    implementation("io.github.kenandarabeh:sofizpay-sdk-java:1.0.5-SNAPSHOT")
}
```

### Maven

```xml
<dependency>
  <groupId>io.github.kenandarabeh</groupId>
  <artifactId>sofizpay-sdk-java</artifactId>
  <version>1.0.5-SNAPSHOT</version>
</dependency>
```

### Build from Source

```bash
git clone https://github.com/kenandarabeh/sofizpay-sdk-java.git
cd sofizpay-sdk-java
./gradlew build
```

---

## 🚀 Quick Start

### Java

```java
import com.sofizpay.sdk.SofizPayStellarSDK;

public class QuickStart {
    public static void main(String[] args) {
        // isTestnet = false → connects to mainnet
        try (SofizPayStellarSDK sdk = new SofizPayStellarSDK(false)) {

            // 1. Check DZT balance
            SofizPayStellarSDK.BalanceResult balance = sdk.getBalance("YOUR_PUBLIC_KEY");
            if (balance.success) {
                System.out.println("💰 Balance: " + balance.balance + " DZT");
            }

            // 2. Send a DZT payment
            SofizPayStellarSDK.PaymentData data = new SofizPayStellarSDK.PaymentData();
            data.secret      = "YOUR_SECRET_KEY";
            data.destination = "RECIPIENT_PUBLIC_KEY";
            data.amount      = "100.0";
            data.memo        = "Invoice #1234";

            SofizPayStellarSDK.PaymentResult result = sdk.submit(data);

            if (result.success) {
                System.out.println("✅ Payment sent! TX: " + result.transactionId);
            } else {
                System.out.println("❌ Failed: " + result.message);
            }
        }
    }
}
```

### Kotlin

```kotlin
import com.sofizpay.sdk.SofizPayStellarSDK

fun main() {
    SofizPayStellarSDK(false).use { sdk ->  // false = mainnet

        // 1. Check DZT balance
        val balance = sdk.getBalance("YOUR_PUBLIC_KEY")
        if (balance.success) println("💰 Balance: ${balance.balance} DZT")

        // 2. Send a DZT payment
        val result = sdk.submit(SofizPayStellarSDK.PaymentData(
            secret      = "YOUR_SECRET_KEY",
            destination = "RECIPIENT_PUBLIC_KEY",
            amount      = "100.0",
            memo        = "Invoice #1234"
        ))

        if (result.success) println("✅ TX: ${result.transactionId}")
        else println("❌ Failed: ${result.message}")
    }
}
```

---

## 🔧 Core Methods

### `getBalance(String accountId)`

Returns the DZT balance for a Stellar account.

```java
BalanceResult balance = sdk.getBalance("GCAZI...YOUR_PUBLIC_KEY");
// balance.success → true/false
// balance.balance → "1500.0000000"
// balance.accountId → "GCAZI..."
// balance.message → "Balance retrieved successfully"
```

---

### `submit(PaymentData data)`

Submits a DZT payment to the Stellar network.

```java
PaymentData data = new PaymentData();
data.secret      = "SXXX...YOUR_SECRET_KEY";   // 56-char seed starting with 'S'
data.destination = "GXXX...RECIPIENT";          // Recipient's Stellar public key
data.amount      = "250.50";                    // Amount in DZT (as string)
data.memo        = "Order #5567";               // Optional (max 28 chars)

PaymentResult result = sdk.submit(data);
// result.success      → true/false
// result.transactionId → "abc123...hash"
// result.message      → "Payment submitted successfully"
```

---

### `getPublicKey(String secretKey)`

Derives the Stellar public key from a secret seed without a network call.

```java
PublicKeyResult result = sdk.getPublicKey("SXXX...SECRET");
if (result.success) {
    System.out.println("Public key: " + result.publicKey);
}
```

---

### `getTransactions(String accountId, Integer limit)`

Fetches **exhaustive transaction history** using the Stellar `/operations?join=transactions` endpoint. Captures the full 24-transaction parity set.

```java
TransactionHistoryResult history = sdk.getTransactions("YOUR_PUBLIC_KEY", 100);

for (TransactionInfo tx : history.transactions) {
    System.out.printf("[%s] %-16s — %s %s%n",
        tx.timestamp,
        tx.type.toUpperCase(),
        tx.amount,
        tx.asset_code != null ? tx.asset_code : "DZT"
    );
}
```

**`TransactionInfo` fields:**

| Field | Type | Description |
|-------|------|-------------|
| `id` | `String` | Transaction hash |
| `hash` | `String` | Transaction hash |
| `type` | `String` | `sent` / `received` / `trustline` / `account_created` |
| `amount` | `String` | Transferred amount |
| `from` | `String` | Sender's public key |
| `to` | `String` | Recipient's public key |
| `asset_code` | `String` | `DZT` or `XLM` |
| `memo` | `String` | Transaction memo |
| `created_at` | `String` | ISO 8601 timestamp |
| `successful` | `boolean` | Whether the transaction succeeded |

---

### `searchTransactionsByMemo(String accountId, String memo, int limit)`

Finds transactions matching a specific memo string.

```java
SearchTransactionsResult results = sdk.searchTransactionsByMemo(
    "YOUR_PUBLIC_KEY", "Order #12345", 10
);

System.out.println("Found: " + results.totalFound + " transactions");
```

---

### `getTransactionByHash(String hash)`

Retrieves a specific transaction by its hash.

```java
TransactionByHashResult result = sdk.getTransactionByHash("abc123...hash");
if (result.found) {
    System.out.println("Amount: " + result.transaction.amount);
} else {
    System.out.println("Transaction not found");
}
```

---

## 📚 API Reference

### Full Method Table

| Method | Parameters | Returns | Description |
|--------|-----------|---------|-------------|
| `submit(data)` | `PaymentData` | `PaymentResult` | Submit DZT payment |
| `getBalance(accountId)` | `String` | `BalanceResult` | Get DZT balance |
| `getPublicKey(secretKey)` | `String` | `PublicKeyResult` | Derive public key from secret |
| `getTransactions(accountId, limit)` | `String, Integer` | `TransactionHistoryResult` | Full transaction history |
| `getTransactionByHash(hash)` | `String` | `TransactionByHashResult` | Find specific transaction |
| `searchTransactionsByMemo(accountId, memo, limit)` | `String, String, int` | `SearchTransactionsResult` | Search by memo |
| `startTransactionStream(accountId, callback)` | `String, TransactionCallback` | `StreamResult` | Start real-time monitoring |
| `stopTransactionStream(accountId)` | `String` | `StreamResult` | Stop monitoring |
| `getStreamStatus(accountId)` | `String` | `StreamStatusResult` | Check stream status |
| `makeCIBTransaction(data)` | `CIBTransactionData` | `CIBTransactionResult` | Create bank payment link |
| `checkCIBStatus(orderId)` | `String` | `ServiceResult` | Check CIB status |
| `rechargePhone(data)` | `Map<String, Object>` | `ServiceResult` | Phone recharge |
| `rechargeInternet(data)` | `Map<String, Object>` | `ServiceResult` | Internet recharge |
| `rechargeGame(data)` | `Map<String, Object>` | `ServiceResult` | Game top-up |
| `payBill(data)` | `Map<String, Object>` | `ServiceResult` | Bill payment |
| `getProducts(encryptedSk)` | `String` | `ServiceResult` | List available services |
| `getOperationHistory(encSk, limit, offset)` | `String, int, int` | `ServiceResult` | Mission history |
| `getOperationDetails(operationId, encSk)` | `String, String` | `ServiceResult` | Single operation details |
| `verifySignature(message, signatureUrlSafe)` | `String, String` | `boolean` | Validate RSA webhook |
| `createAccount()` | — | `AccountCreationResult` | Generate new keypair |
| `fundAccountFromFaucet(accountId)` | `String` | `FundResult` | Fund via testnet faucet |
| `close()` | — | `void` | Release all resources |

---

## 📱 Digital Services (Missions)

Mission APIs let your users spend DZT on real-world digital services. All Mission calls require the user's `encrypted_sk` — not the raw secret key.

### Phone Recharge

```java
Map<String, Object> data = new HashMap<>();
data.put("encrypted_sk", "USER_ENCRYPTED_SECRET_KEY");
data.put("phone",        "0661000000");
data.put("operator",     "mobilis");   // "mobilis" | "djezzy" | "ooredoo"
data.put("amount",       100);
data.put("offer",        "pix");       // Offer type from getProducts()

ServiceResult result = sdk.rechargePhone(data);
if (result.success) {
    System.out.println("✅ Phone recharged!");
}
```

### Kotlin Phone Recharge

```kotlin
val data = mapOf(
    "encrypted_sk" to "USER_ENCRYPTED_SECRET_KEY",
    "phone"        to "0661000000",
    "operator"     to "mobilis",
    "amount"       to 100,
    "offer"        to "pix"
)

val result = sdk.rechargePhone(data)
if (result.success) println("✅ Recharged!")
```

### Internet Recharge (Idoom 4G)

```java
Map<String, Object> data = new HashMap<>();
data.put("encrypted_sk", "USER_ENCRYPTED_SECRET_KEY");
data.put("phone",        "0661000000");
data.put("amount",       200);
data.put("offer",        "idoom_1gb");

ServiceResult result = sdk.rechargeInternet(data);
```

### Game Top-up (FreeFire, PUBG)

```java
Map<String, Object> data = new HashMap<>();
data.put("encrypted_sk", "USER_ENCRYPTED_SECRET_KEY");
data.put("game",         "freefire");
data.put("player_id",    "123456789");
data.put("amount",       500);

ServiceResult result = sdk.rechargeGame(data);
```

### Get Available Products

```java
ServiceResult products = sdk.getProducts("USER_ENCRYPTED_SK");
if (products.success) {
    System.out.println("Products: " + products.data);
}
```

### Operation History & Details

```java
// Last 10 operations
ServiceResult history = sdk.getOperationHistory("USER_ENCRYPTED_SK", 10, 0);

// Single operation details
ServiceResult details = sdk.getOperationDetails("OPERATION_ID", "USER_ENCRYPTED_SK");
```

---

## 🏦 Bank Integration (CIB)

Generate a Dahabia/CIB bank payment link for your customers.

```java
CIBTransactionData cibData = new CIBTransactionData();
cibData.account    = "YOUR_STELLAR_PUBLIC_KEY";   // Your SofizPay account
cibData.amount     = "2500";                       // Amount in DZT
cibData.full_name  = "Ahmed Benali";
cibData.phone      = "0661234567";
cibData.email      = "ahmed@example.com";
cibData.memo       = "Order #789";                 // Optional
cibData.return_url = "https://yoursite.com/callback"; // Optional
cibData.redirect   = false;

CIBTransactionResult result = sdk.makeCIBTransaction(cibData);

if (result.success && result.data != null) {
    String paymentUrl = (String) result.data.get("payment_url");
    System.out.println("Redirect customer to: " + paymentUrl);
}
```

### Kotlin CIB Example

```kotlin
val cibData = SofizPayStellarSDK.CIBTransactionData().apply {
    account    = "YOUR_STELLAR_PUBLIC_KEY"
    amount     = "2500"
    full_name  = "Ahmed Benali"
    phone      = "0661234567"
    email      = "ahmed@example.com"
    memo       = "Order #789"
    return_url = "https://yoursite.com/callback"
    redirect   = false
}

val result = sdk.makeCIBTransaction(cibData)
```

### Check CIB Status

```java
ServiceResult status = sdk.checkCIBStatus("ORDER_NUMBER");
if (status.success) {
    System.out.println("Payment status: " + ((Map<?,?>) status.data).get("status"));
}
```

---

## 🔴 Real-time Transaction Monitoring

Monitor an account for new transactions using scheduled polling (every 5 seconds by default).

### Java Callback

```java
TransactionCallback callback = new TransactionCallback() {
    @Override
    public void onNewTransaction(TransactionInfo tx) {
        if ("received".equals(tx.type)) {
            System.out.println("💸 Received " + tx.amount + " DZT from " + tx.from);
        }
    }
};

// Start monitoring
StreamResult startResult = sdk.startTransactionStream("YOUR_PUBLIC_KEY", callback);
System.out.println("Stream started: " + startResult.success);

// Check status
StreamStatusResult status = sdk.getStreamStatus("YOUR_PUBLIC_KEY");
System.out.println("Active: " + status.active);

// Stop monitoring
sdk.stopTransactionStream("YOUR_PUBLIC_KEY");
```

### Kotlin Lambda

```kotlin
val startResult = sdk.startTransactionStream("YOUR_PUBLIC_KEY") { tx ->
    when (tx.type) {
        "received" -> println("💸 Received ${tx.amount} DZT")
        "sent"     -> println("📤 Sent ${tx.amount} DZT")
    }
}
```

---

## 🔒 Webhook Signature Verification

Verify that incoming SofizPay webhook events are authentic using RSA-SHA256.

```java
// Spring Boot webhook handler
@PostMapping("/webhook/sofizpay")
public ResponseEntity<?> sofizpayWebhook(@RequestBody Map<String, String> payload) {
    String message      = payload.get("message");
    String signatureB64 = payload.get("signature_url_safe");

    boolean isValid = sdk.verifySignature(message, signatureB64);

    if (!isValid) {
        return ResponseEntity.status(400).body(Map.of("error", "Invalid signature"));
    }

    // ✅ Process the verified payment event
    System.out.println("Confirmed payment: " + message);
    return ResponseEntity.ok(Map.of("status", "received"));
}
```

### Kotlin Spring Boot

```kotlin
@PostMapping("/webhook/sofizpay")
fun webhook(@RequestBody payload: Map<String, String>): ResponseEntity<*> {
    val isValid = sdk.verifySignature(
        payload["message"] ?: "",
        payload["signature_url_safe"] ?: ""
    )

    return if (isValid) ResponseEntity.ok(mapOf("status" to "received"))
    else ResponseEntity.badRequest().body(mapOf("error" to "Invalid signature"))
}
```

---

## 📤 Response Format

All methods return typed result objects. The base structure includes `success` and `message`:

```java
// All result objects share these fields:
result.success  // boolean — true on success
result.message  // String  — human-readable status message

// Payment-specific additions:
result.transactionId  // String — Stellar transaction hash

// Balance-specific:
result.balance  // String — current DZT balance

// Transaction history:
result.transactions  // List<TransactionInfo>
```

Always check `result.success` before accessing specific fields:

```java
PaymentResult result = sdk.submit(data);
if (result.success) {
    logPayment(result.transactionId);
} else {
    log.error("Payment failed: {}", result.message);
}
```

---

## ⚠️ Error Handling

The SDK captures all exceptions and returns them as `success: false` with a descriptive `message`.

```java
PaymentResult result = sdk.submit(invalidData);

if (!result.success) {
    String msg = result.message;

    if (msg.contains("Secret key is required")) {
        System.err.println("❌ No secret key provided.");
    } else if (msg.contains("Bad request")) {
        System.err.println("❌ Check destination address format.");
    } else if (msg.contains("Network error")) {
        System.err.println("❌ Network unreachable — retry later.");
    } else {
        System.err.println("❌ Unexpected error: " + msg);
    }
}
```

**Common error messages:**

| Error | Cause |
|-------|-------|
| `Secret key is required.` | Empty `data.secret` |
| `Destination address is required.` | Empty `data.destination` |
| `Amount is required.` | Empty `data.amount` |
| `Bad request: ...` | Invalid destination or insufficient balance |
| `Network error: ...` | Connectivity issue with Stellar Horizon |
| `Error extracting public key: ...` | Malformed secret key format |

---

## 🛡️ Security Best Practices

| Rule | Why |
|------|-----|
| ❌ Never hardcode secret keys | Source code may be committed or deployed |
| ✅ Use environment variables | `System.getenv("SOFIZPAY_SECRET")` |
| ✅ Use try-with-resources | Ensures `sdk.close()` is always called |
| ✅ Verify webhook signatures | Prevents forged payment notifications |
| ✅ Use `encrypted_sk` for Missions | Protects the raw secret key |

```java
// ✅ Correct — from environment
PaymentData data = new PaymentData();
data.secret = System.getenv("SOFIZPAY_SECRET_KEY");

try (SofizPayStellarSDK sdk = new SofizPayStellarSDK(false)) {
    PaymentResult result = sdk.submit(data);
}

// ❌ Never do this
data.secret = "SXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXX";
```

---

## 🔄 Java vs Kotlin

Both styles are fully supported with identical functionality.

### Java (verbose, explicit)

```java
PaymentData data = new PaymentData();
data.secret      = System.getenv("SOFIZPAY_SECRET");
data.destination = "GXXX...";
data.amount      = "100";
data.memo        = "Payment";

PaymentResult result = sdk.submit(data);
```

### Kotlin (concise, idiomatic)

```kotlin
val result = sdk.submit(PaymentData(
    secret      = System.getenv("SOFIZPAY_SECRET") ?: "",
    destination = "GXXX...",
    amount      = "100",
    memo        = "Payment"
))
```

---

## 💡 Use Cases

### Spring Boot Payment Service

```java
@Service
public class PaymentService {
    private final SofizPayStellarSDK sdk = new SofizPayStellarSDK(false);

    public PaymentResult processPayment(String destination, String amount, String orderId) {
        PaymentData data = new PaymentData();
        data.secret      = System.getenv("SOFIZPAY_SECRET_KEY");
        data.destination = destination;
        data.amount      = amount;
        data.memo        = "Order #" + orderId;

        return sdk.submit(data);
    }

    @PreDestroy
    public void onShutdown() {
        sdk.close();
    }
}
```

### Transaction Analytics Report

```java
public void generateReport(String accountId) {
    TransactionHistoryResult history = sdk.getTransactions(accountId, 200);

    double totalReceived = 0, totalSent = 0;
    for (TransactionInfo tx : history.transactions) {
        double amount = Double.parseDouble(tx.amount);
        if ("received".equals(tx.type)) totalReceived += amount;
        else if ("sent".equals(tx.type)) totalSent += amount;
    }

    System.out.printf("📊 Total Received: %.4f DZT%n", totalReceived);
    System.out.printf("📊 Total Sent:     %.4f DZT%n", totalSent);
    System.out.printf("📊 Net Flow:       %.4f DZT%n", totalReceived - totalSent);
}
```

---

## 📞 Support

- 🌐 **Website**: [SofizPay.com](https://sofizpay.com)
- 📚 **Full Docs**: [GitHub Repository](https://github.com/kenandarabeh/sofizpay-sdk-java#readme)
- 🐛 **Bug Reports**: [Open an Issue](https://github.com/kenandarabeh/sofizpay-sdk-java/issues)
- 💬 **Discussions**: [Community Forum](https://github.com/kenandarabeh/sofizpay-sdk-java/discussions)

---

## License

MIT © [SofizPay Team](https://github.com/kenandarabeh)

---

**Built with ❤️ for Java & Kotlin developers | Version `1.0.5`**
