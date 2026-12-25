package app.template.patches.swapify.premium

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.template.patches.shared.Constants
import app.template.patches.shared.returnEarly

fun MutableMethod.clearBody() {
    val impl = implementation ?: return
    val instructions = impl.instructions.toList()
    instructions.forEach { impl.removeInstruction(0) }
    try {
        val field = impl.javaClass.getDeclaredField("tryBlocks")
        field.isAccessible = true
        @Suppress("UNCHECKED_CAST")
        (field.get(impl) as? MutableList<*>)?.clear()
    } catch (e: Exception) {}
}

@Suppress("unused")
val swapifyPremiumPatch = bytecodePatch(
    name = "Unlock Premium + 10000 Credits + Bypass Pairip",
    description = "Unlocks all premium features, sets credits to 10000, and bypasses Pairip license check in Swapify.",
) {
    compatibleWith(Constants.SWAPFY_COMPATIBILITY)

    execute {
        // Target 1: gf3.f() — force premium check to always return true
        SwapifyPremiumFingerprint.method.returnEarly(true)

        // Target 2: pjg.b() — force credits to 10000
        PjgCreditsFingerprint.method.apply {
            clearBody()
            addInstructions(0, "const v0, 0x2710\nreturn v0")
        }

        // Target 3: pjg.d() — force has-active-premium-subscription to true
        // This fixes the face-swap-video upsell (ff5.smali reads pjg.d()) and paywall screen
        PjgPremiumFlagFingerprint.method.returnEarly(true)

        // Target 4: q3c.e() — force non-null generation expiration Long
        Q3cExpirationFingerprint.method.apply {
            clearBody()
            addInstructions(
                0,
                "new-instance v0, Ljava/lang/Long;\n" +
                "const-wide/16 v1, 0x0\n" +
                "invoke-direct {v0, v1, v2}, Ljava/lang/Long;-><init>(J)V\n" +
                "return-object v0"
            )
        }

        // Target 5: q3c.b() — force w=true (premium flag)
        PairipPremiumFlagFingerprint.method.apply {
            clearBody()
            addInstructions(
                0,
                "const/4 v0, 0x1\n" +
                "iput-boolean v0, p0, Lq3c;->w:Z\n" +
                "return-void"
            )
        }

        // Target 6: Pairip LicenseClient.checkLicense — bypass entirely
        PairipLicenseCheckFingerprint.method.apply {
            clearBody()
            addInstructions(0, "return-void")
        }
    }
}
