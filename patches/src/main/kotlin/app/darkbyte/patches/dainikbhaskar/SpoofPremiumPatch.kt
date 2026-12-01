package app.darkbyte.patches.dainikbhaskar

import app.darkbyte.patches.shared.Constants.DB_COMPATIBILITY
import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.patch
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference

// ─── Fingerprints ─────────────────────────────────────────────────────────────

private object SubscriptionStatusEntityConstructorFingerprint : Fingerprint(
    definingClass = "Lcom/dainikbhaskar/libraries/appcoredatabase/subscriptioncommons/SubscriptionStatusEntity;",
    name = "<init>",
    parameters = listOf(
        "Ljava/lang/String;",
        "Ljava/lang/String;",
        "Ljava/lang/String;",
        "Ljava/lang/String;",
        "Ljava/lang/Boolean;",
        "Z"
    ),
    returnType = "V"
)

private object SubsDataDTOConstructorFingerprint : Fingerprint(
    definingClass = "Lcom/dainikbhaskar/libraries/subscriptioncommons/data/remote/SubsDataDTO;",
    name = "<init>",
    parameters = listOf(
        "I",
        "Ljava/lang/Boolean;",
        "Ljava/lang/String;",
        "Ljava/lang/String;",
        "Ljava/lang/String;",
        "Ljava/lang/String;",
        "Z"
    ),
    returnType = "V"
)

private object EpaperNudgeFilterFingerprint : Fingerprint(
    definingClass = "Lv45;",
    name = "a",
    returnType = "Lss2;",
    parameters = listOf(
        "Lv45;",
        "Lss2;",
        "Lcom/dainikbhaskar/libraries/appcoredatabase/subscriptioncommons/NudgeEntity;"
    )
)

private object NewsDetailDtoSerializationConstructorFingerprint : Fingerprint(
    definingClass = "Lcom/dainikbhaskar/features/newsfeed/detail/data/datasource/remote/NewsDetailDTO;",
    name = "<init>",
    parameters = listOf(
        "I",
        "J",
        "Ljava/lang/String;",
        "Ljava/lang/String;",
        "Ljava/lang/String;",
        "Ljava/lang/String;",
        "Lkotlinx/serialization/json/c;",
        "Lkotlinx/serialization/json/c;",
        "Lkotlinx/serialization/json/c;",
        "Lkotlinx/serialization/json/c;",
        "Lkotlinx/serialization/json/c;",
        "Lkotlinx/serialization/json/a;",
        "Ljava/lang/String;",
        "Lkotlinx/serialization/json/a;",
        "Lkotlinx/serialization/json/a;",
        "Lkotlinx/serialization/json/c;",
        "Lkotlinx/serialization/json/c;",
        "Ljava/lang/String;",
        "Lkotlinx/serialization/json/c;",
        "Lkotlinx/serialization/json/c;",
        "Lkotlinx/serialization/json/c;",
        "Ljava/lang/String;",
        "Lkotlinx/serialization/json/c;",
        "Lz2b;"
    ),
    returnType = "V"
)

private object NewsDetailDtoGetPromptFingerprint : Fingerprint(
    definingClass = "Lcom/dainikbhaskar/features/newsfeed/detail/data/datasource/remote/NewsDetailDTO;",
    name = "getPrompt",
    returnType = "Lkotlinx/serialization/json/c;",
    parameters = emptyList()
)

private object NewsDetailDtoGetArticleLockTypeFingerprint : Fingerprint(
    definingClass = "Lcom/dainikbhaskar/features/newsfeed/detail/data/datasource/remote/NewsDetailDTO;",
    name = "getArticleLockType",
    returnType = "Ljava/lang/String;",
    parameters = emptyList()
)

private object NewsDetailRemoteGetNewsDetailFingerprint : Fingerprint(
    definingClass = "Lcom/dainikbhaskar/features/newsfeed/detail/data/datasource/remote/NewsDetailRemoteDataSource;",
    name = "getNewsDetail",
    parameters = listOf("J", "Ljava/lang/String;", "Lha2;"),
    returnType = "Ljava/lang/Object;"
)

private object NewsDetailShowOptionMenuFingerprint : Fingerprint(
    definingClass = "Lcom/dainikbhaskar/features/newsfeed/detail/ui/NewsDetailFragment;",
    name = "showOptionMenu",
    parameters = listOf("Landroid/view/View;"),
    returnType = "V"
)

private object GetNewsDetailFetchFromNetworkFingerprint : Fingerprint(
    definingClass = "Lcom/dainikbhaskar/features/newsfeed/detail/data/repository/NewsDetailRepository\$getNewsDetail\$1;",
    name = "fetchFromNetwork",
    parameters = listOf("Lha2;"),
    returnType = "Ljava/lang/Object;"
)

