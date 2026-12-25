package app.template.patches.batteryguru.premium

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
val batteryGuruPremiumPatch = bytecodePatch(
    name = "Unlock Premium",
    description = "Unlocks all premium features in Battery Guru.",
) {
    compatibleWith(Constants.BATTERYGURU_COMPATIBILITY)

    execute {
        IsPremiumFingerprint.method.returnEarly(true)
        IsSubscriptionActiveFingerprint.method.returnEarly(true)
        StorePremiumFlagFingerprint.method.apply {
            clearBody()
            addInstructions(
                0,
                "iget-object v0, p0, Lz76;->p:Lga5;\n" +
                "sget-object v1, Ljava/lang/Boolean;->TRUE:Ljava/lang/Boolean;\n" +
                "invoke-virtual {v0, v1}, Lga5;->g(Ljava/lang/Object;)V\n" +
                "return-void"
            )
        }
    }
}
