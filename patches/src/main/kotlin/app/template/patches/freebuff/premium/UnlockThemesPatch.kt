package app.template.patches.freebuff.premium

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import com.android.tools.smali.dexlib2.Opcode
import app.template.patches.shared.Constants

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
val unlockThemesPatch = bytecodePatch(
    name = "Unlock Themes",
    description = "Unlocks all themes and bypasses Pairip license check and account appearance save in Freebuff.",
    default = false,
) {
    compatibleWith(Constants.FREEBUFF_COMPATIBILITY)

    execute {
        // Target 1: ThemeGate.open(ZZILjava/lang/String;)Z — force all themes unlocked
        ThemeGateOpenFingerprint.method.apply {
            clearBody()
            addInstructions(0, "const/4 p1, 0x1")
            addInstructions(1, "return p1")
        }

        // Target 2: LicenseClient.checkLicense(Context)V — bypass Pairip license check
        PairipLicenseCheckFingerprint.method.apply {
            clearBody()
            addInstructions(0, "return-void")
        }

        // Target 3: FBAppearance.select(Ljava/lang/String;)V — local-only theme update, NO account save
        // Rebuild the body from scratch to avoid VerifyError type conflicts on v1.
        // Equivalent to the original `:cond_5c` path (lines 1846-1857 of original smali):
        //   v0 = current FBThemeSelection (from state.getValue + check-cast)
        //   copy$default(v0, p1, null, 2, null) -> new selection with id=p1
        //   update(newSelection)
        //   return-void
        // Skips: days()/canSelect()/account.select()/server save entirely.
        FBAppearanceSelectFingerprint.method.apply {
            clearBody()
            addInstructions(0, "iget-object v0, p0, Lcom/freebuff/freebuff/ui/theme/FBAppearance;->state:Lkotlinx/coroutines/flow/MutableStateFlow;")
            addInstructions(1, "invoke-interface {v0}, Lkotlinx/coroutines/flow/MutableStateFlow;->getValue()Ljava/lang/Object;")
            addInstructions(2, "move-result-object v0")
            addInstructions(3, "check-cast v0, Lcom/freebuff/freebuff/ui/theme/FBThemeSelection;")
            addInstructions(4, "const/4 v1, 0x2")           // flags = 2 (preserve other fields)
            addInstructions(5, "const/4 v2, 0x0")           // unnamed param (null placeholder)
            addInstructions(6, "invoke-static {v0, p1, v2, v1, v2}, Lcom/freebuff/freebuff/ui/theme/FBThemeSelection;->copy\$default(Lcom/freebuff/freebuff/ui/theme/FBThemeSelection;Ljava/lang/String;Ljava/util/List;ILjava/lang/Object;)Lcom/freebuff/freebuff/ui/theme/FBThemeSelection;")
            addInstructions(7, "move-result-object p1")     // p1 = new FBThemeSelection
            addInstructions(8, "invoke-direct {p0, p1}, Lcom/freebuff/freebuff/ui/theme/FBAppearance;->update(Lcom/freebuff/freebuff/ui/theme/FBThemeSelection;)V")
            addInstructions(9, "return-void")
        }

        // Target 4: AccountAppearance.edit(...)V — skip server save coroutine
        AccountAppearanceEditFingerprint.method.apply {
            clearBody()
            addInstructions(0, "return-void")
        }

        // Target 5: bindAccount$lambda$7 — no-op the AccountAppearance answer callback
        // so the stale server answer (Streak Fire) never overwrites the locally-selected theme.
        // Without this, WorkspaceAppearancePanel's refreshAccount() -> AccountAppearance.refresh
        // -> emits stale answer -> lambda$7 -> state.setValue(Streak Fire) reverts the selection.
        // NOTE: return type is kotlin.Unit (not void), so body must be: sget-object p0, Unit.INSTANCE; return-object p0
        BindAccountLambda7Fingerprint.method.apply {
            clearBody()
            addInstructions(0, "sget-object p0, Lkotlin/Unit;->INSTANCE:Lkotlin/Unit;")
            addInstructions(1, "return-object p0")
        }

        // Target 6: accountAnswer() — change const-string from "nativeAppearance.account.v1"
        // to "nativeAppearance.v1" so it reads the MAIN key instead of the stale account copy.
        // We replace only the const-string instruction (preserving null-handling and
        // recover$app/access$usable logic) because addInstructions can't handle labels/branches.
        val method = AccountAnswerFingerprint.method
        for (i in method.instructions.indices) {
            val instr = method.instructions[i]
            if (instr.opcode == Opcode.CONST_STRING) {
                method.replaceInstruction(i, "const-string v1, \"nativeAppearance.v1\"")
                break
            }
        }
    }
}
