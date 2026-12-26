package app.template.patches.swapify.premium

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.template.patches.shared.Constants
import app.template.patches.shared.returnEarly
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction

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
    name = "Unlock Premium + 10000 Credits + Bypass Pairip + Remove Continue Screens",
    description = "Unlocks all premium features, sets credits to 10000, bypasses Pairip license check, and removes post-login continue screens in Swapify.",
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
        // Fixes face-swap-video upsell and paywall screen
        PjgPremiumFlagFingerprint.method.returnEarly(true)

        // Target 4: of5.a() — prevent crash when d() returns true but premium types list is empty
        // Clear body and return qf5.c (not licensed, safe default)
        Of5ACrashFixFingerprint.method.apply {
            clearBody()
            addInstructions(0, "sget-object v0, Lqf5;->c:Lqf5;\nreturn-object v0")
        }

        // Target 5: ff5.u() — force isShowBluredImage = false (belt-and-suspenders for face swap)
        Ff5IsShowBluredImageFingerprint.method.apply {
            val impl = implementation ?: return@apply
            val instructions: List<Instruction> = impl.instructions.toList()
            val moveIdx = instructions.indexOfFirst { instr ->
                instr.opcode == Opcode.MOVE &&
                    instr is TwoRegisterInstruction &&
                    (instr as TwoRegisterInstruction).registerA == 10 &&
                    (instr as TwoRegisterInstruction).registerB == 4
            }
            if (moveIdx >= 0) {
                impl.removeInstruction(moveIdx)
                addInstructions(moveIdx, "const/4 v10, 0x0")
            }
        }

        // Target 6: q3c.e() — force non-null generation expiration Long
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

        // Target 7: q3c.b() — force w=true (premium flag)
        PairipPremiumFlagFingerprint.method.apply {
            clearBody()
            addInstructions(
                0,
                "const/4 v0, 0x1\n" +
                "iput-boolean v0, p0, Lq3c;->w:Z\n" +
                "return-void"
            )
        }

        // Target 8: Pairip LicenseClient.checkLicense — bypass entirely
        PairipLicenseCheckFingerprint.method.apply {
            clearBody()
            addInstructions(0, "return-void")
        }

        // Target 9: b99.u() — force skip onboarding (remove 4 continue screens after login)
        // Replaces "move-result v3" (result of getBoolean("IS_ONBOARDING_PASSED"))
        // with "const/4 v3, 0x1" — forces IS_ONBOARDING_PASSED = true,
        // so the subsequent "if-eqz v3, :cond_4c" never jumps → onboarding always skipped
        B99OnboardingSkipFingerprint.method.apply {
            val impl = implementation ?: return@apply
            val allInstructions = impl.instructions.toList()
            
            // Find the first MOVE_RESULT instruction (line 329: move-result v3 after getBoolean)
            val moveResultIdx = allInstructions.withIndex().firstOrNull { it.value.opcode == Opcode.MOVE_RESULT }?.index
            if (moveResultIdx != null) {
                impl.removeInstruction(moveResultIdx)
                addInstructions(moveResultIdx, "const/4 v3, 0x1")
            }
        }
    }
}
