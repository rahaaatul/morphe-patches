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
val unlockPremiumPatch = bytecodePatch(
    name = "Unlock Premium",
    description = "Unlocks all premium features in Swapify.",
) {
    compatibleWith(Constants.SWAPFY_COMPATIBILITY)

    execute {
        // gf3.f() — force RevenueCat premium check to always return true
        SwapifyPremiumFingerprint.method.returnEarly(true)

        // pjg.d() — force has-active-premium-subscription to true
        PjgPremiumFlagFingerprint.method.returnEarly(true)

        // of5.a() — prevent crash when d() returns true but premium types list is empty
        Of5ACrashFixFingerprint.method.apply {
            clearBody()
            addInstructions(0, "sget-object v0, Lqf5;->c:Lqf5;\nreturn-object v0")
        }

        // ff5.u() — force isShowBluredImage = false (face-swap-video upsell)
        Ff5IsShowBluredImageFingerprint.method.apply {
            val impl = implementation ?: return@apply
            val instructions: List<com.android.tools.smali.dexlib2.iface.instruction.Instruction> = impl.instructions.toList()
            val moveIdx = instructions.indexOfFirst { instr ->
                instr.opcode == com.android.tools.smali.dexlib2.Opcode.MOVE &&
                    instr is com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction &&
                    (instr as com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction).registerA == 10 &&
                    (instr as com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction).registerB == 4
            }
            if (moveIdx >= 0) {
                impl.removeInstruction(moveIdx)
                addInstructions(moveIdx, "const/4 v10, 0x0")
            }
        }

        // q3c.e() — force non-null generation expiration Long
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

        // q3c.b() — force w=true (premium flag)
        PairipPremiumFlagFingerprint.method.apply {
            clearBody()
            addInstructions(
                0,
                "const/4 v0, 0x1\n" +
                "iput-boolean v0, p0, Lq3c;->w:Z\n" +
                "return-void"
            )
        }

        // Pairip LicenseClient.checkLicense — bypass entirely
        PairipLicenseCheckFingerprint.method.apply {
            clearBody()
            addInstructions(0, "return-void")
        }
    }
}
