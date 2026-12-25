package app.template.patches.batteryguru.premium

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.methodCall
import app.morphe.patcher.string
import com.android.tools.smali.dexlib2.AccessFlags

@Suppress("unused")
object IsPremiumFingerprint : Fingerprint(
    definingClass = "Lz76;",
    name = "c",
    returnType = "Z",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    parameters = emptyList(),
    filters = listOf(
        string("one_year_subscription"),
        string("one_month_subscription"),
        string("one_week_subscription"),
        methodCall(definingClass = "Lyu0;", name = "l", returnType = "Z", parameters = listOf("Ljava/lang/String;")),
    ),
)

@Suppress("unused")
object IsSubscriptionActiveFingerprint : Fingerprint(
    definingClass = "Lyu0;",
    name = "l",
    returnType = "Z",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    parameters = listOf("Ljava/lang/String;"),
    filters = listOf(
        methodCall(definingClass = "Lek1;", name = "C0", returnType = "Ljava/lang/Object;", parameters = listOf("Ljava/util/List;")),
        methodCall(definingClass = "Lmi8;", name = "D", returnType = "Z", parameters = listOf("Lbh6;")),
    ),
)

@Suppress("unused")
object StorePremiumFlagFingerprint : Fingerprint(
    definingClass = "Lz76;",
    name = "t",
    returnType = "V",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    parameters = listOf("Ljava/lang/Boolean;"),
    filters = listOf(
        methodCall(definingClass = "Lga5;", name = "g", returnType = "V", parameters = listOf("Ljava/lang/Object;")),
    ),
)