private object ShowOptionMenuLambda1Fingerprint : Fingerprint(
    definingClass = "Lcom/dainikbhaskar/features/newsfeed/detail/ui/NewsDetailFragment;",
    name = "showOptionMenu\$lambda\$1",
    parameters = listOf(
        "Lcom/dainikbhaskar/features/newsfeed/detail/ui/NewsDetailFragment;",
        "Landroid/view/View;",
        "Ljm9;"
    ),
    returnType = "Latc;"
)

private object NewsDetailSetupToolbarFingerprint : Fingerprint(
    definingClass = "Lcom/dainikbhaskar/features/newsfeed/detail/ui/NewsDetailFragment;",
    name = "setupToolbar",
    parameters = listOf(
        "Lcom/google/android/material/appbar/MaterialToolbar;",
        "Lqta;"
    ),
    returnType = "V"
)

private object UpdateOptionMenuShareNudgeStateFingerprint : Fingerprint(
    definingClass = "Lcom/dainikbhaskar/features/newsfeed/detail/ui/NewsDetailFragment;",
    name = "updateOptionMenuShareNudgeState",
    parameters = listOf(
        "Lcom/dainikbhaskar/features/newsfeed/feed/ui/models/ShareNudgeState;",
        "Lcom/google/android/material/appbar/MaterialToolbar;"
    ),
    returnType = "V"
)

// ─── Sub-patches ──────────────────────────────────────────────────────────────

private val spoofLocalSubscriptionEntityPatch = patch {
    execute {
        SubscriptionStatusEntityConstructorFingerprint.method.addInstructions(
            0,
            """
                const-string p1, "ACTIVE"
                const-string p2, "PREMIUM"
            """
        )
    }
}

private val spoofSubsDataDtoPatch = patch {
    execute {
        SubsDataDTOConstructorFingerprint.method.addInstructions(
            0,
            """
                const-string p3, "ACTIVE"
                const-string p4, "PREMIUM"
            """
        )
    }
}

private val removeEpaperTrialBannerPatch = patch {
    execute {
        EpaperNudgeFilterFingerprint.method.addInstructions(
            0,
            """
                const/4 v0, 0x0
                move-object/from16 p2, v0
            """
        )
    }
}

private val bypassNewsDetailLockPatch = patch {
    execute {
        NewsDetailDtoGetPromptFingerprint.method.addInstructions(
            0,
            """
                const/4 v0, 0x0
                return-object v0
            """
        )
        NewsDetailDtoGetArticleLockTypeFingerprint.method.addInstructions(
            0,
            """
                const/4 v0, 0x0
                return-object v0
            """
        )
    }
}

private val newsDetailApiVersionPatch = patch {
    execute {
        val remoteMethod = NewsDetailRemoteGetNewsDetailFingerprint.method
        val remoteInsns = remoteMethod.implementation!!.instructions

        for ((index, insn) in remoteInsns.withIndex()) {
            if (insn.opcode == Opcode.CONST_STRING && insn is OneRegisterInstruction) {
                val ref = (insn as ReferenceInstruction).reference
                if (ref is StringReference && (ref.string == "2.0" || ref.string == "1.0")) {
                    val reg = insn.registerA
                    remoteMethod.replaceInstruction(
                        index,
                        "invoke-static {}, Lapp/darkbyte/extension/dainikbhaskar/DainikBhaskarExtension;->getApiVersion()Ljava/lang/String;"
                    )
                    remoteMethod.addInstructions(
                        index + 1,
                        """
                            move-result-object v$reg
                        """
                    )
                    break
                }
            }
        }
    }
}

private val newsDetailApiMenuItemPatch = patch {
    execute {
        val showMenuMethod = NewsDetailShowOptionMenuFingerprint.method
        val showInsns = showMenuMethod.implementation!!.instructions
        var sealIndex = -1
        for ((index, insn) in showInsns.withIndex()) {
            if (insn is ReferenceInstruction) {
                val ref = insn.reference
                if (ref is MethodReference && ref.definingClass == "La01;" && ref.name == "t") {
                    sealIndex = index
                    break
                }
            }
        }

        if (sealIndex >= 0) {
            showMenuMethod.addInstructions(
                sealIndex,
                """
                    const/4 v4, 0x4
                    invoke-static {}, Lapp/darkbyte/extension/dainikbhaskar/DainikBhaskarExtension;->getApiMenuTitle()Ljava/lang/String;
                    move-result-object v2
                    const v3, 0x7f0801ee
                    new-instance v0, Ljm9;
                    invoke-direct {v0, v4, v2, v3}, Ljm9;-><init>(ILjava/lang/String;I)V
                    invoke-virtual {v1, v0}, Lkt6;->add(Ljava/lang/Object;)Z
                    const/4 v3, 0x3
                """
            )
        }
    }
}

