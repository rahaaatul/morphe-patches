package app.template.patches.swapify.premium

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.bytecodePatch
import app.template.patches.shared.Constants
import app.template.patches.shared.returnEarly

@Suppress("unused")
val addCreditsPatch = bytecodePatch(
    name = "Add 10,000 Credits",
    description = "Sets credits to 10,000 in Swapify.",
) {
    compatibleWith(Constants.SWAPFY_COMPATIBILITY)

    execute {
        // pjg.b() — force credits to 10,000 (0x2710)
        PjgCreditsFingerprint.method.apply {
            clearBody()
            addInstructions(0, "const v0, 0x2710\nreturn v0")
        }
    }
}
