package app.template.patches.swapify.premium

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.methodCall
import app.morphe.patcher.opcode
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode

@Suppress("unused")
object SwapifyPremiumFingerprint : Fingerprint(
    definingClass = "Lgf3;",
    name = "f",
    returnType = "Z",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC, AccessFlags.FINAL),
    parameters = listOf("Li83;"),
    filters = listOf(
        opcode(Opcode.INVOKE_INTERFACE),
        opcode(Opcode.SGET_OBJECT),
        opcode(Opcode.INVOKE_INTERFACE),
        opcode(Opcode.IF_EQZ),
        opcode(Opcode.INVOKE_INTERFACE),
        opcode(Opcode.RETURN),
    ),
)

@Suppress("unused")
object PjgCreditsFingerprint : Fingerprint(
    definingClass = "Lpjg;",
    name = "b",
    returnType = "I",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    parameters = emptyList(),
    filters = listOf(
        opcode(Opcode.IGET),
        opcode(Opcode.ADD_INT_2ADDR),
        opcode(Opcode.RETURN),
    ),
)

@Suppress("unused")
object PjgPremiumFlagFingerprint : Fingerprint(
    definingClass = "Lpjg;",
    name = "d",
    returnType = "Z",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    parameters = emptyList(),
    filters = listOf(
        opcode(Opcode.IGET_OBJECT),
        opcode(Opcode.INSTANCE_OF),
        opcode(Opcode.IF_EQZ),
    ),
)

@Suppress("unused")
object Of5ACrashFixFingerprint : Fingerprint(
    definingClass = "Lof5;",
    name = "a",
    returnType = "Lrf5;",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC),
    parameters = listOf("Lpjg;"),
    filters = listOf(
        opcode(Opcode.IGET_OBJECT),
        opcode(Opcode.IGET_OBJECT),
        opcode(Opcode.IGET_OBJECT),
    ),
)

@Suppress("unused")
object Ff5IsShowBluredImageFingerprint : Fingerprint(
    definingClass = "Lff5;",
    name = "u",
    returnType = "Ljava/lang/Object;",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    parameters = listOf("Ljava/lang/Object;"),
    filters = listOf(
        opcode(Opcode.IF_EQZ),
        opcode(Opcode.IF_NEZ),
        opcode(Opcode.MOVE),
        opcode(Opcode.GOTO),
    ),
)

@Suppress("unused")
object Q3cExpirationFingerprint : Fingerprint(
    definingClass = "Lq3c;",
    name = "e",
    returnType = "Ljava/lang/Long;",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    parameters = emptyList(),
    filters = listOf(
        opcode(Opcode.IGET_OBJECT),
        opcode(Opcode.IGET_OBJECT),
        opcode(Opcode.INVOKE_INTERFACE),
        opcode(Opcode.MOVE_RESULT_OBJECT),
        opcode(Opcode.CHECK_CAST),
        opcode(Opcode.INVOKE_VIRTUAL),
        opcode(Opcode.INSTANCE_OF),
    ),
)

@Suppress("unused")
object PairipPremiumFlagFingerprint : Fingerprint(
    definingClass = "Lq3c;",
    name = "b",
    returnType = "V",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    parameters = listOf("Ljava/lang/String;", "Z"),
    filters = listOf(
        opcode(Opcode.IGET_OBJECT),
        opcode(Opcode.INVOKE_VIRTUAL),
        opcode(Opcode.MOVE_RESULT_OBJECT),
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
        opcode(Opcode.CONST_STRING),
    ),
)

@Suppress("unused")
object B99OnboardingSkipFingerprint : Fingerprint(
    definingClass = "Lb99;",
    name = "u",
    returnType = "Ljava/lang/Object;",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    parameters = listOf("Ljava/lang/Object;"),
    filters = listOf(
        methodCall(definingClass = "Landroid/content/SharedPreferences;", name = "getBoolean", returnType = "Z", parameters = listOf("Ljava/lang/String;", "Z")),
        opcode(Opcode.MOVE_RESULT),
        opcode(Opcode.IF_EQZ),
    ),
)
