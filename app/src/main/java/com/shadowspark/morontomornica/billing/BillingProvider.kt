package com.shadowspark.morontomornica.billing

enum class ProPlanId(val key: String) {
  MONTHLY("monthly"),
  LIFETIME("lifetime"),
  ;

  companion object {
    fun fromKey(raw: String?): ProPlanId? =
      entries.find { it.key == raw }
  }
}

data class BillingRestoreResult(
  val restored: Boolean,
  val activePlan: ProPlanId?,
  val message: String,
)

/**
 * Pro is not on sale yet (no prices, no purchase flow, no Play Billing). The only entry point is a
 * restore check that can never unlock anything. Real Play Billing plus server-side receipt
 * verification must be added, with its own review, before any purchase path exists.
 */
interface BillingProvider {
  val providerName: String
  fun restorePurchases(storedPlan: ProPlanId?): BillingRestoreResult
}

class ComingSoonBillingProvider : BillingProvider {
  override val providerName: String = "Pro coming soon (no billing connected)"

  override fun restorePurchases(storedPlan: ProPlanId?): BillingRestoreResult =
    BillingRestoreResult(
      restored = false,
      activePlan = null,
      message = "Restoring Pro is coming soon.",
    )
}

val morontoBillingProvider: BillingProvider = ComingSoonBillingProvider()
