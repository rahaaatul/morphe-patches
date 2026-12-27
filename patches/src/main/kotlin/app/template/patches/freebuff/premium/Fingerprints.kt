package app.template.patches.freebuff.premium

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.methodCall
import app.morphe.patcher.opcode
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode

@Suppress("unused")
object ThemeGateOpenFingerprint : Fingerprint(
    returnType = "Z",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    parameters = listOf("Z", "Z", "I", "Ljava/lang/String;"),
    filters = listOf(
        opcode(Opcode.SGET_OBJECT),
        opcode(Opcode.INVOKE_VIRTUAL),
        opcode(Opcode.AGET),
        opcode(Opcode.IF_EQ),
        opcode(Opcode.RETURN),
    ),
)

@Suppress("unused")
object PairipLicenseCheckFingerprint : Fingerprint(
    definingClass = "Lcom/pairip/licensecheck/LicenseClient;",
    name = "checkLicense",
    returnType = "V",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC),
    parameters = listOf("Landroid/content/Context;"),
    filters = listOf(
        opcode(Opcode.IF_NEZ),
        opcode(Opcode.INVOKE_STATIC),
        opcode(Opcode.SGET_OBJECT),
        opcode(Opcode.INVOKE_INTERFACE),
        opcode(Opcode.RETURN_VOID),
    ),
)

@Suppress("unused")
object FBAppearanceSelectFingerprint : Fingerprint(
    returnType = "V",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    parameters = listOf("Ljava/lang/String;"),
    filters = listOf(
        methodCall(
            definingClass = "Lcom/freebuff/freebuff/ui/theme/FBStreakFire;",
            name = "days",
            returnType = "Ljava/lang/Integer;",
        ),
        methodCall(name = "canSelect", returnType = "Z"),
        fieldAccess(
            opcode = Opcode.IGET_OBJECT,
            definingClass = "Lcom/freebuff/freebuff/ui/theme/FBAppearance;",
            name = "account",
        ),
        methodCall(
            definingClass = "Lcom/freebuff/freebuff/ui/theme/AccountAppearance;",
            name = "select",
            returnType = "V",
        ),
    ),
)

@Suppress("unused")
object AccountAppearanceEditFingerprint : Fingerprint(
    definingClass = "Lcom/freebuff/freebuff/ui/theme/AccountAppearance;",
    name = "edit",
    returnType = "V",
    accessFlags = listOf(AccessFlags.PRIVATE, AccessFlags.FINAL),
    parameters = listOf(
        "Lcom/freebuff/freebuff/ui/theme/ThemeGate;",
        "Lkotlin/jvm/functions/Function0;",
        "Ljava/lang/String;",
        "Lkotlin/jvm/functions/Function1;",
    ),
    filters = listOf(
        methodCall(
            definingClass = "Lcom/freebuff/freebuff/ui/theme/AccountAppearanceSnapshot;",
            name = "getUnlocked",
            returnType = "Z",
        ),
        methodCall(
            definingClass = "Lcom/freebuff/freebuff/ui/theme/ThemeGate;",
            name = "open",
            returnType = "Z",
        ),
        methodCall(
            definingClass = "kotlinx/coroutines/BuildersKt",
            name = "launch\$default",
        ),
    ),
)

/**
 * bindAccount$lambda$7 — the AccountAppearance answer callback that does
 * state.setValue(serverSelection). No-op it so the stale server answer
 * (Streak Fire) never overwrites the locally-selected theme.
 */
@Suppress("unused")
object BindAccountLambda7Fingerprint : Fingerprint(
    definingClass = "Lcom/freebuff/freebuff/ui/theme/FBAppearance;",
    name = "bindAccount\$lambda\$7",
    returnType = "Lkotlin/Unit;",
    accessFlags = listOf(AccessFlags.STATIC, AccessFlags.FINAL),
    parameters = listOf(
        "Lcom/freebuff/freebuff/ui/theme/FBAppearance;",
        "Lcom/freebuff/freebuff/ui/theme/FBThemeSelection;",
    ),
    filters = listOf(
        opcode(Opcode.IGET_OBJECT),   // this.state
        opcode(Opcode.INVOKE_INTERFACE), // state.setValue
        opcode(Opcode.RETURN_OBJECT),  // return-object p0 (Unit lambda)
    ),
)

/**
 * accountAnswer() — reads nativeAppearance.account.v1 (stale account copy).
 * Patched to read the MAIN nativeAppearance.v1 so the reported answer matches
 * the actually-selected local theme (fixes restart revert to default/Streak Fire).
 */
@Suppress("unused")
object AccountAnswerFingerprint : Fingerprint(
    definingClass = "Lcom/freebuff/freebuff/ui/theme/FBAppearance;",
    name = "accountAnswer",
    returnType = "Lcom/freebuff/freebuff/ui/theme/FBThemeSelection;",
    accessFlags = listOf(AccessFlags.PRIVATE, AccessFlags.FINAL),
    parameters = emptyList(),
    filters = listOf(
        opcode(Opcode.IGET_OBJECT),      // iget-object v0, p0, ->read
        opcode(Opcode.CONST_STRING),     // const-string v1, "nativeAppearance.account.v1"
        opcode(Opcode.INVOKE_INTERFACE), // read.invoke(key)
        opcode(Opcode.CHECK_CAST),       // check-cast v0, String
        opcode(Opcode.RETURN_OBJECT),    // return-object v0
    ),
)
