---
name: android-play-billing
description: "Use when implementing in-app products or subscriptions with the Google Play Billing Library, including connection, product queries, purchase flow, acknowledgment, consumption, restore, and server verification."
category: integrations
risk: low
source: community
date_added: "2026-12-07"
metadata:
  triggers:
    - "@play-billing"
    - "billing-client"
    - "in-app-purchase"
    - "subscriptions"
    - "acknowledge-purchase"
---

# Android Play Billing Excellence 💳

Patterns for selling digital goods in Android apps through Google Play. Entitlements must be granted only after a purchase is verified and acknowledged, and the flow must survive process death and offline use.

## ⚡ When to Use

- **Setup**: Adding the billing client and connecting to Play.
- **Catalog**: Querying products and subscription offers.
- **Purchase**: Launching the purchase sheet and handling the result.
- **Post-purchase**: Acknowledging, consuming, and restoring purchases.
- **Upgrades**: Moving from an older Play Billing version. Use the `play-billing-library-version-upgrade` skill for the migration steps.

## 🏗️ Core Rules / Pillars

### 1. Connection

- **Dependency**: `com.android.billingclient:billing`. Use the latest stable version in your version catalog. Major versions change signatures and `compileSdk` requirements: PBL 7 and 8 need `compileSdk` 34 or higher, and PBL 9 needs `compileSdk` 35 or higher. Read the release notes for the version you pin.
- **Pattern**: Create one `BillingClient` per app or per screen owner. Call `startConnection` and retry on `onBillingServiceDisconnected` with backoff.
- **Anti-Pattern**: NEVER call `launchBillingFlow` or `queryProductDetails` before `onBillingSetupFinished` reports `OK`.
- **Implementation**:
  ```kotlin
  val billingClient = BillingClient.newBuilder(context)
      .setListener(purchasesUpdatedListener)
      .enablePendingPurchases(PendingPurchasesParams.newBuilder().enableOneTimeProducts().build())
      .build()

  billingClient.startConnection(object : BillingClientStateListener {
      override fun onBillingSetupFinished(result: BillingResult) {
          if (result.responseCode == BillingClient.BillingResponseCode.OK) {
              // safe to query products and purchases
          }
      }
      override fun onBillingServiceDisconnected() {
          // reconnect with backoff; don't reconnect in a tight loop
      }
  })
  ```

### 2. Product Catalog

- **Pattern**: Query `ProductDetails` for each product ID, using `ProductType.INAPP` for one-time products and `ProductType.SUBS` for subscriptions.
- **Anti-Pattern**: NEVER hardcode prices. Display `formattedPrice` from `ProductDetails`, since it is localized.
- **Guiderail**: For subscriptions, read `subscriptionOfferDetails` and pick an `offerToken`. Each base plan and offer has its own token.

### 3. Purchase Flow

- **Pattern**: Build `BillingFlowParams` from the `ProductDetails` and the offer token for subscriptions, then call `launchBillingFlow` on the foreground `Activity`.
- **Anti-Pattern**: NEVER grant access inside the launch call. Grant it only after `onPurchasesUpdated` reports `PURCHASED` and the purchase is verified.
- **Rule**: In `onPurchasesUpdated`, handle `USER_CANCELED` quietly. On `ITEM_ALREADY_OWNED`, run a restore query instead of showing an error.

### 4. Acknowledge and Consume

- **Pattern**: Acknowledge every non-consumable and subscription purchase within 3 days of purchase, or Play refunds it automatically. Consume consumable products so the user can buy them again.
- **Anti-Pattern**: NEVER consume a non-consumable product. NEVER skip acknowledgment because the entitlement already shows as granted locally.
- **Implementation**:
  ```kotlin
  if (purchase.purchaseState == Purchase.PurchaseState.PURCHASED && !purchase.isAcknowledged) {
      billingClient.acknowledgePurchase(
          AcknowledgePurchaseParams.newBuilder().setPurchaseToken(purchase.purchaseToken).build()
      ) { result -> /* log failures and retry on next launch */ }
  }
  ```
- **Rule**: `PENDING` purchases (e.g., cash payment) must not grant access. Wait for the next update with `PURCHASED`.

### 5. Restore and Reconciliation

- **Pattern**: Query active purchases on each app start with `queryPurchasesAsync(QueryPurchasesParams)`, once for `ProductType.INAPP` and once for `ProductType.SUBS`. Use this to restore entitlements after reinstall or on a new device.
- **Anti-Pattern**: NEVER treat the local database as the only source of entitlement. Reconcile it against Play on start.

### 6. Server Verification

- **Pattern**: Verify purchases on your backend with the Google Play Developer API (`purchases.products.get` or `purchases.subscriptionsv2.get`) before unlocking server-side features. Use Real-time Developer Notifications (Pub/Sub) to learn about renewals, cancellations, and refunds.
- **Anti-Pattern**: NEVER trust the client's `Purchase` JSON alone for paid features. It can be spoofed on a rooted device.

## 🚧 Critical Anti-Hallucination Guards

- **Trap**: `BillingClient.ProductType` is a string constant. Use `BillingClient.ProductType.INAPP` or `SUBS`, not a Boolean or your own enum.
- **Trap**: `Purchase.getPurchaseState()` returns an `Int`. Compare it with `Purchase.PurchaseState.PURCHASED`, not a string.
- **Trap**: A cached `Purchase` can be stale. Refunds and cancellations show up in `queryPurchasesAsync`, so re-query before acknowledging or consuming an old purchase.
- **Trap**: Billing does not work on emulators without Google Play. Test on a device with Play Store, using a license tester account.

## 🧪 Verification

- Test with the license tester account and test payment methods in Play Console. Use a closed testing track for subscriptions.
- Test cancellation, pending purchases, and process death during purchase.
- Test restore by reinstalling the app and signing in with the same account.

## 🔗 Related Resources

- [Play Billing Library overview](https://developer.android.com/google/play/billing)
- [Clean Architecture Skill](../android-clean-architecture/SKILL.md)