private val newsDetailApiMenuTogglePatch = patch {
    execute {
        val lambdaMethod = ShowOptionMenuLambda1Fingerprint.method
        val lambdaInsns = lambdaMethod.implementation!!.instructions

        var finalBlockIndex = -1
        for ((index, insn) in lambdaInsns.withIndex()) {
            if (insn.opcode == Opcode.SGET_OBJECT && insn is ReferenceInstruction) {
                val ref = insn.reference.toString()
                if (ref.contains("Latc;->a:Latc;")) {
                    finalBlockIndex = index
                    break
                }
            }
        }

        if (finalBlockIndex >= 0) {
            lambdaMethod.addInstructions(
                finalBlockIndex,
                """
                    move-object/from16 v0, v16
                    iget v0, v0, Ljm9;->a:I
                    invoke-static {v0}, Lapp/darkbyte/extension/dainikbhaskar/DainikBhaskarExtension;->handleMenuItemTap(I)Z
                """
            )
        }
    }
}

private val injectApiToolbarButtonPatch = patch {
    execute {
        // Inject right before return-void in setupToolbar(MaterialToolbar, Lqta)
        // At that point menu_detail is inflated and p0=fragment, p1=MaterialToolbar.
        val setupMethod = NewsDetailSetupToolbarFingerprint.method
        val setupInsns = setupMethod.implementation!!.instructions
        val returnIndex = setupInsns.indexOfLast { it.opcode == Opcode.RETURN_VOID }
        if (returnIndex >= 0) {
            setupMethod.addInstructions(
                returnIndex,
                """
                    invoke-static {p0, p1}, Lapp/darkbyte/extension/dainikbhaskar/DainikBhaskarExtension;->onToolbarReady(Ljava/lang/Object;Ljava/lang/Object;)V
                """
            )
        }

        // Also keep nudge observer hook as fallback to sync tint if share action view updates
        UpdateOptionMenuShareNudgeStateFingerprint.method.addInstructions(
            0,
            """
                invoke-static {p0}, Lapp/darkbyte/extension/dainikbhaskar/DainikBhaskarExtension;->setFragmentRef(Ljava/lang/Object;)V
                invoke-static {p2}, Lapp/darkbyte/extension/dainikbhaskar/DainikBhaskarExtension;->injectApiToggleButton(Ljava/lang/Object;)V
            """
        )
    }
}

private val newsDetailAutoRetryPatch = patch {
    execute {
        GetNewsDetailFetchFromNetworkFingerprint.method.addInstructions(
            0,
            """
                invoke-static {}, Lapp/darkbyte/extension/dainikbhaskar/DainikBhaskarExtension;->onFetchStarted()V
            """
        )

        val dtoCtor = NewsDetailDtoSerializationConstructorFingerprint.method
        val ctorInsns = dtoCtor.implementation!!.instructions
        // This constructor has two return-void exits (cond_00c3 and fallthrough before it);
        // iterate in reverse so instruction indices stay valid when inserting before each return-void.
        for (index in ctorInsns.indices.reversed()) {
            if (ctorInsns[index].opcode == Opcode.RETURN_VOID) {
                dtoCtor.addInstructions(
                    index,
                    """
                        invoke-static/range {p0 .. p0}, Lapp/darkbyte/extension/dainikbhaskar/DainikBhaskarExtension;->onNewsDetailDtoParsed(Ljava/lang/Object;)V
                    """
                )
            }
        }
    }
}

// ─── Top-level exported patch ────────────────────────────────────────────────

@Suppress("unused")
val spoofPremiumPatch = patch(
    name = "Spoof Premium Subscription",
    description = "Makes the app treat the user as an active PREMIUM subscriber, " +
            "unlocks API version switching (popup menu + toolbar button left of WhatsApp icon).",
    default = true
) {
    compatibleWith(DB_COMPATIBILITY)
    extendWith("extensions/extension.mpe")

    dependsOn(newsDetailAutoRetryPatch)
    dependsOn(spoofLocalSubscriptionEntityPatch)
    dependsOn(spoofSubsDataDtoPatch)
    dependsOn(removeEpaperTrialBannerPatch)
    dependsOn(bypassNewsDetailLockPatch)
    dependsOn(newsDetailApiVersionPatch)
    dependsOn(injectApiToolbarButtonPatch)
}