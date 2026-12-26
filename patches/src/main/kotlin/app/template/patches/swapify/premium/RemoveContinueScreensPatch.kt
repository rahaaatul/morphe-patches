package app.template.patches.swapify.premium

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.bytecodePatch
import app.template.patches.shared.Constants
import app.template.patches.shared.returnEarly

@Suppress("unused")
val removeContinueScreensPatch = bytecodePatch(
    name = "Remove After Login",
    description = "Removes post-login continue screens (onboarding bypass) in Swapify.",
) {
    compatibleWith(Constants.SWAPFY_COMPATIBILITY)

    execute {
        // b99.u() — force skip onboarding (remove 4 continue screens after login)
        // Replaces move-result v3 (result of getBoolean("IS_ONBOARDING_PASSED"))
        // with const/4 v3, 0x1 — forces IS_ONBOARDING_PASSED = true,
        // so the subsequent if-eqz never jumps → onboarding always skipped
        B99OnboardingSkipFingerprint.method.apply {
            val impl = implementation ?: return@apply
            val allInstructions = impl.instructions.toList()
            
            // Find the first MOVE_RESULT instruction (line 329: move-result v3 after getBoolean)
            val moveResultIdx = allInstructions.withIndex().firstOrNull { it.value.opcode == com.android.tools.smali.dexlib2.Opcode.MOVE_RESULT }?.index
            if (moveResultIdx != null) {
                impl.removeInstruction(moveResultIdx)
                addInstructions(moveResultIdx, "const/4 v3, 0x1")
            }
        }
    }
}
